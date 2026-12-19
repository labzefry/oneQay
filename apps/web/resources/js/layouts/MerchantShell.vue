<script setup lang="ts">
import NavigationToggle from "../../../../../packages/ui-theme/NavigationToggle.vue"
import { locale, t } from "../i18n";
// Author by Lab | zefry. Read-only navigation always follows the current server scope.
import { usePage } from '@inertiajs/vue3';
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue';
import BusinessAccountMenu from '../components/BusinessAccountMenu.vue';
import ControlInbox from '../components/ControlInbox.vue';
import LanguageSwitcher from '../components/LanguageSwitcher.vue';
import WorkspaceIcon from '../components/WorkspaceIcon.vue';
import { currencyPreferences, setCurrencyPreferences } from '../business-money';
type Destination = { key: string; title: string; description: string; url: string; category: string };
type Scope = { tenant_id: string; organization_id: string; outlet_id: string; device_id: string };
type WorkspaceProps = { [key: string]: unknown; scope?: Scope; destinations?: Destination[]; communications?: { announcements: { id: string; subject: string; body: string }[]; can_manage: boolean; subscribed: boolean } | null; business_profile?: { business_id: string; owner_totp_required: boolean | number | string; can_manage_security: boolean } | null };
const page = usePage<WorkspaceProps>();
const totpDialog = ref<HTMLDialogElement | null>(null);
const totpReminderKey = computed(() => {
    const profile = page.props.business_profile;
    if (!page.props.can_manage_business_security || !profile?.can_manage_security || page.component === 'Business/OwnerSecurity') return null;
    return [false, 0, '0'].includes(profile.owner_totp_required) ? `oneqay:totp-reminder:${profile.business_id}` : null;
});
watch([totpDialog, totpReminderKey], ([dialog, key]) => {
    if (!dialog) return;
    if (!key) {
        dialog.close();
        return;
    }
    if (dialog.open) return;
    try {
        if (window.sessionStorage.getItem(key)) return;
        window.sessionStorage.setItem(key, 'shown');
    } catch { /* The reminder also works without browser storage. */ }
    dialog.showModal();
}, { flush: 'post' });
watch(() => page.props.workspace_preferences, setCurrencyPreferences, { immediate: true });
const navigation = ref<Destination[]>([]);
const mobileOpen = ref(false);
const loading = ref(false);
const mobileViewport = ref(false);
const search = ref('');
const drawer = ref<HTMLElement | null>(null);
const menu = ref<HTMLButtonElement | null>(null);
let generation = 0;
let request: AbortController | null = null;
const labels: Record<string, { title: string; icon: string }> = {
    business_products: { title: 'Products', icon: 'package' },
    'business_menu-book': { title: 'Menu book', icon: 'book-open' },
    business_reports: { title: 'Reports', icon: 'chart-column' },
    business_settings: { title: 'Business settings', icon: 'settings' },
    catalog_inventory: { title: 'Catalog & opening stock', icon: 'package' },
    inventory_replenishment: { title: 'Receive stock', icon: 'truck' },
    inventory_accountability: { title: 'Inventory overview', icon: 'boxes' },
    shift_start: { title: 'Start shift', icon: 'clock-3' },
    cashier: { title: 'Cashier', icon: 'shopping-cart' },
    sales_summary: { title: 'Sales overview', icon: 'chart-column' },
    active_shift_performance: { title: 'Current shift', icon: 'wallet' },
    shift_history_performance: { title: 'Shift history', icon: 'clipboard-list' },
    product_sales_performance: { title: 'Product performance', icon: 'chart-no-axes-combined' },
    sale_history: { title: 'Receipts & history', icon: 'receipt-text' },
    corrections: { title: 'Sale corrections', icon: 'sliders-horizontal' },
    cash_variance_reconciliation: { title: 'Cash reconciliation', icon: 'wallet' },
    shift_close: { title: 'Close shift', icon: 'circle-check' },
    business_suppliers: { title: 'Suppliers', icon: 'truck' },
    business_purchases: { title: 'Purchasing', icon: 'clipboard-list' },
    business_customers: { title: 'Customers', icon: 'users' },
    business_finance: { title: 'Finance', icon: 'wallet' },
    business_people: { title: 'People', icon: 'users' },
    business_audit: { title: 'Activity log', icon: 'clipboard-list' },
    platform_owner: { title: 'Platform control', icon: 'shield-check' },
    business_access: { title: 'Business access', icon: 'shield-check' },
    business_desktop: { title: 'POS Windows', icon: 'monitor' },
};
const categories = [
    { key: 'CATALOG', id: 'Produk & inventori', en: 'Products & inventory' },
    { key: 'SELL', id: 'Penjualan & kasir', en: 'Sales & cashier' },
    { key: 'PURCHASE', id: 'Pembelian & pemasok', en: 'Purchasing & suppliers' },
    { key: 'PEOPLE', id: 'Pelanggan & tim', en: 'Customers & people' },
    { key: 'FINANCE', id: 'Keuangan', en: 'Finance' },
    { key: 'REVIEW', id: 'Laporan & riwayat', en: 'Reports & history' },
    { key: 'CONTROL', id: 'Pengaturan & akses', en: 'Settings & access' },
    { key: 'OTHER', id: 'Ruang kerja lainnya', en: 'Other workspaces' },
];
const categoryFor = (item: Destination): string => {
    const key = item.key;
    if (['business_products','business_menu-book','catalog_inventory','inventory_accountability','inventory_replenishment'].includes(key)) return 'CATALOG';
    if (['business_purchases','business_suppliers'].includes(key)) return 'PURCHASE';
    if (['business_customers','business_people'].includes(key)) return 'PEOPLE';
    if (key === 'business_finance') return 'FINANCE';
    if (['business_settings','business_access','business_desktop','platform_owner','business_audit'].includes(key)) return 'CONTROL';
    if (item.category === 'REVIEW') return 'REVIEW';
    if (['SELL','SHIFT'].includes(item.category) || ['corrections','cash_variance_reconciliation','shift_close'].includes(key)) return 'SELL';
    if (item.category === 'STOCK' || item.category === 'SETUP') return 'CATALOG';
    if (item.category === 'CONTROL') return 'CONTROL';
    return 'OTHER';
};
const businessType = computed(() => String((page.props.business_profile as any)?.business_type ?? 'retail'));
const businessTypeLabel = computed(() => ({laundry: 'Laundry', boarding: locale.value === 'id' ? 'Kosan' : 'Boarding', homestay: 'Homestay', food: locale.value === 'id' ? 'Makanan & minuman' : 'Food & beverage', retail: locale.value === 'id' ? 'Ritel' : 'Retail'} as Record<string,string>)[businessType.value] ?? (locale.value === 'id' ? 'Usaha' : 'Business'));
const titles: Record<string, string> = {
    MenuBook: 'Menu book', ServicePos: 'Business workspace', OwnerSecurity: 'Account & security', DesktopSettings: 'POS Windows', Products: 'Products', Settings: 'Business settings', Reports: 'Reports', Workspace: 'Business management', OperationsHub: 'Business overview', Cashier: 'Cashier', CatalogInventorySetup: 'Catalog & stock',
    ShiftStart: 'Start shift', ShiftClose: 'Close shift', InventoryReplenishment: 'Receive stock',
    InventoryAccountability: 'Inventory overview', SalesSummary: 'Sales overview',
    ActiveShiftPerformance: 'Current shift', ShiftHistoryPerformance: 'Shift history',
    ProductSalesPerformance: 'Product performance', SaleHistory: 'Receipts & history',
    SaleCorrections: 'Sale corrections', CashVarianceReconciliation: 'Cash reconciliation',
};
const title = computed(() => titles[page.component.split('/').pop() ?? ''] ?? 'Workspace');
const activePath = computed(() => new URL(page.url, window.location.origin).pathname.replace(/\/$/, ''));
const isolated=computed(()=>['laundry','boarding','homestay'].includes(String((page.props.business_profile as any)?.business_type??'')));
const groups = computed(() => categories.map((category) => ({
    ...category,
    items: navigation.value.filter((item) => categoryFor(item) === category.key).filter(item=>!isolated.value||['business_settings','business_access','business_people','business_desktop'].includes(item.key))
        .filter((item) => t(labels[item.key]?.title ?? item.title).toLowerCase().includes(search.value.toLowerCase().trim())),
})).filter((group) => group.items.length > 0));
function isActive(url: string): boolean { return activePath.value === new URL(url, window.location.origin).pathname.replace(/\/$/, ''); }
function validDestinations(value: unknown): Destination[] {
    if (!Array.isArray(value)) return [];
    return value.filter((item): item is Destination => {
        if (!item || typeof item !== 'object') return false;
        if (!['key', 'title', 'description', 'url', 'category'].every((key) => typeof item[key] === 'string')) return false;
        try { const url = new URL(item.url, window.location.origin); return url.origin === window.location.origin && (url.pathname.startsWith('/pos/') || (item.key === 'platform_owner' && url.pathname === '/platform' && url.search === '' && url.hash === '')); }
        catch { return false; }
    }).map((item) => ({ key: item.key, title: item.title, description: item.description, url: item.url, category: item.category }));
}
function sameScope(left: Scope, right: unknown): boolean {
    if (!right || typeof right !== 'object') return false;
    const other = right as Record<string, unknown>;
    return ['tenant_id', 'organization_id', 'outlet_id', 'device_id'].every((key) => other[key] === left[key as keyof Scope]);
}
watch(() => [page.url, page.props.scope, page.props.destinations] as const, async (_, __, onCleanup) => {
    const current = ++generation;
    request?.abort(); mobileOpen.value = false; navigation.value = []; search.value = ''; loading.value = false;
    if (Array.isArray(page.props.destinations)) { navigation.value = validDestinations(page.props.destinations); return; }
    const scope = page.props.scope;
    request = new AbortController(); const controller = request;
    const timeout = window.setTimeout(() => controller.abort(), 5000);
    onCleanup(() => { controller.abort(); window.clearTimeout(timeout); });
    loading.value = true;
    try {
        const response = await fetch(new URL('/pos', window.location.origin), {
            method: 'GET', credentials: 'same-origin', cache: 'no-store', signal: controller.signal, redirect: 'error',
            headers: { 'X-Inertia': 'true', 'X-Inertia-Version': page.version ?? '', 'Accept': 'application/json' },
        });
        if (!response.ok || response.headers.get('X-Inertia')?.toLowerCase() !== 'true') return;
        const data = await response.json();
        if (current !== generation || !['Pos/OperationsHub', 'Business/ServicePos'].includes(data.component)) return;
        const responseScope = data.props?.scope ?? data.props?.initial?.scope;
        if (scope && (!responseScope || !['tenant_id', 'organization_id', 'outlet_id'].every(key => responseScope[key] === scope[key as keyof Scope]))) return;
        if (scope && data.component === 'Pos/OperationsHub' && !sameScope(scope, responseScope)) return;
        navigation.value = validDestinations(data.props?.destinations);
    } catch { /* Keep overview available. Never infer missing permissions or retry mutations. */ }
    finally { window.clearTimeout(timeout); if (current === generation) loading.value = false; }
}, { immediate: true });
watch(mobileOpen, async (open) => {
    document.body.classList.toggle('oq-drawer-open', open);
    await nextTick();
    if (open) drawer.value?.querySelector<HTMLElement>('a,button,input')?.focus();
    else if (window.matchMedia('(max-width: 800px)').matches) menu.value?.focus();
});
function keydown(event: KeyboardEvent): void {
    if (!mobileOpen.value) return;
    if (event.key === 'Escape') { event.preventDefault(); mobileOpen.value = false; }
    if (event.key !== 'Tab') return;
    const items = Array.from(drawer.value?.querySelectorAll<HTMLElement>('a,button,input') ?? []).filter((item) => item.getClientRects().length > 0);
    const first = items[0], last = items[items.length - 1];
    if (event.shiftKey && document.activeElement === first) { event.preventDefault(); last?.focus(); }
    else if (!event.shiftKey && document.activeElement === last) { event.preventDefault(); first?.focus(); }
}
function resize(): void { mobileViewport.value = window.matchMedia('(max-width: 800px)').matches; if (!mobileViewport.value) mobileOpen.value = false; }
function unfinishedSale(): boolean { return document.querySelector('[data-leave-confirmation="true"]') !== null; }
function beforeUnload(event: BeforeUnloadEvent): void { if (unfinishedSale()) { event.preventDefault(); event.returnValue = ''; } }
function confirmLeave(event: MouseEvent): void {
    if (!unfinishedSale() || event.defaultPrevented || event.button !== 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
    const anchor = (event.target instanceof Element ? event.target : null)?.closest('a');
    if (!anchor || anchor.hasAttribute('download') || (anchor.target && anchor.target !== '_self')) return;
    const target = new URL(anchor.href, window.location.origin);
    if (target.pathname === window.location.pathname && target.search === window.location.search && target.hash) return;
    if (!window.confirm(t('You have an unfinished sale. Leave this workspace?'))) { event.preventDefault(); event.stopPropagation(); }
}
onMounted(() => { resize(); document.addEventListener('keydown', keydown); window.addEventListener('resize', resize); document.addEventListener('click', confirmLeave, true); window.addEventListener('beforeunload', beforeUnload); });
onBeforeUnmount(() => { request?.abort(); document.removeEventListener('keydown', keydown); window.removeEventListener('resize', resize); document.removeEventListener('click', confirmLeave, true); window.removeEventListener('beforeunload', beforeUnload); document.body.classList.remove('oq-drawer-open'); });
const navigationHidden = ref(false)
</script>
<template>
    <div class="oq-app" :data-nav-hidden="navigationHidden" :data-business-type="businessType">
        <a class="oq-skip" href="#workspace-content">{{ t("Skip to workspace") }}</a>
        <dialog ref="totpDialog" class="oq-totp-dialog no-print" aria-labelledby="totp-reminder-title">
            <h2 id="totp-reminder-title">{{ locale === 'id' ? 'Aktifkan verifikasi dua langkah' : 'Turn on two-step verification' }}</h2>
            <p>{{ locale === 'id' ? 'Gunakan Google Authenticator, Microsoft Authenticator, atau aplikasi TOTP kompatibel untuk melindungi akun pemilik bisnis.' : 'Protect your business owner account with Google Authenticator, Microsoft Authenticator, or a compatible TOTP app.' }}</p>
            <form method="dialog">
                <button type="submit" autofocus>{{ locale === 'id' ? 'Nanti' : 'Later' }}</button>
                <a href="/pos/business/security">{{ locale === 'id' ? 'Siapkan TOTP' : 'Set up TOTP' }}</a>
            </form>
        </dialog>
        <button v-if="mobileOpen" class="oq-backdrop no-print" type="button" :aria-label="t('Close navigation')" @click="mobileOpen = false" />
        <aside id="workspace-navigation" ref="drawer" class="oq-sidebar no-print" :class="{ 'is-open': mobileOpen }" :inert="mobileViewport && !mobileOpen" :aria-label="t('Workspace navigation')">
            <a class="oq-brand" href="/pos" :aria-label="t('oneQay overview')"><img v-if="($page.props.branding as any)?.logo" :src="($page.props.branding as any).logo" alt="oneQay" style="width:48px;height:40px;object-fit:contain"/><span v-else class="oq-brand-mark">{{ t("Q") }}<span /></span><span>{{ t("oneQay") }}<small>{{ t("INTELLIGENT BUSINESS OS") }}</small></span></a>
            <button class="oq-mobile-close" type="button" :aria-label="t('Close navigation')" @click="mobileOpen = false"><WorkspaceIcon name="x" /></button>
            <div class="oq-workspace"><span class="oq-workspace-icon"><WorkspaceIcon name="store" /></span><div><strong>{{ currencyPreferences.business_name }}</strong><small>{{ businessTypeLabel }} · {{ t("Your active outlet") }}</small></div></div>
            <label class="oq-nav-search"><WorkspaceIcon name="search" :size="17" /><input v-model="search" type="search" :placeholder="t('Find a workspace')" :aria-label="t('Find a workspace')" /></label>
            <nav class="oq-nav">
                <a v-if="isolated" class="oq-nav-link" href="/pos/service" :aria-current="activePath === '/pos/service' ? 'page' : undefined"><WorkspaceIcon name="store"/><span>{{t("Business workspace")}}</span></a><a class="oq-nav-link" href="/pos" :aria-current="activePath === '/pos' ? 'page' : undefined"><WorkspaceIcon name="layout-dashboard" /><span>{{ t("Command Center") }}</span></a>
                <p v-if="loading" class="oq-nav-empty" role="status">{{ t("Loading navigation…") }}</p>
                <details v-for="group in groups" :key="group.key" class="oq-nav-group" open><summary>{{ locale === 'id' ? group.id : group.en }}</summary>
                    <a v-for="item in group.items" :key="item.key" class="oq-nav-link" :href="item.url" :aria-current="isActive(item.url) ? 'page' : undefined"><WorkspaceIcon :name="labels[item.key]?.icon ?? 'clipboard-list'" /><span>{{ t(labels[item.key]?.title ?? item.title) }}</span></a>
                </details>
                <p v-if="search && groups.length === 0 && !loading" class="oq-nav-empty">{{ t("No matching workspace.") }}</p>
            </nav>
            <div class="oq-sidebar-bottom"><a class="oq-nav-link" href="/pos/desktop"><WorkspaceIcon name="monitor"/><span>POS Windows</span></a><a v-if="page.props.can_manage_business_security" class="oq-nav-link" href="/pos/business/security"><WorkspaceIcon name="shield-check" /><span>{{ t("Account & security") }}</span></a><p>© oneQay</p></div>
        </aside>
        <div class="oq-content" :inert="mobileViewport && mobileOpen">
            <header class="oq-topbar no-print">
                <div class="oq-topbar-leading"><NavigationToggle :expanded="!navigationHidden" target="workspace-navigation" :language="locale" @toggle="navigationHidden = !navigationHidden" /><button ref="menu" type="button" class="oq-menu-button" :aria-label="t('Open navigation')" :aria-expanded="mobileOpen" aria-controls="workspace-navigation" @click="mobileOpen = !mobileOpen"><WorkspaceIcon name="menu" /></button><a href="/pos">{{ t("Workspace") }}</a><WorkspaceIcon name="chevron-right" :size="15" /><strong>{{ t(title) }}</strong></div>
                <div class="oq-topbar-trailing"><LanguageSwitcher /><BusinessAccountMenu/><span class="oq-session"><WorkspaceIcon name="shield-check" :size="16" />{{ t("Merchant session") }}</span><a v-if="page.props.can_manage_business_security" href="/pos/business/security" class="oq-account" :aria-label="t('Open account and security')"><WorkspaceIcon name="settings" :size="18" /><span class="oq-avatar">{{ t("Q") }}</span></a></div>
            </header>
            <ControlInbox :communications="page.props.communications"/>
            <div id="workspace-content" class="oq-page" tabindex="-1"><slot /></div>
            <footer class="oq-app-footer no-print"><span>{{ t("oneQay · Intelligent business management") }}</span><span>© oneQay</span></footer>
        </div>
    </div>
</template>

<style scoped>
.oq-totp-dialog { max-width: min(420px, calc(100% - 32px)); padding: 24px; border: 1px solid #E9EBFF; border-radius: 16px; background: #FFFFFF; color: #1B1B39; }
.oq-totp-dialog::backdrop { background: #1B1B3980; }
.oq-totp-dialog h2 { margin: 0 0 8px; font-size: 1.25rem; }
.oq-totp-dialog form { display: flex; flex-wrap: wrap; justify-content: flex-end; gap: 8px; margin-top: 20px; }
.oq-totp-dialog button, .oq-totp-dialog a { border: 1px solid #3965FA; border-radius: 8px; padding: 8px 12px; font: inherit; }
.oq-totp-dialog button { background: #FFFFFF; color: #1B1B39; cursor: pointer; }
.oq-totp-dialog a { background: #3965FA; color: #FFFFFF; text-decoration: none; }
.oq-app[data-business-type="laundry"] .oq-sidebar{border-inline-start:6px solid #3965FA}.oq-app[data-business-type="boarding"] .oq-sidebar{border-inline-start:6px solid #E9EBFF}.oq-app[data-business-type="homestay"] .oq-sidebar{border-inline-start:6px solid #99B7FC}
</style>
