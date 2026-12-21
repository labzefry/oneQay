<?php
// Lab | zefry. Only the site key and enabled provider names reach Inertia.
return [
    'origin' => rtrim((string) env('ONEQAY_AUTH_ORIGIN', ''), '/'),
    'turnstile' => [
        'enabled' => (bool) env('ONEQAY_TURNSTILE_ENABLED', false),
        'site' => env('ONEQAY_TURNSTILE_SITE_KEY'),
        'secret' => env('ONEQAY_TURNSTILE_SECRET'),
    ],
    'google' => [
        'client_id' => env('ONEQAY_GOOGLE_CLIENT_ID'),
        'client_secret' => env('ONEQAY_GOOGLE_CLIENT_SECRET'),
        'authorize' => 'https://accounts.google.com/o/oauth2/v2/auth',
        'token' => 'https://oauth2.googleapis.com/token',
        'keys' => 'https://www.googleapis.com/oauth2/v3/certs',
        'issuer' => 'https://accounts.google.com',
    ],
    'apple' => [
        'client_id' => env('ONEQAY_APPLE_SERVICES_ID'),
        'client_secret' => env('ONEQAY_APPLE_CLIENT_SECRET'),
        'authorize' => 'https://appleid.apple.com/auth/authorize',
        'token' => 'https://appleid.apple.com/auth/token',
        'keys' => 'https://appleid.apple.com/auth/keys',
        'issuer' => 'https://appleid.apple.com',
    ],
];
