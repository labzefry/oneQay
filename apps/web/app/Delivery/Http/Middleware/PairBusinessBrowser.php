<?php
declare(strict_types=1);

namespace App\Delivery\Http\Middleware;

use App\Delivery\Http\Identity\FirstPartySessionKeys as K;
use App\Delivery\Http\Platform\BusinessAuth;
use Illuminate\Http\Request;

// Lab | zefry. A provider claim cannot mint a pairing until local authentication completes.
final class PairBusinessBrowser
{
    public function handle(Request $request, \Closure $next): mixed
    {
        if (!$request->isMethod('POST') || !$request->is('business-login', 'auth/mfa/totp/challenge')) {
            return $next($request);
        }
        $s = $request->session();
        $login = $request->is('business-login');
        $claim = $s->get($login ? 'social.claim' : 'social.pair');
        $response = $next($request);
        if (!$claim || !$response->isSuccessful() || $claim['until'] < time()
            || !in_array($claim['provider'], BusinessAuth::providers($request), true)) {
            return $response;
        }
        if ($login) {
            $business = $request->attributes->get('social.business');
            if (!$business || $business['tenant_id'] === config('platform.owner_tenant')) {
                return $response;
            }
            $claim += ['tenant' => $business['tenant_id'], 'identity' => $business['identity_id'],
                'business' => $business['id'] ?? null];
            if ($s->get(K::PENDING_IDENTITY) === $claim['identity'] && $s->get(K::PENDING_TENANT) === $claim['tenant']) {
                $s->put('social.pair', $claim);
                return $response;
            }
        }
        if ($s->get(K::TENANT) === $claim['tenant'] && $s->get(K::IDENTITY) === $claim['identity']
            && is_int($s->get(K::CREDENTIAL_EPOCH)) && $s->has(K::SESSION_AUTHORITY_ID)) {
            unset($claim['email']);
            $claim['epoch'] = $s->get(K::CREDENTIAL_EPOCH);
            $claim['until'] = time() + 2592000;
            $response->headers->setCookie(cookie('__Host-oq-'.$claim['provider'],
                json_encode($claim, JSON_THROW_ON_ERROR), 43200, '/', null, true, true, false, 'lax'));
        }
        return $response;
    }
}
