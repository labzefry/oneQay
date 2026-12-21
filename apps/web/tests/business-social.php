<?php
// Lab | zefry. Offline fixtures only.
declare(strict_types=1);

use App\Delivery\Http\Platform\BusinessAuth;
use App\Delivery\Http\Identity\FirstPartySessionKeys as K;
use App\Delivery\Http\Middleware\PairBusinessBrowser;
use App\Infrastructure\Identity\BusinessProvider;
use Firebase\JWT\JWT;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Http;

require __DIR__.'/../vendor/autoload.php';
$app = require __DIR__.'/../bootstrap/app.php';
$app->make(Illuminate\Contracts\Console\Kernel::class)->bootstrap();

function checkAccess(bool $value, string $why): void
{
    if (!$value) {
        throw new RuntimeException($why);
    }
}

Http::preventStrayRequests();
config(['business_auth.origin' => 'https://shop.example.test',
    'business_auth.turnstile' => ['enabled' => true, 'site' => 'fixture', 'secret' => 'fixture'],
    'business_auth.google.client_id' => 'google-client', 'business_auth.google.client_secret' => 'fixture',
    'business_auth.apple.client_id' => 'apple-client', 'business_auth.apple.client_secret' => 'fixture']);
$request = Request::create('https://shop.example.test/business-login', 'POST');
checkAccess(!BusinessAuth::accepts($request, 'login'), 'missing challenge');
checkAccess(BusinessAuth::providers($request) === ['google', 'apple'], 'providers');
checkAccess(BusinessAuth::providers(Request::create('https://other.example.test')) === [], 'origin');
$request->headers->set('X-OneQay-Turnstile', 'fixture');
$signing = openssl_pkey_new(['private_key_bits' => 2048, 'private_key_type' => OPENSSL_KEYTYPE_RSA]);
$rsa = openssl_pkey_get_details($signing)['rsa'];
$keys = ['keys' => [['kid'=>'test', 'kty'=>'RSA', 'alg'=>'RS256', 'n'=>JWT::urlsafeB64Encode($rsa['n']),
    'e'=>JWT::urlsafeB64Encode($rsa['e'])]]];
$fake = ['challenges.cloudflare.com/*' => Http::response(['success'=>true, 'hostname'=>'shop.example.test','action'=>'login'])];
foreach (['google','apple'] as $provider) {
    $config = config('business_auth.'.$provider);
    $claims = ['iss'=>$config['issuer'], 'aud'=>$config['client_id'], 'iat'=>time(), 'exp'=>time()+120,
        'nonce'=>'fixture', 'sub'=>'user-1','email'=>'user@example.test','email_verified'=>true];
    $fake[$config['keys']] = Http::response($keys);
    $sequence = Http::sequence();
    foreach ([$claims, $claims, ['iss'=>'accounts.google.com'] + $claims,
        ['iss'=>'https://accounts.google.com.example.test'] + $claims,
        ['aud'=>'other-client'] + $claims, ['email_verified'=>false] + $claims,
        ['exp'=>time()-5] + $claims, ['iat'=>time()+20] + $claims,
        ['iat'=>time()+90] + $claims, ['nbf'=>time()+20] + $claims,
        ['iat'=>time()-601] + $claims, ['exp'=>time()-120] + $claims,
        ['iat'=>time()+20, 'exp'=>time()+10] + $claims] as $variant) {
        $sequence->push(['id_token'=>JWT::encode($variant, $signing, 'RS256', 'test')]);
    }
    $fake[$config['token']] = $sequence
        ->push(['error'=>'invalid_grant', 'error_description'=>'sensitive fixture'], 400)
        ->push(['error'=>'invalid_client'], 401)
        ->push(['error'=>'upstream details'], 500);
}
Http::fake($fake);
checkAccess(BusinessAuth::accepts($request, 'login'), 'valid challenge');
checkAccess(!BusinessAuth::accepts($request, 'register'), 'wrong action');
$request->headers->set('host','different.example.test');
checkAccess(!BusinessAuth::accepts($request, 'login'), 'wrong host');
$client = new BusinessProvider();
foreach (['google','apple'] as $provider) {
    $flow = ['provider'=>$provider,'state'=>'state','verifier'=>'verifier','nonce'=>'fixture'];
    $url = $client->authorize($flow);
    checkAccess(str_contains($url, $provider === 'google' ? 'code_challenge_method=S256' : 'response_mode=form_post'), 'flow');
    $claim = $client->exchange($flow, 'test');
    checkAccess($claim['email'] === 'user@example.test' && $claim['provider'] === $provider, 'claims');
    $flow['nonce'] = 'wrong';
    try {
        $client->exchange($flow, 'test');
        throw new RuntimeException('wrong nonce accepted');
    } catch (\App\Infrastructure\Identity\BusinessAccessFailure $failure) {
        checkAccess($failure->reference === 'OA24', 'nonce denial');
    }
    $flow['nonce'] = 'fixture';
    foreach ([$provider === 'google' ? 'allow' : 'OA23', 'OA23', 'OA23', 'OA25', 'OA27',
        $provider === 'google' ? 'allow' : 'OA26', 'OA26', 'OA26', 'OA28', 'OA27',
        $provider === 'google' ? 'OA27' : 'OA26',
        'OA12', 'OA11', 'OA13'] as $expected) {
        try {
            $actual = $client->exchange($flow, 'test');
            checkAccess($expected === 'allow' && $actual['subject'] === $claim['subject'], 'unexpected identity or acceptance '.$expected);
        } catch (\App\Infrastructure\Identity\BusinessAccessFailure $failure) {
            checkAccess($failure->reference === $expected && $failure->getMessage() === $expected, 'safe denial '.$expected);
        }
    }
}
checkAccess(JWT::$leeway === 0, 'global JWT clock tolerance changed');
// Only a successful password + MFA flow may bind this private browser.
$browser = Request::create('https://shop.example.test/business-login', 'POST');
$session = new Illuminate\Session\Store('fixture', new Illuminate\Session\ArraySessionHandler(10));
$session->start();
$browser->setLaravelSession($session);
$session->put('social.claim', $claim);
$browser->attributes->set('social.business', ['id'=>'business', 'tenant_id'=>'t', 'identity_id'=>'i']);
$pair = new PairBusinessBrowser();
$denied = $pair->handle($browser, fn () => response()->json([], 401));
checkAccess(!$denied->headers->getCookies(), 'login denied');
$pending = $pair->handle($browser, function () use ($session) {
    $session->invalidate();
    $session->put([K::PENDING_TENANT=>'t', K::PENDING_IDENTITY=>'i']);
    return response()->json([], 202);
});
checkAccess(!$pending->headers->getCookies() && $session->has('social.pair'), 'MFA pending');
$challenge = Request::create('https://shop.example.test/auth/mfa/totp/challenge', 'POST');
$challenge->setLaravelSession($session);
$full = $pair->handle($challenge, function () use ($session) {
    $session->invalidate();
    $session->put([K::TENANT=>'t', K::IDENTITY=>'i', K::SESSION_AUTHORITY_ID=>'authority', K::CREDENTIAL_EPOCH=>3]);
    return response()->json(['status'=>'ok']);
});
$cookies = $full->headers->getCookies();
checkAccess(count($cookies) === 1 && $cookies[0]->getName() === '__Host-oq-apple'
    && $cookies[0]->isSecure() && $cookies[0]->isHttpOnly(), 'paired after MFA');
echo "Business access fixtures passed\n";
