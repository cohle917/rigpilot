<template>
  <div class="category-tabs">
    <button
      v-for="cat in categories"
      :key="cat.id"
      :class="['tab', { active: cat.id === activeCategoryId }]"
      @click="$emit('select', cat.id)"
    >
      {{ cat.name }}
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
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.tab {
  padding: 8px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  background: #fff;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  transition: all 0.2s;
}
.tab:hover {
  border-color: #409eff;
  color: #409eff;
}
.tab.active {
  background: #409eff;
  border-color: #409eff;
  color: #fff;
}
</style>
