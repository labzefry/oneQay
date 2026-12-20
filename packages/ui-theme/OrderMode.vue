<script setup lang="ts">
defineProps<{ modelValue: 'dine_in' | 'take_away'; language: string; disabled?: boolean }>()
defineEmits<{ 'update:modelValue': [mode: 'dine_in' | 'take_away'] }>()
</script>

<template>
  <div class="oq-fulfilment" role="group" :aria-label="language === 'id' ? 'Jenis pesanan' : 'Order type'">
    <button v-for="mode in (['dine_in','take_away'] as const)" :key="mode" type="button"
      :disabled="disabled" :aria-pressed="modelValue === mode" @click="$emit('update:modelValue', mode)">
      <svg viewBox="0 0 24 24" width="19" height="19" fill="none" stroke="currentColor"
        stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <path v-if="mode === 'dine_in'" d="M3 3v5a3 3 0 0 0 6 0V3M6 3v18m13 0V3c-4 2-5 6-5 11h5"/>
        <path v-else d="M4 8h16l1 13H3L4 8Zm4 1V6a4 4 0 0 1 8 0v3"/>
      </svg>
      {{ mode === 'dine_in' ? 'Dine In' : 'Take Away' }}
    </button>
  </div>
</template>

<style scoped>
.oq-fulfilment{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:5px;padding:4px;border:1px solid #99B7FC;border-radius:14px;background:#FFFFFF;font-size:14px}
.oq-fulfilment button{display:flex;align-items:center;justify-content:center;gap:7px;padding:8px 4px;min-height:44px;min-width:0;font-size:14px;font-weight:650;line-height:1.2;cursor:pointer;border:0;border-radius:10px}
.oq-fulfilment button[aria-pressed=false]{background:#FFFFFF!important;color:#202020}
.oq-fulfilment button[aria-pressed=true]{background:#1B1B39!important;color:#FFFFFF;box-shadow:inset 0 -3px #3965FA}
.oq-fulfilment button:focus-visible{outline:3px solid #3965FA;outline-offset:2px}
.oq-fulfilment svg{flex:none}
@media print{.oq-fulfilment{display:none}}
</style>
