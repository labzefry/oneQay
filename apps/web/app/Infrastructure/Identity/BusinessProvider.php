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
        $token = Http::asForm()->withoutRedirecting()->timeout(8)->post($config['token'], $fields);
        if (!$token->ok() || !is_string($token->json('id_token'))) {
            throw new \UnexpectedValueException();
        }
        $keys = Http::withoutRedirecting()->timeout(6)->get($config['keys']);
        if (!$keys->ok()) {
            throw new \UnexpectedValueException();
        }
        $headers = new \stdClass();
        $claims = JWT::decode($token->json('id_token'), JWK::parseKeySet($keys->json(), 'RS256'), $headers);
        if (($headers->alg ?? null) !== 'RS256' || ($claims->iss ?? null) !== $config['issuer']
            || ($claims->aud ?? null) !== $config['client_id']
            || ($claims->azp ?? $claims->aud) !== $config['client_id']
            || !is_int($claims->exp ?? null) || !is_int($claims->iat ?? null)
            || $claims->iat > time() + 30 || $claims->iat < time() - 600
            || !is_string($claims->nonce ?? null) || !hash_equals($flow['nonce'], $claims->nonce)
            || !is_string($claims->sub ?? null) || $claims->sub === ''
            || !in_array($claims->email_verified ?? null, [true, 'true'], true)) {
            throw new \UnexpectedValueException();
        }
        return ['provider' => $p, 'email' => BusinessActivation::email($claims->email ?? null),
            'subject' => hash('sha256', json_encode([$p, $claims->aud, $claims->sub], JSON_THROW_ON_ERROR)),
            'until' => time() + 600];
    }
}
