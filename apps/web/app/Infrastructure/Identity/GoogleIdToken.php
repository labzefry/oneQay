<?php
declare(strict_types=1);

namespace App\Infrastructure\Identity;

use Firebase\JWT\JWT;

// Isolate the Google decoder from Apple and from other JWT consumers in this process.
// BusinessProvider enforces exp and nbf without leeway after signature verification.
final class GoogleIdToken extends JWT
{
    public const MAX_CLOCK_SKEW = 30;
    public static $leeway = self::MAX_CLOCK_SKEW;
}
