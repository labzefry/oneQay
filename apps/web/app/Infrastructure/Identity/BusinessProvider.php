<?php
declare(strict_types=1);

namespace App\Infrastructure\Identity;

use Firebase\JWT\{JWK, JWT};
use Illuminate\Support\Facades\Http;
use App\Application\Platform\BusinessActivation;

// Lab | zefry. Authorization code exchange only. No access or refresh token persistence.
final class BusinessProvider
{
    public function authorize(array $flow): string
    {
        $p = $flow['provider'];
        $config = config("business_auth.$p");
        $query = [
            'client_id' => $config['client_id'], 'response_type' => 'code',
            'redirect_uri' => config('business_auth.origin')."/business-access/$p/callback",
            'state' => $flow['state'], 'nonce' => $flow['nonce'],
        ];
        if ($p === 'google') {
            $query += ['scope' => 'openid email', 'code_challenge_method' => 'S256',
                'code_challenge' => JWT::urlsafeB64Encode(hash('sha256', $flow['verifier'], true))];
        } else {
            $query += ['scope' => 'email', 'response_mode' => 'form_post'];
        }
        return $config['authorize'].'?'.http_build_query($query, '', '&', PHP_QUERY_RFC3986);
    }

    public function exchange(array $flow, string $code): array
    {
        $p = $flow['provider'];
        $config = config("business_auth.$p");
        $fields = [
            'client_id' => $config['client_id'], 'client_secret' => $config['client_secret'],
            'grant_type' => 'authorization_code', 'code' => $code,
            'redirect_uri' => config('business_auth.origin')."/business-access/$p/callback",
        ];
        if ($p === 'google') {
            $fields['code_verifier'] = $flow['verifier'];
        }
        try {
            $token = Http::asForm()->withoutRedirecting()->timeout(8)->post($config['token'], $fields);
        } catch (\Throwable) {
            throw new BusinessAccessFailure('OA10');
        }
        if (!$token->ok() || !is_string($token->json('id_token'))) {
            throw new BusinessAccessFailure(match ($token->json('error')) {
                'invalid_client' => 'OA11',
                'invalid_grant' => 'OA12',
                default => 'OA13',
            });
        }
        try {
            $keys = Http::withoutRedirecting()->timeout(6)->get($config['keys']);
            if (!$keys->ok()) {
                throw new \UnexpectedValueException();
            }
            $keySet = JWK::parseKeySet($keys->json(), 'RS256');
        } catch (\Throwable) {
            throw new BusinessAccessFailure('OA20');
        }
        $headers = new \stdClass();
        try {
            $decoder = $p === 'google' ? GoogleIdToken::class : JWT::class;
            $claims = $decoder::decode($token->json('id_token'), $keySet, $headers);
        } catch (\Firebase\JWT\BeforeValidException) {
            throw new BusinessAccessFailure('OA26');
        } catch (\Firebase\JWT\ExpiredException) {
            throw new BusinessAccessFailure('OA27');
        } catch (\Throwable) {
            throw new BusinessAccessFailure('OA22');
        }
        // Google documents both exact issuer values. Apple must match its own issuer.
        $issuers = $p === 'google' ? ['https://accounts.google.com', 'accounts.google.com'] : [$config['issuer']];
        if (($headers->alg ?? null) !== 'RS256' || !in_array($claims->iss ?? null, $issuers, true)
            || ($claims->aud ?? null) !== $config['client_id']
            || ($claims->azp ?? $claims->aud) !== $config['client_id']) {
            throw new BusinessAccessFailure('OA23');
        }
        $now = time();
        if (!is_int($claims->exp ?? null) || !is_int($claims->iat ?? null)) {
            throw new BusinessAccessFailure('OA21');
        }
        if ($claims->exp <= $now || $claims->exp <= $claims->iat) {
            throw new BusinessAccessFailure('OA27');
        }
        if ((property_exists($claims, 'nbf') && (!is_int($claims->nbf) || $claims->nbf > $now))
            || $claims->iat > $now + ($p === 'google' ? GoogleIdToken::MAX_CLOCK_SKEW : 0)) {
            throw new BusinessAccessFailure('OA26');
        }
        if ($claims->iat < $now - 600) {
            throw new BusinessAccessFailure('OA28');
        }
        if (!is_string($claims->nonce ?? null) || !hash_equals($flow['nonce'], $claims->nonce)) {
            throw new BusinessAccessFailure('OA24');
        }
        if (!is_string($claims->sub ?? null) || $claims->sub === ''
            || !in_array($claims->email_verified ?? null, [true, 'true'], true)) {
            throw new BusinessAccessFailure('OA25');
        }
        try {
            $email = BusinessActivation::email($claims->email ?? null);
        } catch (\Throwable) {
            throw new BusinessAccessFailure('OA25');
        }
        return ['provider' => $p, 'email' => $email,
            'subject' => hash('sha256', json_encode([$p, $claims->aud, $claims->sub], JSON_THROW_ON_ERROR)),
            'until' => time() + 600];
    }
}
