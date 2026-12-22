<script setup lang="ts">
import { activity } from './activity'
defineProps<{ english: boolean }>()
const { current, dismiss } = activity
</script>

<template>
  <Teleport to="body">
    <div class="oq-task-region" aria-live="polite" aria-atomic="true">
      <Transition name="oq-task">
        <section v-if="current" :key="current.id" class="oq-task-card" :data-kind="current.state"
                 :role="current.state === 'error' ? 'alert' : 'status'">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <circle cx="12" cy="12" r="9" :opacity="current.state === 'waiting' ? .2 : 1"/>
            <path v-if="current.state === 'waiting'" d="M12 3a9 9 0 0 1 9 9"/>
            <path v-else-if="current.state === 'success'" d="m8 12 3 3 5-6"/>
            <path v-else d="M12 8v5m0 3v.1"/>
          </svg>
          <div>{{ current.label[english ? 1 : 0] }}
            <small v-if="current.slow">{{ english ? 'Still working. No need to submit again.' : 'Masih diproses, tak perlu kirim ulang.' }}</small>
          </div>
          <button type="button" :aria-label="english ? 'Dismiss notice' : 'Tutup pemberitahuan'" @click="dismiss">×</button>
        </section>
      </Transition>
    </div>
  </Teleport>
</template>

<style scoped>
.oq-task-region{position:fixed;inset:calc(env(safe-area-inset-top,0px) + 16px) 12px auto;z-index:2147483000;display:grid;justify-items:center;pointer-events:none}
.oq-task-card{box-sizing:border-box;display:flex;position:relative;align-items:center;gap:12px;max-width:min(100%,420px);min-width:min(300px,100%);padding:9px 7px 9px 16px;border-radius:16px;overflow:hidden;background:#FFFFFF;color:#202020;border:1px solid #99B7FC;box-shadow:0 8px 32px #1B1B3926;font:600 15px/1.45 system-ui,sans-serif;overflow-wrap:anywhere;pointer-events:auto;--tone:#3965FA}
.oq-task-card[data-kind=success]{--tone:#3965FA}
.oq-task-card[data-kind=error]{--tone:#1B1B39}
.oq-task-card svg{flex:none;width:26px;height:26px;color:var(--tone)}
.oq-task-card small{display:block;font-size:13px;font-weight:450;color:#202020}
.oq-task-card button{pointer-events:auto;margin-left:auto;flex:0 0 44px;height:44px;border:0;border-radius:12px;background:transparent;color:#202020;font:22px system-ui;cursor:pointer}
.oq-task-card button:hover,.oq-task-card button:focus-visible{background:#E9EBFF}
[data-kind=waiting] svg{animation:oq-rotate .9s linear infinite}
[data-kind=waiting]::after{content:'';position:absolute;bottom:0;left:0;height:3px;width:42%;background:var(--tone);border-radius:4px;animation:oq-slide 1.5s ease-in-out infinite alternate}
.oq-task-enter-active,.oq-task-leave-active{transition:opacity .18s,transform .18s}
.oq-task-enter-from,.oq-task-leave-to{opacity:0;transform:translateY(-8px)}
.oq-task-leave-active{position:absolute}
@keyframes oq-rotate{to{transform:rotate(360deg)}}
@keyframes oq-slide{to{transform:translateX(140%)}}
@media(prefers-reduced-motion:reduce){.oq-task-card,.oq-task-card svg,.oq-task-card::after{animation:none;transition:none}}
@media print{.oq-task-region{display:none}}
</style>
