<template>
  <div class="price-summary">
    <div class="ps-grid">
      <div class="ps-item">
        <span class="ps-label">最低</span>
        <span class="ps-value">¥{{ totalMin.toLocaleString() }}</span>
      </div>
      <div class="ps-divider"></div>
      <div class="ps-item">
        <span class="ps-label">最高</span>
        <span class="ps-value">¥{{ totalMax.toLocaleString() }}</span>
      </div>
    </div>
    <div class="ps-footnote">参考总价区间</div>
  </div>
</template>

<script setup>
defineProps({
  totalMin: { type: Number, required: true },
  totalMax: { type: Number, required: true }
})
</script>

<style scoped>
.price-summary {
  padding: 16px;
  margin-top: 14px;
  background: var(--bg-card);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-md);
  position: relative;
  overflow: hidden;
}

/* Corner trace decoration */
.price-summary::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 20px;
  height: 1px;
  background: var(--accent);
  opacity: 0.4;
}

.price-summary::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 1px;
  height: 20px;
  background: var(--accent);
  opacity: 0.4;
}

.ps-grid {
  display: flex;
  align-items: center;
  gap: 0;
}

.ps-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.ps-divider {
  width: 1px;
  height: 28px;
  background: var(--border-default);
}

.ps-label {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 2px;
}

.ps-value {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 700;
  color: var(--price-amber);
  letter-spacing: 0.5px;
}

.ps-footnote {
  margin-top: 8px;
  text-align: center;
  font-size: 10px;
  color: var(--text-muted);
  letter-spacing: 1px;
}
</style>
