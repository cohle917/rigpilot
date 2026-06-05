<template>
  <div class="price-summary">
    <div class="total-label">参考总价</div>
    <div class="total-range">¥{{ totalMin }} ~ ¥{{ totalMax }}</div>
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
  text-align: center;
  padding: 14px;
  margin-top: 12px;
  background: #fef0d5;
  border-radius: 8px;
}
.total-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}
.total-range {
  font-size: 22px;
  font-weight: 700;
  color: #e6a23c;
}
</style>
