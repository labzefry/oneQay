<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue';
import { locale } from '../i18n';

type Turnstile = {
    render(el: HTMLElement, config: Record<string, unknown>): string;
    reset(id: string): void;
    remove(id: string): void;
};
const api = () => (window as Window & { turnstile?: Turnstile }).turnstile;
const props = defineProps<{
    access?: { site?: string; providers: string[]; email?: string; provider?: string; failed?: boolean | string };
    intent: 'login' | 'register' | 'resend';
    busy: boolean;
}>();
const tr = (id: string, en: string) => locale.value === 'id' ? id : en;
const mount = ref<HTMLElement>();
const token = ref(''), opening = ref(''), error = ref(false), pair = ref(false);
let widget: string | undefined;
const unavailable = () => { token.value = ''; error.value = true; };
function render() {
    if (!mount.value || !api() || widget !== undefined) return;
    try {
        widget = api()!.render(mount.value, {
            sitekey: props.access?.site, action: props.intent, theme: 'light',
            size: mount.value.clientWidth < 300 ? 'compact' : 'flexible',
            language: locale.value === 'id' ? 'id' : 'en',
            'response-field': false,
            callback: (value: string) => { token.value = value; error.value = false; },
            'expired-callback': () => { token.value = ''; },
            'error-callback': unavailable, 'timeout-callback': unavailable,
        });
    } catch { unavailable(); }
}
function load() {
    if (!props.access?.site) return;
    error.value = false;
    if (api()) { render(); return; }
    let script = document.querySelector<HTMLScriptElement>('#oneqay-turnstile');
    if (!script) {
        script = document.createElement('script');
        script.id = 'oneqay-turnstile';
        script.src = 'https://challenges.cloudflare.com/turnstile/v0/api.js?render=explicit';
        script.async = true;
        document.head.appendChild(script);
    }
    script.addEventListener('load', render, { once: true });
    script.addEventListener('error', () => { script?.remove(); unavailable(); }, { once: true });
}
function reset() {
    token.value = '';
    error.value = false;
    try {
        if (widget !== undefined) api()?.reset(widget);
        else load();
    } catch { unavailable(); }
}
onMounted(load);
onBeforeUnmount(() => { if (widget !== undefined) api()?.remove(widget); });
function headers(): Record<string, string> {
    const result: Record<string, string> = {};
    if (token.value) result['X-OneQay-Turnstile'] = token.value;
    if (pair.value && props.intent === 'login') result['X-OneQay-Pair'] = 'yes';
    return result;
}
function ready() {
    if (props.access?.site && !token.value) {
        mount.value?.scrollIntoView({ block: 'center' });
        return false;
    }
    return !opening.value;
}
defineExpose({ headers, reset, ready });
async function start(provider: string) {
    if (opening.value || props.busy) return;
    opening.value = provider;
    try {
        const response = await fetch('/business-access/' + provider + '/start', {
            method: 'POST', credentials: 'same-origin', signal: AbortSignal.timeout(12000),
            headers: { ...headers(), Accept: 'application/json', 'Content-Type': 'application/json',
                'X-CSRF-TOKEN': document.querySelector<HTMLMetaElement>('meta[name="csrf-token"]')?.content ?? '' },
            body: JSON.stringify({ intent: props.intent }),
        });
        if (!response.ok) throw Error();
        const url = new URL((await response.json()).url);
        if (url.origin !== (provider === 'google' ? 'https://accounts.google.com' : 'https://appleid.apple.com')) throw Error();
        window.location.assign(url);
    } catch { opening.value = ''; reset(); error.value = true; }
}
</script>
<template>
    <div v-if="access && (access.site || access.providers.length)" class="oq-access">
        <div v-if="access.site" class="oq-check">
            <div class="oq-caption">
                <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M12 2 3 6v6q1 7 9 10 8-3 9-10V6Z M8 12l3 3 5-6"/>
                </svg>
                {{ token ? tr('Verifikasi berhasil','Verification complete') : tr('Verifikasi keamanan','Security check') }}
            </div>
            <div ref="mount" class="oq-widget"></div>
        </div>
        <div v-if="error || access.failed" role="alert" class="oq-error">
            {{ tr('Verifikasi belum selesai. Coba kembali.', 'Verification incomplete. Please try again.') }}
            <small v-if="typeof access.failed === 'string'">{{ tr('Kode bantuan', 'Support code') }} {{ access.failed }}</small>
            <button v-if="error" type="button" @click="reset">{{ tr('Coba lagi','Retry') }}</button>
        </div>
        <template v-if="intent !== 'resend' && access.providers.length">
            <button v-for="p in access.providers" :key="p" type="button" class="oq-idp" :class="p"
                :disabled="busy || !!opening || (!!access.site && !token)" @click="start(p)">
                <svg v-if="p==='google'" aria-hidden="true" viewBox="0 0 24 24">
                    <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92a5.06 5.06 0 0 1-2.2 3.32v2.76h3.57c2.09-1.92 3.27-4.74 3.27-8.09Z"/>
                    <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.76c-.98.66-2.23 1.05-3.71 1.05-2.86 0-5.29-1.93-6.16-4.53H2.15v2.84A11 11 0 0 0 12 23Z"/>
                    <path fill="#FBBC05" d="M5.84 14.1a6.6 6.6 0 0 1 0-4.2V7.06H2.15a11 11 0 0 0 0 9.88Z"/>
                    <path fill="#EA4335" d="M12 5.37c1.62 0 3.06.56 4.2 1.64l3.15-3.15A10.55 10.55 0 0 0 12 1 11 11 0 0 0 2.15 7.06L5.84 9.9C6.71 7.3 9.14 5.37 12 5.37Z"/>
                </svg>
                <svg v-else aria-hidden="true" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M17.1 1c.1 1.3-.5 2.7-1.4 3.7-.9 1-2.2 1.6-3.4 1.5-.1-1.2.5-2.6 1.4-3.5C14.5 1.8 16 1.1 17.1 1ZM21 17.4c-.4 1.2-1 2.3-1.8 3.4-1 1.4-1.9 2.2-3.3 2.1-1.2 0-2.1-.9-3.7-.9s-2.5.9-3.7.9c-1.3 0-2.3-1.1-3.3-2.5C2 15.8 1.7 10 5.2 7.6c1.9-1.3 3.9-1.1 5.6-.4 1.6.7 1.8.5 3.5-.1 2.7-1 5-.3 6.4 1.5-3.9 2.2-3.4 7 .3 8.8Z"/>
                </svg>
                {{ opening===p ? tr('Menghubungkan…','Connecting…') : tr('Lanjutkan dengan','Continue with') + ' ' + (p==='google'?'Google':'Apple') }}
            </button>
            <div class="oq-divider">{{ tr('atau gunakan email','or use email') }}</div>
            <label v-if="access.email && intent === 'login'" class="oq-pair">
                <input v-model="pair" type="checkbox"/>
                {{ tr('Setelah masuk, izinkan login dengan','After signing in, allow sign-in with') }}
                {{ access.provider==='google'?'Google':'Apple' }}
                {{ tr('di browser ini selama 30 hari. Gunakan hanya di perangkat pribadi.','in this browser for 30 days. Only use on a personal device.') }}
            </label>
            <div v-if="access.email && intent==='register'" class="oq-caption">
                {{ tr('Email terverifikasi. Lengkapi data bisnis untuk aktivasi.', 'Email verified. Complete your business details for activation.') }}
            </div>
        </template>
    </div>
</template>
<style scoped>
.oq-access{display:grid;gap:10px;margin:16px 0;min-width:0;color:var(--oq-navy);text-align:left}
.oq-access button.oq-idp{display:flex;align-items:center;justify-content:center;gap:12px;width:100%;min-height:48px;margin:0;padding:10px 14px;border-radius:12px;border:1px solid color-mix(in srgb,var(--oq-navy) 25%,transparent);background:var(--oq-white);color:var(--oq-navy);font-family:inherit;font-weight:600;font-size:.94rem;line-height:1.35;cursor:pointer}
.oq-access button.apple{background:var(--oq-dark);color:var(--oq-white)}
.oq-idp svg,.oq-caption svg{width:20px;height:20px;flex:none}
.oq-access .oq-idp:disabled{opacity:.65;cursor:wait}
.oq-access .oq-idp:hover:not(:disabled),.oq-access .oq-idp:focus-visible{outline:2px solid var(--oq-primary);outline-offset:2px}
.oq-divider,.oq-caption,.oq-access .oq-pair{display:flex;align-items:center;gap:10px;font-size:.84rem;line-height:1.45;color:var(--oq-navy);margin:4px 0}
.oq-divider:before,.oq-divider:after{content:"";height:1px;flex:1;background:var(--oq-soft)}
.oq-check{min-width:0;background:color-mix(in srgb,var(--oq-soft) 45%,var(--oq-white));padding:10px;border-radius:12px;border:1px solid var(--oq-soft)}
.oq-caption{font-weight:650;margin:0 0 8px}
.oq-caption svg{color:var(--oq-primary)}
.oq-widget{min-height:65px;text-align:center}
.oq-access label.oq-pair{align-items:flex-start;font-weight:500}
.oq-access .oq-pair input{width:18px;height:18px;min-height:0;flex:none;accent-color:var(--oq-primary)}
.oq-error{font-size:.9rem;color:var(--oq-navy)}
</style>
