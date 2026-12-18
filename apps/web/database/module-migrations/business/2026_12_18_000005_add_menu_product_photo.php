<?php
declare(strict_types=1);

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void
    {
        Schema::table('oneqay_menu_book_media', static function (Blueprint $table): void {
            $table->text('thumbnail')->nullable();
        });
        Schema::table('oneqay_menu_book_items', static function (Blueprint $table): void {
            $table->char('photo_id', 32)->nullable();
        });
    }

    public function down(): void
    {
        throw new RuntimeException('Preserve product photo references during source rollback.');
    }
};
