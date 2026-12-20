<script setup lang="ts">
defineProps<{ expanded: boolean; target: string; language: string }>()
defineEmits<{ toggle: [] }>()
</script>

<template>
    <button
        class="oq-nav-toggle" type="button" :aria-controls="target"
        :aria-expanded="expanded"
        :aria-label="language === 'id'
            ? (expanded ? 'Sembunyikan navigasi' : 'Tampilkan navigasi')
            : (expanded ? 'Hide navigation' : 'Show navigation')"
        @click="$emit('toggle')"
    >
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none"
             stroke="currentColor" stroke-width="1.8" stroke-linejoin="round" aria-hidden="true">
            <rect x="2.5" y="4" width="19" height="16" rx="3"/>
            <path d="M9 4v16" />
            <path :d="expanded ? 'M17 9l-3 3 3 3' : 'M14 9l3 3-3 3'" />
        </svg>
    </button>
</template>
