<?php
declare(strict_types=1);

namespace App\Infrastructure\Pos;

use Illuminate\Database\DatabaseManager;

// Scope must come from the authorized cashier session. Never expose desktop secrets.
final readonly class LaravelCashierPrintRoutes
{
    public function __construct(private DatabaseManager $manager) {}

    public function read(string $tenant, string $organization, ?string $outlet): array
    {
        $empty = ['kitchens'=>[], 'categories'=>[]];
        if (!$outlet || !$tenant || !$organization) return $empty;
        $scope = ['tenant_id'=>$tenant, 'organization_id'=>$organization, 'outlet_id'=>$outlet];
        $db = $this->manager->connection();
        if (!$db->getSchemaBuilder()->hasTable('oneqay_desktop_preferences')
            || !$db->getSchemaBuilder()->hasTable('oneqay_business_product_profiles')) return $empty;
        $raw = $db->table('oneqay_desktop_preferences')->where($scope)->value('settings');
        $settings = json_decode($raw ?? '{}', true);
        $kitchens = [];
        foreach ($settings['kitchens'] ?? [] as $k) {
            if (!is_string($k['id'] ?? null) || !$k['id'] || !is_string($k['name'] ?? null)
                || !is_array($k['categories'] ?? null)) continue;
            $kitchens[] = ['id'=>$k['id'], 'name'=>$k['name'], 'categories'=>array_values(array_filter($k['categories'], 'is_string'))];
        }
        if (!$kitchens) return $empty;
        $categories = $db->table('oneqay_business_product_profiles')->where($scope)
            ->whereIn('category', array_merge(...array_column($kitchens, 'categories')))
            ->pluck('category', 'product_id')->all();
        return compact('kitchens', 'categories');
    }
}
