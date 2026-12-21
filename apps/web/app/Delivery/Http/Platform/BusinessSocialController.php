<?php
declare(strict_types=1);

namespace App\Delivery\Http\Platform;

use App\Application\Platform\PlatformStore;
use App\Delivery\Http\Identity\{FirstPartySessionController, FirstPartySessionKeys as K};
use App\Infrastructure\Identity\{BusinessAccessFailure, BusinessProvider};
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Crypt;

// Lab | zefry. Browser-bound pairing, never authorize by email alone.
final class BusinessSocialController
{
    public function start(Request $request, string $provider, BusinessProvider $client): mixed
    {
        abort_unless(in_array($provider, BusinessAuth::providers($request), true), 404);
        $intent = $request->input('intent');
        abort_unless(in_array($intent, ['register', 'login'], true), 422);
        abort_if($request->session()->hasAny([K::IDENTITY, K::PENDING_IDENTITY]), 409);
        if (!BusinessAuth::accepts($request, $intent)) {
            return response()->json(['error' => ['code' => 'HUMAN_CHECK_FAILED']], 422);
        }
        $request->session()->forget(['social.claim', 'social.failed']);
        $flow = compact('provider', 'intent') + ['state' => bin2hex(random_bytes(32)),
            'nonce' => bin2hex(random_bytes(32)), 'verifier' => bin2hex(random_bytes(32)),
            'until' => time() + 300];
        $request->session()->put('social.flow', $flow);
        return response()->json(['url' => $client->authorize($flow)], 200, ['Cache-Control' => 'no-store']);
    }

    // Apple sends a cross-site POST without the Lax session. Relay it to a same-site
    // GET using a short-lived encrypted host-only cookie. No session is created here.
    public function apple(Request $request): mixed
    {
        abort_unless(in_array('apple', BusinessAuth::providers($request), true), 404);
        $code = $request->post('code', '');
        $state = $request->post('state', '');
        abort_unless(is_string($code) && strlen($code) <= 1200 && is_string($state)
            && preg_match('/^[a-f0-9]{64}$/D', $state), 400);
        $relay = Crypt::encryptString(json_encode([$state, $code, time()+90], JSON_THROW_ON_ERROR));
        return redirect('/business-access/apple/finish', 303)
            ->withCookie(cookie('__Host-oq-apple-relay', $relay, 2, '/', null, true, true, false, 'lax'))
            ->header('Cache-Control', 'no-store');
    }

    public function finish(Request $request, BusinessProvider $client, PlatformStore $store,
        FirstPartySessionController $sessions): mixed
    {
        $session = $request->session();
        $flow = $session->pull('social.flow');
        $target = ($flow['intent'] ?? '') === 'register' ? '/register' : '/business-login';
        try {
            $provider = $request->is('business-access/apple/finish') ? 'apple' : 'google';
            if (!$flow || $session->hasAny([K::IDENTITY, K::PENDING_IDENTITY])
                || $flow['provider'] !== $provider || $flow['until'] < time()
                || !in_array($provider, BusinessAuth::providers($request), true)) {
                throw new BusinessAccessFailure('OA01');
            }
            if ($provider === 'apple') {
                // Apple relay is explicitly encrypted outside the web middleware.
                [$state, $code, $expires] = json_decode(Crypt::decryptString(
                    (string) $request->cookie('__Host-oq-apple-relay')), true, 4, JSON_THROW_ON_ERROR);
                if ($expires < time()) {
                    throw new BusinessAccessFailure('OA02');
                }
            } else {
                $code = $request->query('code');
                $state = $request->query('state');
            }
            if (!is_string($state) || !hash_equals($flow['state'], $state)
                || !is_string($code) || $code === '' || strlen($code) > 2048) {
                throw new BusinessAccessFailure('OA03');
            }
            $claim = $client->exchange($flow, $code);
            $session->regenerate();
            if ($target === '/business-login') {
                $pair = json_decode((string) $request->cookie('__Host-oq-'.$provider), true);
                if (is_array($pair) && ($pair['until'] ?? 0) > time() && $pair['subject'] === $claim['subject']) {
                    $business = $store->loginBusiness($claim['email'], $pair['business']);
                    if ($business && $business['tenant_id'] === $pair['tenant']
                        && $business['identity_id'] === $pair['identity']
                        && $business['tenant_id'] !== config('platform.owner_tenant')) {
                        $result = $sessions->loginPairedBrowser($request, $business, $pair['epoch']);
                        if ($result->isSuccessful()) {
                            return redirect($result->getStatusCode() === 202 ? '/business-login' : '/pos');
                        }
                    }
                }
            }
            $session->put('social.claim', $claim);
        } catch (\Throwable $failure) {
            $session->forget('social.claim');
            $session->flash('social.failed', $failure instanceof BusinessAccessFailure ? $failure->reference : 'OA99');
        }
        return redirect($target);
    }
}
