<template>
  <div class="component-grid">
    <div v-if="components.length === 0" class="empty">
      当前品类暂无配件
    </div>
    <ComponentCard
      v-for="comp in components"
      :key="comp.id"
      :component="comp"
      :selected="selectedId === comp.id"
      @select="$emit('select', comp)"
    />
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
.component-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 12px;
}
.empty {
  color: #999;
  font-size: 14px;
  padding: 40px;
  text-align: center;
}
</style>
