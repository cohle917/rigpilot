<template>
  <div
    :class="['component-card', { selected }]"
    @click="$emit('select', component)"
  >
    <div class="brand">{{ component.brand }}</div>
    <div class="name">{{ component.name }}</div>
    <div class="price">
      ¥{{ component.priceMin }} ~ ¥{{ component.priceMax }}
    </div>
  </div>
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
  padding: 12px 16px;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.component-card:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
}
.component-card.selected {
  border-color: #409eff;
  background: #ecf5ff;
}
.brand {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}
.name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
}
.price {
  font-size: 14px;
  color: #e6a23c;
}
</style>
