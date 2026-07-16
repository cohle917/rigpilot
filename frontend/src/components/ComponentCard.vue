<template>
  <button
    type="button"
    :class="['component-card', { selected }]"
    :aria-pressed="selected"
    :aria-label="`${component.name}，参考价 ${component.priceMin} 到 ${component.priceMax} 元`"
    @click="$emit('select', component)"
  >
    <div class="card-top">
      <span class="brand">{{ component.brand }}</span>
      <div v-if="selected" class="check-mark">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" width="14" height="14">
          <path d="M20 6 9 17l-5-5"/>
        </svg>
      </div>
    </div>
    <div class="name">{{ component.name }}</div>
    <div class="card-bottom">
      <div class="price-tag">
        <span class="price-label">参考价</span>
        <span class="price-value">¥{{ component.priceMin }}~{{ component.priceMax }}</span>
      </div>
      <div class="corner-accent"></div>
    </div>
  </button>
</template>

<script setup>
defineProps({
  component: { type: Object, required: true },
  selected: { type: Boolean, default: false }
})

defineEmits(['select'])
</script>

<style scoped>
.component-card {
  width: 100%;
  text-align: left;
  font-family: inherit;
  color: inherit;
  padding: 16px;
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-base);
  background: var(--bg-card);
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  gap: 8px;
  appearance: none;
}

.component-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--accent), transparent);
  opacity: 0;
  transition: opacity var(--transition-base);
}

.component-card:hover {
  border-color: var(--text-muted);
  background: var(--bg-card-hover);
  transform: translateY(-1px);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.4);
}

.component-card:hover::before {
  opacity: 0.6;
}

.component-card.selected {
  border-color: var(--border-active);
  background: var(--accent-dim);
  box-shadow:
    0 0 0 1px var(--border-active),
    0 0 20px var(--accent-dim);
}

.component-card.selected::before {
  opacity: 1;
}

.card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.brand {
  font-family: var(--font-mono);
  font-size: 10px;
  font-weight: 500;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 1.5px;
}

.check-mark {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: var(--accent);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--bg-deep);
  animation: checkIn 300ms cubic-bezier(0.34, 1.56, 0.64, 1);
}

@keyframes checkIn {
  from { transform: scale(0); }
  to { transform: scale(1); }
}

.name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  line-height: 1.4;
  flex: 1;
}

.card-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.price-tag {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.price-label {
  font-size: 10px;
  color: var(--text-muted);
}

.price-value {
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 500;
  color: var(--price-amber);
}

.corner-accent {
  width: 12px;
  height: 12px;
  border-right: 2px solid var(--border-subtle);
  border-bottom: 2px solid var(--border-subtle);
  opacity: 0.6;
}

.component-card.selected .corner-accent {
  border-color: var(--border-active);
  opacity: 1;
}
</style>
