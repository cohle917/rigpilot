import { defineStore } from 'pinia'
import { computed, ref, watch } from 'vue'

const STORAGE_KEY = 'rigpilot-build'

function loadSavedBuild() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    const parsed = saved ? JSON.parse(saved) : {}
    return parsed && typeof parsed === 'object' && !Array.isArray(parsed) ? parsed : {}
  } catch {
    return {}
  }
}

function saveBuild(value) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(value))
  } catch {
    // Storage can be unavailable in private or restricted browser contexts.
  }
}

export const useBuildStore = defineStore('build', () => {
  const selectedComponents = ref(loadSavedBuild())

  watch(selectedComponents, saveBuild, { deep: true })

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
