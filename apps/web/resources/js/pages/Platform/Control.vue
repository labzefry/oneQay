<script setup lang="ts">
import NavigationToggle from "../../../../../../packages/ui-theme/NavigationToggle.vue"
import BrandingPanel from '../../components/BrandingPanel.vue';
// Author by Lab | zefry
import { computed, onBeforeUnmount, onMounted, ref } from 'vue';
import { locale } from '../../i18n';
import ControlOperations from '../../components/ControlOperations.vue';
import LanguageSwitcher from '../../components/LanguageSwitcher.vue';
import WorkspaceIcon from '../../components/WorkspaceIcon.vue';
import OperationFeedback from '../../components/OperationFeedback.vue';
import type { MutationStatus } from '../../use-business-mutation';
const tr = (id: string, en: string) => locale.value === 'id' ? id : en;
type Row = { id: string; name: string; email: string; status: string; version: number; tenant_id: string; created_at: number };
type Message = { id: string; tenant_id: string; status: string; attempts: number; safe_code: string | null; created_at: number };
type Settings = { version: number; enabled: boolean; host: string; port: number; username: string; from: string; from_name: string; dkim_selector: string; per_minute: number; password_configured: boolean };
const props = defineProps<{ control: Record<string, any>; registrations?: Record<string,{phone:string;business_type:string}>; businesses: { total: number; rows: Row[]; audit: { id: number; action: string; reason: string; occurred_at: number }[] }; mail: { total: number; counts: Record<string, number>; heartbeat_at: number; paused_until: number; suppressed_recipients: number; oldest_queued_at: number | null; messages: Message[]; events: { id: string; message_id: string; event: string; safe_code: string; occurred_at: number }[] }; settings: Settings; feedback_configured: boolean; page: number; mail_page: number }>();
const mail=ref(props.mail);const reportBusy=ref(false);const reportError=ref('');const testMessageId=ref('');
let reportTimer:ReturnType<typeof setInterval>|undefined;let reportAbort:AbortController|undefined;
async function refreshMail(){
    if (reportBusy.value || document.hidden || !['mail','smtp'].includes(tab.value)) return;
    reportBusy.value = true; reportAbort = new AbortController();
    const active = reportAbort;
    const timer = window.setTimeout(() => active.abort(), 20000);
    try {
        if (!navigator.onLine) throw new Error('OFFLINE');
        const response = await fetch('/platform/mail/report?page='+(testMessageId.value?1:props.mail_page),{
            credentials:'same-origin',redirect:'error',headers:{Accept:'application/json'},signal:active.signal
        });
        if (active.signal.aborted) throw new Error('TIMEOUT');
        if (!response.ok) throw new Error('READ_REJECTED');
        const payload = await response.json();
        if (active.signal.aborted) throw new Error('LATE_READ');
        mail.value = payload; reportError.value = '';
    } catch { reportError.value=tr('Pembaruan laporan tidak selesai dalam batas waktu. Periksa jaringan atau muat ulang.','Mail report refresh timed out or failed. Check connectivity or reload.'); }
    finally { window.clearTimeout(timer); if(reportAbort===active)reportAbort=undefined; reportBusy.value=false; }
}
onMounted(()=>{reportTimer=setInterval(()=>void refreshMail(),10000);});onBeforeUnmount(()=>{if(reportTimer)clearInterval(reportTimer);reportAbort?.abort();});
const lastTest=computed(()=>mail.value.messages.find(r=>r.id===testMessageId.value));
const tab = ref(['overview','business','configuration','errors','marketing','mail','smtp','security','audit'].includes(window.location.hash.slice(1)) ? window.location.hash.slice(1) : 'overview'); const busy = ref(false); const uncertain = ref(false); const message = ref('');
const pending = ref<{ path: string; body: Record<string, unknown> } | null>(null);
const operationProgress = ref<MutationStatus>('idle');
const operationNote = ref('');
const operationRef = computed(() => typeof pending.value?.body.operation_id === 'string' ? pending.value.body.operation_id : null);
let activeWrite: AbortController | null = null;
onBeforeUnmount(() => activeWrite?.abort());
const detail = ref<Record<string, any> | null>(null);
const navigation: [string,string,string,string][] = [['overview','activity','Ringkasan NOC','NOC overview'],['business','building-2','Akun bisnis','Business accounts'],['configuration','settings-2','Konfigurasi fitur','Feature configuration'],['errors','server','Insiden & error','Incidents & errors'],['marketing','megaphone','Marketing','Marketing'],['mail','mail','Laporan email','Mail reports'],['smtp','settings','Pengaturan SMTP','SMTP settings'],['security','shield-check','Keamanan','Security'],['audit','history','Riwayat aktivitas','Activity history']];
async function openBusiness(id: string) {
    if (busy.value || uncertain.value) return;
    busy.value=true;const controller=new AbortController();
    const timer=window.setTimeout(()=>controller.abort(),20000);
    try {
        const response=await fetch('/platform/control/businesses/'+encodeURIComponent(id),{
            credentials:'same-origin',redirect:'error',headers:{Accept:'application/json'},signal:controller.signal
        });
        if(controller.signal.aborted||!response.ok)throw new Error('DETAIL_UNCONFIRMED');
        const result=await response.json();
        if(controller.signal.aborted)throw new Error('LATE_DETAIL');
        detail.value=result;
    } catch { message.value=tr('Detail akun belum tersedia atau permintaan kedaluwarsa. Muat ulang halaman.','Account detail unavailable or timed out. Reload the page.'); }
    finally { window.clearTimeout(timer);busy.value=false; }
}
const name = ref(''); const email = ref(''); const language = ref('id'); const reason = ref('');
const settings = ref({ ...props.settings, password: '' }); const password = ref(''); const code = ref('');
const testRecipient=ref('');
const retryId = ref(''); const duplicate = ref(false); const inspection = ref<Record<string, unknown> | null>(null);
const now = Math.floor(Date.now() / 1000);
function preventLostRequest(event: BeforeUnloadEvent) { if (busy.value || uncertain.value) { event.preventDefault(); event.returnValue = ''; } }
window.addEventListener('beforeunload', preventLostRequest);
onBeforeUnmount(() => window.removeEventListener('beforeunload', preventLostRequest));
const workerHealthy = computed(() => mail.value.heartbeat_at > Math.floor(Date.now()/1000) - 180);
const date = (value: number) => new Date(value * 1000).toLocaleString(locale.value === 'id' ? 'id-ID' : 'en-GB');
const statuses: Record<string, [string, string]> = { pending: ['Belum diverifikasi', 'Not verified'], invited: ['Undangan dikirim ke antrean', 'Invitation queued'], active: ['Aktif', 'Active'], suspended: ['Ditangguhkan', 'Suspended'], cancelled: ['Dibatalkan', 'Cancelled'], queued: ['Dalam antrean', 'Queued'], sending: ['Sedang dikirim', 'Sending'], accepted: ['Diterima SMTP', 'SMTP accepted'], delivered: ['Terkirim terkonfirmasi', 'Delivery confirmed'], retry: ['Menunggu coba ulang', 'Retry scheduled'], deferred: ['Ditunda oleh penyedia', 'Provider deferred'], soft_bounce: ['Terpental sementara', 'Soft bounce'], failed: ['Gagal', 'Failed'], unknown: ['Hasil tidak pasti', 'Unknown outcome'], hard_bounce: ['Terpental permanen', 'Hard bounce'], complaint: ['Keluhan spam', 'Spam complaint'], suppressed: ['Dihentikan untuk penerima', 'Recipient suppressed'] };
const mailHint=(code:string|null)=>{const hints:Record<string,[string,string]>={SMTP_535:['Autentikasi SMTP ditolak. Periksa username dan kata sandi di pengaturan.','SMTP authentication rejected. Check the configured username and password.'],SMTP_CONNECTION_FAILED:['Koneksi, TLS, atau autentikasi awal belum berhasil. Periksa host, port, sertifikat dan layanan hosting.','Connection, TLS or initial authentication failed. Check host, port, certificate and hosting service.'],SMTP_PUBLIC_DNS_REQUIRED:['Host SMTP belum memiliki alamat DNS publik yang valid.','SMTP host does not resolve to a valid public address.'],SMTP_CREDENTIALS_UNREADABLE:['Kredensial SMTP tidak dapat dibaca. Simpan ulang kata sandi SMTP.','SMTP credentials could not be read. Save the SMTP password again.'],MAIL_PAYLOAD_UNREADABLE:['Isi pesan tidak dapat dibaca. Periksa kunci enkripsi hosting; jangan menggantinya sembarangan.','Message could not be read. Check the hosting encryption key; do not replace it casually.'],SMTP_RESULT_UNKNOWN:['Hasil belum pasti. Periksa penyedia sebelum mengulang agar tidak terkirim ganda.','Outcome unknown. Check provider records before retrying to avoid duplicates.']};return code&&hints[code]?tr(...hints[code]):'';};
const status = (key: string) => statuses[key]?.[locale.value === 'id' ? 0 : 1] ?? key;
function headers() { return { 'Content-Type': 'application/json', Accept: 'application/json', 'X-CSRF-TOKEN': document.querySelector<HTMLMetaElement>('meta[name="csrf-token"]')?.content ?? '' }; }
async function save(path: string, body: Record<string, unknown>) {
    if (busy.value) return;
    // On uncertain outcome, never silently change the operation ID or its immutable payload.
    if (pending.value && (pending.value.path !== path || JSON.stringify(pending.value.body) !== JSON.stringify(body))) {
        message.value = tr('Selesaikan verifikasi operasi sebelumnya sebelum memulai perubahan lain.', 'Verify the previous operation before starting a different change.');
        return;
    }
    pending.value ??= { path, body: JSON.parse(JSON.stringify({ operation_id: crypto.randomUUID(), ...body })) };
    const request = pending.value;
    busy.value = true;
    message.value = '';
    operationNote.value = '';
    operationProgress.value = 'running';
    const controller = new AbortController(); activeWrite = controller;
    const timer = window.setTimeout(() => controller.abort(), 30000);
    try {
        if (!navigator.onLine) throw new Error('NETWORK_UNCONFIRMED');
        const r = await fetch(request.path, {
            method: 'POST', credentials: 'same-origin', redirect: 'error',
            headers: headers(), body: JSON.stringify(request.body), signal: controller.signal,
        });
        if (controller.signal.aborted) throw new Error('TIMEOUT_UNCONFIRMED');
        if (r.status === 401 || r.status === 419) {
            operationProgress.value = 'session-expired';
            uncertain.value = true;
            window.location.assign('/owner-login?reason=session-expired');
            return;
        }
        if (r.status >= 500) throw new Error('SERVER_UNCONFIRMED');
        const result = await r.json();
        if (controller.signal.aborted) throw new Error('TIMEOUT_UNCONFIRMED');
        if (r.status === 202 || result.status === 'queued') {
            testMessageId.value = typeof result.record?.message_id === 'string' ? result.record.message_id : '';
            void refreshMail();
            pending.value = null;
            uncertain.value = false;
            operationProgress.value = 'queued';
            operationNote.value = tr('Email diterima antrean server, belum terbukti terkirim ke inbox. Pantau laporan pengiriman.', 'Email accepted into the server queue, not confirmed in the inbox. Monitor mail reports.');
            message.value = operationNote.value;
            return;
        }
        if (!r.ok) {
            detail.value = null; pending.value = null; uncertain.value = false;
            operationProgress.value = 'failed';
            message.value = tr('Perubahan ditolak. Periksa isian, versi data dan verifikasi keamanan.', 'Change denied. Check fields, version and security verification.');
            operationNote.value = message.value;
            return;
        }
        if (result.status !== 'saved') throw new Error('SAVE_UNCONFIRMED');
        pending.value = null; uncertain.value = false;
        operationProgress.value = 'succeeded';
        busy.value = false;
        window.location.assign('/platform?updated=' + Date.now() + '#' + tab.value);
    } catch {
        detail.value = null; uncertain.value = true;
        operationProgress.value = 'unknown';
        operationNote.value = tr('Hasil belum pasti. Periksa perubahan pada server, lalu bila perlu kirim ulang operasi dan data yang sama; jangan buat transaksi baru.', 'Outcome not confirmed. Verify server state first; only then manually retry the same operation ID and payload.');
        message.value = operationNote.value;
    } finally {
        window.clearTimeout(timer);
        if (activeWrite === controller) activeWrite = null;
        busy.value = false;
    }
}
function create() { void save('/platform/businesses', { operation_id: crypto.randomUUID(), action: 'create', name: name.value, email: email.value, locale: language.value, reason: reason.value }); }
function change(row: Row, action: string) { void save('/platform/businesses', { operation_id: crypto.randomUUID(), action, id: row.id, version: Number(row.version), reason: reason.value }); }
function configure() { const { password_configured: _, ...body } = settings.value; void save('/platform/mail/settings', body); }
async function verify() {
    if(busy.value)return;
    busy.value=true;message.value='';
    const controller=new AbortController();const timer=window.setTimeout(()=>controller.abort(),30000);
    try {
        if(!navigator.onLine)throw new Error('OFFLINE');
        const response=await fetch('/auth/reauthenticate/privileged',{
            method:'POST',credentials:'same-origin',redirect:'error',signal:controller.signal,
            headers:headers(),body:JSON.stringify({password:password.value,code:code.value})
        });
        if(controller.signal.aborted)throw new Error('TIMEOUT');
        if(response.status===401||response.status===419){location.assign('/owner-login?reason=session-expired');return;}
        if(response.ok){busy.value=false;window.location.assign('/platform?updated='+Date.now()+'#'+tab.value);return;}
        message.value=response.status>=500?tr('Hasil verifikasi belum pasti. Periksa sesi sebelum mengulang.','Verification not confirmed. Check session before retrying.'):tr('Verifikasi gagal. Periksa kata sandi dan kode MFA.','Verification failed. Check password and MFA code.');
    }catch{message.value=tr('Verifikasi tidak terkonfirmasi dalam batas waktu. Periksa sesi sebelum mencoba lagi.','Verification timed out or is unconfirmed. Check the session before retrying.');}
    finally{window.clearTimeout(timer);password.value='';code.value='';busy.value=false;}
}
async function inspect() {
    if(busy.value)return;
    busy.value=true;const controller=new AbortController();const timer=window.setTimeout(()=>controller.abort(),20000);
    try {
        if(!navigator.onLine)throw new Error('OFFLINE');
        const response=await fetch('/platform/mail/inspect',{redirect:'error',credentials:'same-origin',headers:{Accept:'application/json'},signal:controller.signal});
        if(controller.signal.aborted||!response.ok)throw new Error('DNS_UNCONFIRMED');
        const result=await response.json();
        if(controller.signal.aborted)throw new Error('LATE_DNS');
        inspection.value=result;
    }catch{message.value=tr('Pemeriksaan DNS tidak selesai. Periksa koneksi dan coba kembali.','DNS inspection failed or timed out. Check connectivity and try again.');}
    finally{window.clearTimeout(timer);busy.value=false;}
}
const navigationHidden = ref(false)
</script>
<template>
    <main class="platform" :data-nav-hidden="navigationHidden"><OperationFeedback :status="operationProgress" :message="operationNote" :operation-id="operationRef"/>
        <aside id="control-navigation" class="control-sidebar"><a class="control-logo" href="/platform"><span>q</span>oneQay</a><p class="sidebar-label">CONTROL PLANE</p><nav aria-label="Platform"><button v-for="[key, icon, id, en] in navigation" :key="key" :class="{ selected: tab === key }" :aria-current="tab === key ? 'page' : undefined" @click="tab = key"><WorkspaceIcon :name="icon" :size="18"/><span>{{ tr(id,en) }}</span></button><a href="/platform/site"><WorkspaceIcon name="panels-top-left" :size="18"/>{{ tr('Editor website','Website editor') }} ↗</a></nav><div class="sidebar-foot"><span class="live-dot"/>{{ tr('Akses pemilik platform','Platform owner access') }}<small>© {{ new Date().getFullYear() }} oneQay</small></div></aside>
        <div class="control-content"><div class="control-topbar"><NavigationToggle :expanded="!navigationHidden" target="control-navigation" :language="locale" @toggle="navigationHidden = !navigationHidden" /><span>{{ tr('Platform / Operasional','Platform / Operations') }}</span><div><a href="/pos">{{ tr('Ruang kerja bisnis','Business workspace') }} ↗</a><LanguageSwitcher/></div></div>
        <header class="hero"><div><a href="/pos">← {{ tr('Ruang kerja bisnis', 'Business workspace') }}</a><p class="eyebrow">ONEQAY / {{ tr('PEMILIK PLATFORM', 'PLATFORM OWNER') }}</p><h1>{{ tr('Kendali penuh. Bisnis bertumbuh.', 'In control. Ready to grow.') }}</h1><p>{{ tr('Kelola bisnis, keamanan, dan kesehatan layanan oneQay dari satu pusat kendali.', 'Manage businesses, security, and oneQay service health from one control center.') }}</p></div><span class="owner">{{ tr('Akses khusus pemilik', 'Owner access') }}</span></header>
        <section v-if="['mail','smtp'].includes(tab)" class="metrics"><article><span>{{ tr('Bisnis terdaftar', 'Registered businesses') }}</span><strong>{{ businesses.total }}</strong></article><article><span>{{ tr('Email antre / coba ulang', 'Queued / retrying mail') }}</span><strong>{{ Number(mail.counts.queued ?? 0) + Number(mail.counts.retry ?? 0) }}</strong></article><article><span>{{ tr('Penerima dihentikan', 'Suppressed recipients') }}</span><strong>{{ mail.suppressed_recipients }}</strong></article><article :class="{ warn: !workerHealthy }"><span>{{ tr('Kesehatan cron', 'Cron health') }}</span><strong class="health">{{ workerHealthy ? tr('Berjalan', 'Running') : tr('Perlu perhatian', 'Needs attention') }}</strong><small>{{ mail.heartbeat_at ? date(mail.heartbeat_at) : tr('Belum ada aktivitas worker', 'No worker heartbeat yet') }}</small></article></section>
        <div v-if="mail.paused_until > now" class="notice">{{ tr('Pengiriman dijeda sementara setelah beberapa kegagalan SMTP. Percobaan dilanjutkan setelah', 'Sending temporarily paused after repeated SMTP failures. Attempts resume after') }} {{ date(mail.paused_until) }}.</div>
        <div v-if="message" role="status" class="notice">{{ message }} <button v-if="uncertain && pending" :disabled="busy" @click="save(pending.path, pending.body)">{{ tr('Ulangi permintaan yang sama', 'Retry same request') }}</button></div>
        <div class="action-context"><label>{{ tr('Catatan tindakan untuk jejak aktivitas','Action note for the activity log') }}<input v-model="reason" maxlength="300" :placeholder="tr('Tuliskan alasan perubahan…','Describe the reason for your change…')"/></label><button @click="tab = 'security'"><WorkspaceIcon name="shield-check" :size="15"/>{{ tr('Verifikasi keamanan','Security verification') }}</button></div>
        <BrandingPanel/><ControlOperations :control="control" :tab="tab" :detail="detail" :busy="busy || uncertain" :reason="reason" @reason="reason = $event" @close="detail = null" @command="save('/platform/control/commands', $event)"/>

        <section v-if="tab === 'business'" class="columns"><article class="card"><h2>{{ tr('Daftarkan bisnis', 'Register a business') }}</h2><form @submit.prevent="create"><fieldset :disabled="busy || uncertain"><label>{{ tr('Nama bisnis', 'Business name') }}<input v-model="name" required maxlength="160" /></label><label>{{ tr('Email pemilik bisnis', 'Business owner email') }}<input v-model="email" type="email" required maxlength="254" /></label><label>{{ tr('Bahasa undangan', 'Invitation language') }}<select v-model="language"><option value="id">Bahasa Indonesia</option><option value="en">English</option></select></label><label>{{ tr('Catatan / alasan tindakan', 'Action note / reason') }}<input v-model="reason" required maxlength="300" /></label><button class="primary">{{ tr('Daftarkan bisnis', 'Register business') }}</button></fieldset></form><p class="hint">{{ tr('Pendaftaran mandiri langsung menerima tautan verifikasi email tanpa persetujuan manual. Untuk akun yang Anda buat di sini, kirim tautan aktivasi. Pemilik membuat kata sandi sendiri.', 'Self-registration sends an email verification link without manual approval. Send activation links for accounts you create here. Owners set their own passwords.') }}</p></article><article class="card wide"><h2>{{ tr('Daftar bisnis', 'Business directory') }}</h2><p class="hint">{{ tr('Isi catatan tindakan sebelum mengubah status. Penangguhan mencabut sesi bisnis; aktivasi ulang memerlukan login baru.', 'Enter an action note before changing status. Suspension revokes business sessions; resumption requires a fresh login.') }}</p><div class="table"><table><thead><tr><th>{{ tr('Bisnis', 'Business') }}</th><th>Status</th><th>{{ tr('Tindakan', 'Actions') }}</th></tr></thead><tbody><tr v-for="row in businesses.rows" :key="row.id"><td><strong>{{ row.name }}</strong><small>{{ row.email }}</small><small v-if="registrations?.[row.id]">{{ registrations[row.id].phone }} · {{ registrations[row.id].business_type }}</small><small>ID: {{ row.id }}</small></td><td><span class="badge" :class="row.status">{{ status(row.status) }}</span></td><td><div class="actions"><button :disabled="busy || uncertain" @click="openBusiness(row.id)">{{ tr('Kelola akun', 'Manage account') }}</button><button v-if="['pending', 'invited'].includes(row.status)" :disabled="busy || uncertain || !reason.trim()" @click="change(row, 'invite')">{{ row.status === 'pending' ? tr('Kirim tautan aktivasi', 'Send activation link') : tr('Perbarui undangan', 'Renew invitation') }}</button><button v-if="['pending', 'invited'].includes(row.status)" :disabled="busy || uncertain || !reason.trim()" @click="change(row, 'cancel')">{{ tr('Batalkan', 'Cancel') }}</button><button v-if="row.status === 'active'" :disabled="busy || uncertain || !reason.trim()" @click="change(row, 'suspend')">{{ tr('Tangguhkan', 'Suspend') }}</button><button v-if="row.status === 'suspended'" :disabled="busy || uncertain || !reason.trim()" @click="change(row, 'resume')">{{ tr('Aktifkan kembali', 'Resume') }}</button></div></td></tr><tr v-if="!businesses.rows.length"><td colspan="3">{{ tr('Belum ada bisnis. Mulai dengan formulir pendaftaran.', 'No businesses yet. Start with the registration form.') }}</td></tr></tbody></table></div><div class="pagination"><a v-if="page > 1" :href="`/platform?page=${page - 1}`">← {{ tr('Sebelumnya', 'Previous') }}</a><span>{{ tr('Halaman', 'Page') }} {{ page }}</span><a v-if="page * 25 < businesses.total" :href="`/platform?page=${page + 1}`">{{ tr('Berikutnya', 'Next') }} →</a></div></article></section>
        <section v-if="tab === 'mail'" class="card"><button type="button" :disabled="reportBusy" @click="refreshMail">{{tr('Perbarui laporan','Refresh report')}}</button><p class="hint">{{tr('Riwayat pengiriman disimpan 3 hari dan dibersihkan otomatis oleh worker. Antrean aktif serta bukti anti-duplikasi tetap dilindungi.','Delivery history is retained for 3 days and cleaned automatically by the worker. Active queues and deduplication evidence remain protected.')}}</p><p v-if="reportError" class="notice" role="status">{{reportError}}</p><h2>{{ tr('Status pengiriman', 'Delivery status') }}</h2><p class="hint">{{ tr('Diterima SMTP berarti server menerima pesan, belum membuktikan pesan masuk ke inbox. Konfirmasi terkirim/bounce memerlukan umpan balik penyedia.', 'SMTP accepted means the server accepted the message; it does not prove inbox delivery. Delivered/bounce confirmation requires provider feedback.') }}</p><p class="notice" v-if="!feedback_configured">{{ tr('Kunci integrasi laporan pengiriman belum dikonfigurasi. Hubungkan umpan balik penyedia agar bounce dan konfirmasi pengiriman diterima.', 'Delivery feedback integration key is not configured. Connect provider feedback to receive bounces and delivery confirmations.') }}</p><div class="counts"><span v-for="(count, key) in mail.counts" :key="key">{{ status(String(key)) }} <b>{{ count }}</b></span></div><div class="table"><table><thead><tr><th>ID</th><th>Status</th><th>{{ tr('Percobaan', 'Attempts') }}</th><th>{{ tr('Laporan', 'Report') }}</th><th>{{ tr('Tindakan', 'Action') }}</th></tr></thead><tbody><tr v-for="row in mail.messages" :key="row.id"><td><code :title="row.id">{{ row.id.slice(0, 12) }}</code><small>{{ date(row.created_at) }}</small></td><td>{{ status(row.status) }}</td><td>{{ row.attempts }}</td><td><code>{{ row.safe_code||'OUTBOX_CREATED' }}</code><small v-if="mailHint(row.safe_code)">{{mailHint(row.safe_code)}}</small><small>{{date((row as any).updated_at??row.created_at)}}</small></td><td><button v-if="['failed', 'unknown'].includes(row.status)" :disabled="busy || uncertain" @click="retryId = row.id; duplicate = false">{{ tr('Tinjau & coba ulang', 'Review & retry') }}</button></td></tr><tr v-if="!mail.messages.length"><td colspan="5">{{ tr('Belum ada email dalam antrean.', 'No email has been queued.') }}</td></tr></tbody></table></div><div class="pagination"><a v-if="mail_page > 1" :href="`/platform?mail_page=${mail_page - 1}#mail`">← {{ tr('Sebelumnya', 'Previous') }}</a><span>{{ tr('Halaman', 'Page') }} {{ mail_page }}</span><a v-if="mail_page * 25 < mail.total" :href="`/platform?mail_page=${mail_page + 1}#mail`">{{ tr('Berikutnya', 'Next') }} →</a></div><form v-if="retryId" class="notice" @submit.prevent="save('/platform/mail/retry', { id: retryId, reason, accept_duplicate_risk: duplicate })"><fieldset :disabled="busy || uncertain"><strong>{{ tr('Coba ulang email', 'Retry email') }} {{ retryId.slice(0, 12) }}</strong><label>{{ tr('Alasan coba ulang', 'Retry reason') }}<input v-model="reason" required maxlength="300" /></label><label class="check"><input type="checkbox" v-model="duplicate" />{{ tr('Untuk hasil tidak pasti: saya telah meninjau log penyedia dan menerima risiko email ganda.', 'For an unknown outcome: I reviewed provider logs and accept the risk of duplicate email.') }}</label><button>{{ tr('Coba ulang', 'Retry') }}</button></fieldset></form><h3>{{ tr('Riwayat pengiriman terbaru', 'Recent delivery events') }}</h3><ul class="history"><li v-for="event in mail.events" :key="event.id"><time>{{ date(event.occurred_at) }}</time><span>{{ status(event.event) }}</span><code>{{ event.safe_code }}</code></li></ul></section>
        <section v-if="tab === 'smtp'" class="smtp-delivery-summary card"><header><div><h2>{{tr('Monitor pengiriman email','Email delivery monitor')}}</h2><p>{{tr('Status diperbarui setiap 10 detik. Riwayat otomatis didaur ulang setelah 3 hari.','Refreshes every 10 seconds. History is automatically recycled after 3 days.')}}</p></div><button type="button" :disabled="reportBusy" @click="refreshMail">{{tr('Perbarui laporan','Refresh report')}}</button></header><p v-if="!settings.enabled" class="notice">{{tr('SMTP masih nonaktif. Simpan pengaturan dengan pengiriman diaktifkan agar antrean diproses.','SMTP is disabled. Save settings with sending enabled to process the queue.')}}</p><p v-else-if="!workerHealthy" class="notice">{{tr('Worker belum terpantau dalam 3 menit terakhir. Periksa cron sebelum mengulang tes.','No worker heartbeat in the last 3 minutes. Check cron before repeating a test.')}}</p><p v-if="reportError" role="status">{{reportError}}</p><div class="counts"><span v-for="(count,key) in mail.counts" :key="key">{{status(String(key))}} <b>{{count}}</b></span></div><p v-if="!mail.total" class="hint">{{tr('Belum ada laporan dalam 3 hari terakhir. Kirim satu email tes setelah pengaturan disimpan.','No reports in the last 3 days. Send one test after saving settings.')}}</p><div v-if="testMessageId" class="smtp-test-result" role="status"><strong>{{tr('Tes terakhir','Latest test')}}: {{lastTest?status(lastTest.status):tr('Menunggu pembaruan laporan','Awaiting report refresh')}}</strong><code>{{testMessageId}}</code><span v-if="lastTest">{{lastTest.safe_code||'OUTBOX_CREATED'}} · {{tr('Percobaan','Attempts')}} {{lastTest.attempts}}</span><p v-if="lastTest&&mailHint(lastTest.safe_code)">{{mailHint(lastTest.safe_code)}}</p></div><button type="button" class="secondary" @click="tab='mail';refreshMail()">{{tr('Buka riwayat lengkap dan kode kendala','Open full history and error codes')}}</button></section><section v-if="tab === 'smtp'" class="columns"><article class="card"><h2>{{ tr('Pengaturan SMTP aman', 'Secure SMTP settings') }}</h2><form @submit.prevent="configure"><fieldset :disabled="busy || uncertain"><label class="check"><input type="checkbox" v-model="settings.enabled" />{{ tr('Aktifkan pengiriman email transaksi', 'Enable transactional email sending') }}</label><label>SMTP host<input v-model="settings.host" required maxlength="253" placeholder="mail.example.com" /></label><label>Port / TLS<select v-model.number="settings.port"><option :value="465">465 · TLS</option><option :value="587">587 · STARTTLS required</option></select></label><label>{{ tr('Username SMTP', 'SMTP username') }}<input v-model="settings.username" required autocomplete="off" /></label><label>{{ tr('Kata sandi SMTP', 'SMTP password') }}<input v-model="settings.password" type="password" autocomplete="new-password" :placeholder="settings.password_configured ? tr('Kosongkan untuk mempertahankan', 'Leave blank to retain') : ''" /></label><label>{{ tr('Email pengirim', 'Sender email') }}<input v-model="settings.from" type="email" required /></label><label>{{ tr('Nama pengirim', 'Sender name') }}<input v-model="settings.from_name" required maxlength="120" /></label><label>DKIM selector<input v-model="settings.dkim_selector" required maxlength="63" /></label><label>{{ tr('Batas email per menit', 'Messages per minute') }}<input v-model.number="settings.per_minute" type="number" min="1" max="60" required /></label><button class="primary">{{ tr('Simpan pengaturan', 'Save settings') }}</button></fieldset></form></article><aside class="card"><h2>{{ tr('Kesehatan domain pengirim', 'Sender domain health') }}</h2><p>{{ tr('Gunakan SPF, DKIM, dan DMARC yang selaras dengan domain pengirim. Penyedia SMTP harus menandatangani pesan dengan DKIM dan mengelola PTR serta reputasi IP.', 'Use SPF, DKIM and DMARC aligned with the sender domain. Your SMTP provider must DKIM-sign messages and manage PTR and IP reputation.') }}</p><button :disabled="busy || uncertain" @click="inspect">{{ tr('Periksa DNS sekarang', 'Check DNS now') }}</button><dl v-if="inspection"><template v-for="field in [['smtp_public_dns', 'DNS SMTP publik', 'Public SMTP DNS'], ['spf_record_present', 'Rekaman SPF', 'SPF record'], ['dkim_record_present', 'Rekaman DKIM', 'DKIM record'], ['dmarc_record_present', 'Rekaman DMARC', 'DMARC record']]" :key="field[0]"><dt>{{ tr(field[1], field[2]) }}</dt><dd>{{ inspection[field[0]] ? tr('Ditemukan', 'Found') : tr('Belum terverifikasi', 'Not verified') }}</dd></template></dl><p class="hint">{{ tr('Pemeriksaan ini mendeteksi keberadaan rekaman DNS, bukan membuktikan tanda tangan atau menjamin inbox. Isi autentikasi yang benar sesuai petunjuk penyedia.', 'This checks DNS record presence, not actual signing or guaranteed inbox placement. Configure authentication according to your provider.') }}</p><form @submit.prevent="save('/platform/mail/test',{recipient:testRecipient})"><h3>{{tr('Tes pengiriman SMTP','SMTP delivery test')}}</h3><p class="hint">{{tr('Simpan konfigurasi dahulu. Tes memakai antrean dan worker yang sama dengan email verifikasi. Status antre bukan berarti sudah diterima penerima.','Save configuration first. This uses the same queue and worker as verification mail. Queued does not mean delivered.')}}</p><label>{{tr('Email penerima tes','Test recipient email')}}<input v-model="testRecipient" type="email" required maxlength="254" autocomplete="email"/></label><button class="primary" :disabled="busy||uncertain||!settings.enabled">{{tr('Kirim email tes','Send test email')}}</button></form><h3>{{ tr('Pemrosesan melalui cron', 'Cron processing') }}</h3><p>{{ tr('Jalankan perintah oneqay:control:work setiap menit menggunakan PHP hosting. Dashboard menampilkan waktu aktivitas terakhir.', 'Run oneqay:control:work every minute using hosting PHP. The dashboard shows the last heartbeat.') }}</p><h3>{{ tr('Laporan bounce', 'Bounce feedback') }}</h3><p>{{ tr('Hubungkan adaptor penyedia ke /platform/mail/feedback dengan HMAC. Kunci rahasia disimpan pada konfigurasi privat hosting.', 'Connect your provider adapter to /platform/mail/feedback with HMAC. The secret stays in private hosting configuration.') }}</p></aside></section>
        <section v-if="tab === 'security'" class="card security"><h2>{{ tr('Verifikasi pemilik platform', 'Verify platform owner') }}</h2><p>{{ tr('Perubahan lintas bisnis dan SMTP memerlukan kata sandi serta kode authenticator. Verifikasi berlaku lima menit.', 'Cross-business and SMTP changes require your password and authenticator code. Verification is valid for five minutes.') }}</p><form @submit.prevent="verify"><fieldset :disabled="busy || uncertain"><label>{{ tr('Kata sandi akun', 'Account password') }}<input v-model="password" type="password" required autocomplete="current-password" /></label><label>{{ tr('Kode authenticator', 'Authenticator code') }}<input v-model="code" required inputmode="numeric" pattern="[0-9]{6}" maxlength="6" autocomplete="one-time-code" /></label><button class="primary">{{ tr('Verifikasi', 'Verify') }}</button></fieldset></form></section>
        <section v-if="tab === 'audit'" class="card audit"><h2>{{ tr('Jejak aktivitas pemilik', 'Owner activity log') }}</h2><ul class="history"><li v-for="event in businesses.audit" :key="event.id"><time>{{ date(event.occurred_at) }}</time><b>{{ event.action }}</b><span>{{ event.reason }}</span></li><li v-if="!businesses.audit.length">{{ tr('Belum ada aktivitas.', 'No activity yet.') }}</li></ul></section><footer>Copyright oneQay</footer>
    </div></main>
</template>
<style scoped>
.platform{max-width:1440px;margin:auto;padding:32px;color:#1B1B39;font-family:Inter,system-ui,sans-serif;background:#FFFFFF;min-height:100vh}.hero{display:flex;justify-content:space-between;gap:20px;padding:14px 0 26px}.hero h1{font-size:36px;letter-spacing:-1.2px;margin:10px 0}.hero p{max-width:660px;line-height:1.7;color:#3965FA}.hero a,a{color:#1B1B39}.eyebrow{font-size:14px;font-weight:800;letter-spacing:1.6px;margin-top:26px}.owner{align-self:center;border:1px solid #99B7FC;border-radius:30px;background:#E9EBFF;padding:10px 15px;font-size:14px;font-weight:700}.metrics{display:grid;grid-template-columns:repeat(4,1fr);gap:16px;margin:0 0 26px}.metrics article{background:var(--oq-white);border:1px solid #E9EBFF;border-radius:16px;padding:22px;display:flex;flex-direction:column;gap:13px}.metrics span{font-size:14px;color:#3965FA}.metrics strong{font-size:32px}.metrics .health{font-size:20px}.metrics .warn{border-color:#EDEDED;background:#FFFFFF}.website-editor-link{display:inline-flex;align-items:center;padding:10px 14px;border:1px solid #EDEDED;border-radius:9px;white-space:nowrap;font-size:14px;font-weight:700}.tabs{display:flex;gap:8px;overflow:auto;padding-bottom:20px}.tabs button{white-space:nowrap}.tabs .selected{background:#1B1B39;color:var(--oq-white);border-color:#1B1B39}.columns{display:grid;grid-template-columns:minmax(290px,1fr) minmax(0,2fr);gap:22px}.card{background:#FFFFFF;border:1px solid #EDEDED;border-radius:18px;padding:26px;min-width:0}.card h2{font-size:20px;margin:0 0 18px}.card p{line-height:1.7}.card label{display:flex;flex-direction:column;gap:8px;margin:0 0 17px;font-size:14px;font-weight:650}.card input,.card select{width:100%;box-sizing:border-box;border:1px solid #EDEDED;background:#FFFFFF;border-radius:9px;padding:12px;color:#1B1B39;font:inherit}.card .check{flex-direction:row;align-items:center;line-height:1.5}.check input{width:18px;flex-shrink:0}fieldset{padding:0;margin:0;border:0;min-width:0}button{border:1px solid #EDEDED;border-radius:9px;padding:10px 14px;background:#EDEDED;color:#1B1B39;font:600 12px system-ui;cursor:pointer}button.primary{background:#1B1B39;color:var(--oq-white);border-color:#1B1B39;padding:13px 20px}button:disabled{opacity:.45;cursor:not-allowed}.hint{font-size:14px;color:#3965FA}.table{overflow:auto}td:first-child{min-width:155px}.table table{min-width:560px}table{width:100%;border-collapse:collapse;text-align:left;font-size:14px}th{font-size:14px;color:#3965FA;text-transform:uppercase;letter-spacing:.5px;padding:12px 8px;background:#FFFFFF}td{padding:17px 8px;border-bottom:1px solid #EDEDED;vertical-align:top}small{display:block;margin-top:6px;font-size:14px;color:#3965FA;overflow-wrap:anywhere}.actions{display:flex;gap:7px;flex-wrap:wrap}.badge{display:inline-block;padding:6px 9px;border-radius:20px;background:#E9EBFF;font-size:14px;white-space:nowrap}.badge.active{background:#E9EBFF;color:#1B1B39}.badge.suspended{background:#EDEDED;color:#3965FA}.pagination{display:flex;justify-content:space-between;margin-top:20px;font-size:14px}.notice{padding:18px;background:#EDEDED;color:#3965FA;border:1px solid #EDEDED;border-radius:12px;margin-bottom:20px;line-height:1.7}.notice button{margin-left:10px}.counts{display:flex;flex-wrap:wrap;gap:10px;margin:22px 0}.counts span{padding:10px 14px;background:#EDEDED;border-radius:9px;font-size:14px}.counts b{margin-left:8px}.history{list-style:none;padding:0;margin:0}.history li{display:flex;gap:18px;padding:13px 0;border-bottom:1px solid #EDEDED;font-size:14px;line-height:1.6;overflow-wrap:anywhere}.history time{color:#3965FA;flex:0 0 145px}.audit{margin-top:24px}.security{max-width:560px}dt{font-size:14px;margin-top:20px;color:#3965FA}dd{margin:6px 0;font-weight:650;font-size:14px}footer{padding:25px 0;font-size:14px;color:#1B1B39}@media(max-width:950px){.columns{grid-template-columns:1fr}.metrics{grid-template-columns:repeat(2,1fr)}}@media(max-width:600px){.platform{padding:18px 12px}.hero{display:block}.hero h1{font-size:29px}.owner{display:inline-block}.metrics{gap:9px}.metrics article{padding:15px}.metrics strong{font-size:26px}.card{padding:19px}.history li{flex-wrap:wrap;gap:6px 12px}.history time{flex-basis:100%}.tabs button{padding:10px}.hero p{font-size:14px}}

.platform{max-width:none;padding:0 0 0 232px;background:#FFFFFF;color:#1B1B39}.control-sidebar{position:fixed;inset:0 auto 0 0;width:232px;box-sizing:border-box;padding:30px 16px 24px;background:#FFFFFF;border-right:1px solid #EDEDED;display:flex;flex-direction:column;z-index:30}.control-logo{display:flex;align-items:center;gap:10px;font-size:24px;font-weight:750;letter-spacing:-1px;text-decoration:none;color:#1B1B39;padding:0 13px 26px}.control-logo>span{display:grid;place-items:center;background:#1B1B39;color:#FFFFFF;width:34px;height:34px;border-radius:10px;font-size:28px}.sidebar-label{font-size:14px;letter-spacing:1.7px;color:#3965FA;margin:7px 14px 15px;font-weight:700}.control-sidebar nav{display:grid;gap:5px}.control-sidebar nav button,.control-sidebar nav a{display:flex;align-items:center;gap:11px;padding:12px 14px;text-decoration:none;text-align:left;border:0;background:transparent;color:#1B1B39;font:550 11px system-ui;border-radius:9px}.control-sidebar nav .selected{background:#EDEDED;color:#1B1B39;font-weight:700}.control-sidebar nav button:hover,.control-sidebar nav a:hover{background:#EDEDED}.sidebar-foot{margin-top:auto;font-size:14px;color:#3965FA;padding:25px 12px 0;line-height:1.8}.sidebar-foot small{font-size:14px;margin-top:12px}.live-dot{display:inline-block;width:6px;height:6px;background:#3965FA;border-radius:50%;margin-right:5px}.control-content{max-width:1550px;margin:auto;padding:0 30px}.control-topbar{height:72px;display:flex;align-items:center;justify-content:space-between;border-bottom:1px solid #EDEDED;font-size:14px;color:#3965FA;gap:10px}.control-topbar>div{display:flex;align-items:center;gap:20px}.control-topbar a{text-decoration:none;font-size:14px}.hero{padding:24px 0 15px;align-items:center}.hero>div>a{display:none}.hero .eyebrow{margin:0;color:#3965FA;font-size:14px}.hero h1{font-size:32px;margin:10px 0;font-weight:700;letter-spacing:-1.2px}.hero p{font-size:14px;color:#1B1B39;margin:0}.owner{font-size:14px;background:#EDEDED;color:#3965FA;border:1px solid #EDEDED;padding:8px 12px}.action-context{display:flex;align-items:flex-end;gap:14px;padding:12px 0 22px}.action-context label{font-size:14px;color:#1B1B39;display:flex;flex-direction:column;gap:7px;flex:1;max-width:650px}.action-context input{box-sizing:border-box;width:100%;border:1px solid #EDEDED;padding:10px 12px;border-radius:8px;background:#FFFFFF;font:14px system-ui;color:#1B1B39}.action-context button{display:flex;align-items:center;gap:6px;font-size:14px}.card{border-radius:16px;border-color:#EDEDED}.columns{grid-template-columns:minmax(260px,1fr) minmax(0,2fr)}.card h2{font-size:19px}.card input,.card select{font-size:14px}.audit{margin-top:0}.security{max-width:650px}.hero .owner{white-space:nowrap}button:focus-visible,a:focus-visible,input:focus-visible,select:focus-visible{outline:3px solid #3965FA;outline-offset:2px}
@media(max-width:1200px){.platform{padding-left:205px}.control-sidebar{width:205px;padding-left:11px;padding-right:11px}.control-content{padding:0 22px}.columns{grid-template-columns:1fr}.hero .owner{display:none}.hero h1{font-size:29px}}@media(max-width:760px){.platform{padding:0}.control-sidebar{position:relative;width:auto;padding:15px 16px 5px;border-right:0;border-bottom:1px solid #EDEDED;display:block}.control-logo{font-size:21px;padding:0 0 12px}.control-logo>span{width:28px;height:28px;font-size:23px}.sidebar-label,.sidebar-foot{display:none}.control-sidebar nav{display:flex;overflow:auto;padding-bottom:8px;gap:5px}.control-sidebar nav button,.control-sidebar nav a{white-space:nowrap;padding:10px 12px}.control-content{padding:0 16px}.control-topbar{height:57px}.control-topbar>span{display:none}.control-topbar>div{width:100%;justify-content:space-between}.hero h1{font-size:27px;max-width:320px}.hero p{font-size:14px}.action-context{align-items:stretch;flex-direction:column;gap:8px}.action-context button{align-self:flex-start}.card{padding:19px}.hero{padding-top:20px}.card .hint{font-size:14px}}
</style>

<style scoped>
.smtp-delivery-summary header{display:flex;justify-content:space-between;gap:16px;align-items:start;flex-wrap:wrap}.smtp-delivery-summary p{color:#3965FA;line-height:1.6}.smtp-delivery-summary code{overflow-wrap:anywhere;color:#1B1B39;background:#E9EBFF;padding:5px 8px;border-radius:6px}.smtp-test-result{display:grid;gap:8px;padding:16px;border:1px solid #99B7FC;border-radius:10px;background:#FFFFFF;margin:14px 0;color:#1B1B39}.smtp-delivery-summary button{background:#3965FA;color:#FFFFFF;min-height:42px}.smtp-delivery-summary button.secondary{background:#FFFFFF;color:#1B1B39;border:1px solid #3965FA}

/* 21 October enterprise control plane: readable, no legacy theme or colored status shortcuts. */
.platform{background:var(--oq-white);color:var(--oq-dark);font-size:1rem;line-height:1.55}
.control-sidebar{background:var(--oq-white);border-right:1px solid var(--oq-light);box-shadow:4px 0 22px #1B1B3910}
.control-logo{color:var(--oq-navy);font-size:1.5rem}
.control-logo>span{background:var(--oq-primary);color:var(--oq-white)}
.control-sidebar nav button,.control-sidebar nav a{min-height:44px;font-size:.875rem;color:var(--oq-navy);border-radius:10px}
.control-sidebar nav button:hover,.control-sidebar nav a:hover{background:var(--oq-pale);color:var(--oq-navy)}
.control-sidebar nav .selected{background:var(--oq-pale);color:var(--oq-navy);border-left:3px solid var(--oq-primary)}
.sidebar-label,.sidebar-foot,.control-topbar,.control-topbar a,.action-context label,.owner{font-size:.875rem;color:var(--oq-navy)}
.control-topbar{min-height:64px;border-color:var(--oq-light)}
.control-content{max-width:1580px}
.hero h1{font-size:clamp(1.5rem,2.4vw,2rem);color:var(--oq-navy)}
.hero p,.hero .eyebrow,.hint,.card p{font-size:.875rem;line-height:1.65;color:var(--oq-navy)}
.owner,.metrics article,.card{background:var(--oq-white);color:var(--oq-navy);border:1px solid var(--oq-light);box-shadow:0 8px 26px #1B1B3914;border-radius:16px}
.metrics .warn,.notice{background:var(--oq-pale);color:var(--oq-navy);border:1px dashed var(--oq-primary)}
.metrics span,.metrics strong,.metrics small{color:var(--oq-navy)}
.card h2{font-size:1.375rem;color:var(--oq-navy)}
.card h3{font-size:1.125rem;color:var(--oq-navy)}
.card label,.action-context label{font-size:.875rem;color:var(--oq-navy)}
.card input,.card select,.action-context input{min-height:44px;font-size:1rem;color:var(--oq-dark);border:1px solid var(--oq-soft);border-radius:10px;background:var(--oq-white)}
button,.action-context button{font-size:.875rem;min-height:44px;background:var(--oq-white);border:1px solid var(--oq-soft);color:var(--oq-navy)}
button.primary,.smtp-delivery-summary button{background:var(--oq-primary);border:1px solid var(--oq-primary);color:var(--oq-white)}
button.secondary,.smtp-delivery-summary button.secondary{background:var(--oq-white);border:1px solid var(--oq-soft);color:var(--oq-navy)}
button:focus-visible,a:focus-visible,input:focus-visible,select:focus-visible{outline:3px solid var(--oq-primary);outline-offset:3px}
.badge,.badge.active,.badge.suspended{background:var(--oq-pale);color:var(--oq-navy);border:1px solid var(--oq-soft);font-size:.875rem}
.counts span{background:var(--oq-pale);color:var(--oq-navy);font-size:.875rem}
.table table,.table th,.table td,.history li{font-size:.875rem;color:var(--oq-dark)}
.table th{background:var(--oq-pale);color:var(--oq-navy)}
.smtp-delivery-summary p,.smtp-test-result,.smtp-delivery-summary code{color:var(--oq-navy)}
.smtp-test-result,.smtp-delivery-summary code{background:var(--oq-pale);border:1px solid var(--oq-soft)}
@media(max-width:760px){.control-sidebar{border-bottom:1px solid var(--oq-light)}.control-sidebar nav button,.control-sidebar nav a{min-height:44px}.control-content{padding:0 16px}}
@media(prefers-reduced-motion:reduce){.card,.owner,button{transition:none!important;animation:none!important}}
</style>
