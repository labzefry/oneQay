<?php
// Lab | zefry. Offline fixtures only.
declare(strict_types=1);

use App\Delivery\Http\Platform\BusinessAuth;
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
    $fake[$config['token']] = Http::response(['id_token'=>JWT::encode($claims, $signing, 'RS256', 'test')]);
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
    } catch (UnexpectedValueException) {}
}
echo "Business access fixtures passed\n";
