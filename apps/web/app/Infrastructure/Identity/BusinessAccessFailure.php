<?php
declare(strict_types=1);

namespace App\Infrastructure\Identity;

// Only stable support references may reach the redirect. No upstream error details.
final class BusinessAccessFailure extends \UnexpectedValueException
{
    public readonly string $reference;

    public function __construct(string $reference)
    {
        $this->reference = in_array($reference, [
            'OA01', 'OA02', 'OA03', 'OA10', 'OA11', 'OA12', 'OA13',
            'OA20', 'OA21', 'OA22', 'OA23', 'OA24', 'OA25',
            'OA26', 'OA27', 'OA28',
        ], true) ? $reference : 'OA99';
        parent::__construct($this->reference);
    }
}
