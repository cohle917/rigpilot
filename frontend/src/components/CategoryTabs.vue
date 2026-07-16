<template>
  <div class="category-tabs">
    <button
      v-for="cat in categories"
      :key="cat.id"
      :class="['tab', { active: cat.id === activeCategoryId }]"
      :aria-pressed="cat.id === activeCategoryId"
      @click="$emit('select', cat.id)"
    >
      <span class="tab-index">{{ String(cat.sortOrder).padStart(2, '0') }}</span>
      <span class="tab-name">{{ cat.name }}</span>
    </button>
  </div>
</template>

<script setup>
defineProps({
  categories: { type: Array, required: true },
  activeCategoryId: { type: Number, required: true }
})

defineEmits(['select'])
</script>

<style scoped>
.category-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.tab {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-sm);
  background: var(--bg-card);
  cursor: pointer;
  font-size: 13px;
  color: var(--text-secondary);
  transition: all var(--transition-fast);
  position: relative;
}

.tab::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 10%;
  width: 80%;
  height: 1px;
  background: var(--accent);
  transform: scaleX(0);
  transition: transform var(--transition-base);
}

.tab:hover {
  color: var(--text-primary);
  border-color: var(--text-muted);
}

.tab.active {
  color: var(--accent);
  border-color: var(--border-active);
  background: var(--accent-dim);
}

.tab.active::after {
  transform: scaleX(1);
}

.tab-index {
  font-family: var(--font-mono);
  font-size: 10px;
  font-weight: 700;
  color: var(--text-muted);
  letter-spacing: 0.5px;
}

.tab.active .tab-index {
  color: var(--accent);
}

.tab-name {
  font-weight: 500;
}

@media (max-width: 800px) {
  .category-tabs {
    flex-wrap: nowrap;
    overflow-x: auto;
    padding-bottom: 4px;
    scrollbar-width: thin;
  }

  .tab {
    flex: 0 0 auto;
  }
}
</style>
