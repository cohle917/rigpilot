<template>
  <div class="build-list">
    <h3 class="title">我的配置单</h3>
    <div class="slots">
      <div
        v-for="cat in categories"
        :key="cat.id"
        :class="['slot', { filled: selectedComponents[cat.id] }]"
        @click="$emit('select-category', cat.id)"
      >
        <template v-if="selectedComponents[cat.id]">
          <span class="slot-name">{{ selectedComponents[cat.id].name }}</span>
          <span class="slot-price">
            ¥{{ selectedComponents[cat.id].priceMin }} ~ ¥{{ selectedComponents[cat.id].priceMax }}
          </span>
        </template>
        <template v-else>
          <span class="slot-placeholder">选择{{ cat.name }}</span>
        </template>
        <button
          v-if="selectedComponents[cat.id]"
          class="remove-btn"
          @click.stop="$emit('remove', cat.id)"
        >
          ×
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
      一键比价
    </button>
  </div>
</template>

<script setup>
import PriceSummary from './PriceSummary.vue'

defineProps({
  categories: { type: Array, required: true },
  selectedComponents: { type: Object, required: true },
  totalPriceMin: { type: Number, required: true },
  totalPriceMax: { type: Number, required: true },
  selectedCategoriesCount: { type: Number, required: true }
})

defineEmits(['select-category', 'remove', 'compare'])
</script>

<style scoped>
.build-list {
  padding: 20px;
}
.title {
  font-size: 18px;
  margin-bottom: 16px;
  color: #333;
}
.slots {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.slot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 14px;
  border: 2px dashed #ddd;
  border-radius: 8px;
  cursor: pointer;
  min-height: 48px;
  transition: border-color 0.2s;
}
.slot:hover { border-color: #409eff; }
.slot.filled {
  border-style: solid;
  border-color: #c0c0c0;
  cursor: default;
}
.slot-placeholder { color: #bbb; font-size: 14px; }
.slot-name { font-size: 14px; font-weight: 500; color: #333; }
.slot-price { font-size: 13px; color: #e6a23c; }
.remove-btn {
  border: none;
  background: none;
  font-size: 18px;
  color: #ccc;
  cursor: pointer;
  padding: 0 4px;
}
.remove-btn:hover { color: #e74c3c; }
.compare-btn {
  width: 100%;
  margin-top: 16px;
  padding: 12px;
  background: #409eff;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.2s;
}
.compare-btn:hover { background: #337ecc; }
.compare-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}
</style>
