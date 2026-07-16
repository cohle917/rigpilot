<template>
  <div class="component-grid-wrapper">
    <div v-if="components.length === 0" class="empty-state">
      <div class="empty-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="32" height="32">
          <rect x="3" y="3" width="18" height="18" rx="2"/>
          <path d="M3 9h18M9 21V9"/>
        </svg>
      </div>
      <p>当前品类暂无配件</p>
    </div>
    <div v-else class="component-grid">
      <ComponentCard
        v-for="(comp, idx) in components"
        :key="comp.id"
        :component="comp"
        :selected="selectedId === comp.id"
        :style="{ animationDelay: idx * 30 + 'ms' }"
        class="grid-item"
        @select="$emit('select', comp)"
      />
    </div>
  </div>
</template>

<script setup>
import ComponentCard from './ComponentCard.vue'

defineProps({
  components: { type: Array, required: true },
  selectedId: { type: Number, default: null }
})

defineEmits(['select'])
</script>

<style scoped>
.component-grid-wrapper {
  min-height: 200px;
}

.component-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 10px;
}

.grid-item {
  animation: cardEnter 400ms ease backwards;
}

@keyframes cardEnter {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 72px 20px;
  color: var(--text-muted);
  gap: 16px;
}

.empty-icon {
  opacity: 0.3;
}

.empty-state p {
  font-size: 13px;
  letter-spacing: 0.5px;
}

@media (max-width: 800px) {
  .component-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
