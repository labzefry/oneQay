<?php
declare(strict_types=1);

namespace App\Delivery\Http\Platform;

use Illuminate\Http\Request;
use Illuminate\Support\Facades\Http;

// Lab | zefry. Never accept a browser-selected issuer or redirect URL.
final class BusinessAuth
{
    public static function providers(Request $request): array
    {
        if (!$request->isSecure() || $request->getSchemeAndHttpHost() !== config('business_auth.origin')
            || $request->attributes->get('oneqay.host_business') !== null) {
            return [];
        }
        return array_values(array_filter(['google', 'apple'], static fn ($p) =>
            filled(config("business_auth.$p.client_id")) && filled(config("business_auth.$p.client_secret"))));
    }

    public static function options(Request $request): array
    {
        $claim = $request->session()->get('social.claim');
        $active = is_array($claim) && $claim['until'] > time()
            && in_array($claim['provider'], self::providers($request), true);
        return [
            'providers' => self::providers($request),
            'site' => config('business_auth.turnstile.enabled') ? config('business_auth.turnstile.site') : null,
            'email' => $active ? $claim['email'] : null,
            'provider' => $active ? $claim['provider'] : null,
            'failed' => $request->session()->pull('social.failed', false),
        ];
    }

    public static function accepts(Request $request, string $action): bool
    {
        if (!config('business_auth.turnstile.enabled')) {
            return true;
        }
        $token = $request->header('X-OneQay-Turnstile');
        $secret = config('business_auth.turnstile.secret');
        if (!$secret || !config('business_auth.turnstile.site') || !$token || strlen($token) > 2048) {
            return false;
        }
        try {
            $response = Http::asForm()->withoutRedirecting()->timeout(6)
                ->post('https://challenges.cloudflare.com/turnstile/v0/siteverify', [
                    'secret' => $secret, 'response' => $token,
                ]);
            return $response->ok() && $response->json('success') === true
                && $response->json('hostname') === $request->getHost()
                && $response->json('action') === $action;
        } catch (\Throwable) {
            return false;
        }
    }

    public function handle(Request $request, \Closure $next, string $action): mixed
    {
        if (!self::accepts($request, $action)) {
            return response()->json(['error' => ['code' => 'HUMAN_CHECK_FAILED']], 422,
                ['Cache-Control' => 'no-store']);
        }
        return $next($request);
    }
}
