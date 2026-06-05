import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export const useBuildStore = defineStore('build', () => {
  const selectedComponents = ref({})

  const totalPriceMin = computed(() =>
    Object.values(selectedComponents.value)
      .reduce((sum, c) => sum + (c.priceMin || 0), 0)
  )

  const totalPriceMax = computed(() =>
    Object.values(selectedComponents.value)
      .reduce((sum, c) => sum + (c.priceMax || 0), 0)
  )

  const selectedIds = computed(() =>
    Object.values(selectedComponents.value).map(c => c.id)
  )

  const selectedCategoriesCount = computed(() =>
    Object.keys(selectedComponents.value).length
  )

  function selectComponent(categoryId, component) {
    selectedComponents.value = {
      ...selectedComponents.value,
      [categoryId]: component
    }
  }

  function removeComponent(categoryId) {
    const next = { ...selectedComponents.value }
    delete next[categoryId]
    selectedComponents.value = next
  }

  function clearAll() {
    selectedComponents.value = {}
  }

  return {
    selectedComponents,
    totalPriceMin,
    totalPriceMax,
    selectedIds,
    selectedCategoriesCount,
    selectComponent,
    removeComponent,
    clearAll
  }
})
