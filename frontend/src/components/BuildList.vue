<template>
  <div class="build-list">
    <div class="list-header">
      <div class="header-dot"></div>
      <h3 class="title">RigPilot</h3>
      <span class="chip">{{ selectedCategoriesCount }}/{{ categories.length }}</span>
    </div>

    <div class="slots">
      <div
        v-for="cat in categories"
        :key="cat.id"
        :class="['slot', { filled: selectedComponents[cat.id] }]"
      >
        <button
          type="button"
          class="slot-select"
          :aria-label="slotLabel(cat)"
          @click="$emit('select-category', cat.id)"
        >
          <div class="slot-left">
            <span class="slot-cat">{{ cat.name }}</span>
            <template v-if="selectedComponents[cat.id]">
              <span class="slot-name">{{ selectedComponents[cat.id].name }}</span>
            </template>
            <template v-else>
              <span class="slot-placeholder">—</span>
            </template>
          </div>
          <template v-if="selectedComponents[cat.id]">
            <span class="slot-price">
              ¥{{ selectedComponents[cat.id].priceMin }}
            </span>
          </template>
        </button>
        <button
          v-if="selectedComponents[cat.id]"
          type="button"
          class="remove-btn"
          @click="$emit('remove', cat.id)"
          :aria-label="`移除${cat.name}：${selectedComponents[cat.id].name}`"
          title="移除"
        >
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
            <path d="M18 6 6 18M6 6l12 12"/>
          </svg>
        </button>
      </div>
    </div>

    <PriceSummary
      :total-min="totalPriceMin"
      :total-max="totalPriceMax"
    />

    <button
      class="compare-btn"
      :disabled="selectedCategoriesCount === 0"
      @click="$emit('compare')"
    >
      <span class="btn-text">去京东比价</span>
      <svg class="btn-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
        <path d="M5 12h14M12 5l7 7-7 7"/>
      </svg>
    </button>
  </div>
</template>

<script setup>
import PriceSummary from './PriceSummary.vue'

const props = defineProps({
  categories: { type: Array, required: true },
  selectedComponents: { type: Object, required: true },
  totalPriceMin: { type: Number, required: true },
  totalPriceMax: { type: Number, required: true },
  selectedCategoriesCount: { type: Number, required: true }
})

defineEmits(['select-category', 'remove', 'compare'])

function slotLabel(cat) {
  const selected = props.selectedComponents[cat.id]
  return selected
    ? `${cat.name}，已选择 ${selected.name}，按回车切换品类`
    : `${cat.name}，尚未选择，按回车开始选择`
}
</script>

<style scoped>
.build-list {
  padding: 24px 20px;
}

.list-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
}

.header-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--accent);
  box-shadow: 0 0 8px var(--accent-glow);
  animation: dotPulse 2s ease-in-out infinite;
}

@keyframes dotPulse {
  0%, 100% { opacity: 0.6; }
  50% { opacity: 1; }
}

.title {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  letter-spacing: 1px;
  text-transform: uppercase;
  flex: 1;
}

.chip {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--accent);
  background: var(--accent-dim);
  padding: 2px 8px;
  border-radius: 2px;
  border: 1px solid rgba(0, 230, 118, 0.15);
}

.slots {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.slot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 6px 0 0;
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-sm);
  min-height: 44px;
  transition: all var(--transition-fast);
  background: var(--bg-surface);
  position: relative;
}

.slot-select {
  min-width: 0;
  flex: 1;
  min-height: 44px;
  padding: 10px 12px;
  border: 0;
  background: transparent;
  color: inherit;
  font-family: inherit;
  text-align: left;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.slot:hover {
  border-color: var(--text-muted);
  background: var(--bg-card-hover);
}

.slot.filled {
  border-color: var(--border-default);
  background: var(--bg-card);
  border-left: 2px solid var(--accent);
}

.slot-left {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
  flex: 1;
}

.slot-cat {
  font-family: var(--font-mono);
  font-size: 10px;
  font-weight: 500;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
}

.slot-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.slot-placeholder {
  font-size: 12px;
  color: var(--text-muted);
  font-family: var(--font-mono);
}

.slot-price {
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 500;
  color: var(--price-amber);
  white-space: nowrap;
}

.remove-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  padding: 8px;
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-sm);
  background: transparent;
  color: var(--text-muted);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.remove-btn:hover {
  color: var(--danger);
  border-color: var(--danger);
  box-shadow: 0 0 6px var(--danger-glow);
}

.compare-btn {
  width: 100%;
  margin-top: 16px;
  padding: 12px 20px;
  background: transparent;
  color: var(--accent);
  border: 1px solid var(--accent);
  border-radius: var(--radius-sm);
  font-family: var(--font-display);
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 2px;
  cursor: pointer;
  transition: all var(--transition-base);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  position: relative;
  overflow: hidden;
}

.compare-btn::before {
  content: '';
  position: absolute;
  inset: 0;
  background: var(--accent);
  transform: translateX(-101%);
  transition: transform 250ms ease;
  z-index: 0;
}

.compare-btn:hover::before {
  transform: translateX(0);
}

.compare-btn:hover {
  color: var(--bg-deep);
}

.compare-btn .btn-text,
.compare-btn .btn-arrow {
  position: relative;
  z-index: 1;
  transition: transform var(--transition-base);
}

.compare-btn:hover .btn-arrow {
  transform: translateX(3px);
}

.compare-btn:disabled {
  color: var(--text-muted);
  border-color: var(--border-subtle);
  cursor: not-allowed;
}

.compare-btn:disabled::before {
  display: none;
}
</style>
