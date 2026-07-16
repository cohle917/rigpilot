import { describe, it, expect, beforeEach } from 'vitest'
import { nextTick } from 'vue'
import { setActivePinia, createPinia } from 'pinia'
import { useBuildStore } from '../stores/build.js'

describe('buildStore', () => {
  beforeEach(() => {
    localStorage.clear()
    setActivePinia(createPinia())
  })

  it('starts with empty selection', () => {
    const store = useBuildStore()
    expect(store.selectedComponents).toEqual({})
  })

  it('selectComponent sets component by category', () => {
    const store = useBuildStore()
    const cpu = { id: 1, categoryId: 1, name: 'i5-14600KF', priceMin: 1800, priceMax: 2000, brand: 'Intel' }

    store.selectComponent(1, cpu)

    expect(store.selectedComponents[1]).toEqual(cpu)
  })

  it('removeComponent clears selection for a category', () => {
    const store = useBuildStore()
    const cpu = { id: 1, categoryId: 1, name: 'i5-14600KF', priceMin: 1800, priceMax: 2000, brand: 'Intel' }

    store.selectComponent(1, cpu)
    expect(store.selectedComponents[1]).toBeDefined()

    store.removeComponent(1)
    expect(store.selectedComponents[1]).toBeUndefined()
  })

  it('totalPriceMin sums all selected component priceMin values', () => {
    const store = useBuildStore()
    store.selectComponent(1, { id: 1, categoryId: 1, name: 'CPU', priceMin: 1800, priceMax: 2000 })
    store.selectComponent(2, { id: 10, categoryId: 2, name: 'MB', priceMin: 1000, priceMax: 1150 })

    expect(store.totalPriceMin).toBe(2800)
  })

  it('totalPriceMax sums all selected component priceMax values', () => {
    const store = useBuildStore()
    store.selectComponent(1, { id: 1, categoryId: 1, name: 'CPU', priceMin: 1800, priceMax: 2000 })
    store.selectComponent(3, { id: 30, categoryId: 3, name: 'GPU', priceMin: 4500, priceMax: 4900 })

    expect(store.totalPriceMax).toBe(6900)
  })

  it('selectedIds returns array of selected component ids', () => {
    const store = useBuildStore()
    store.selectComponent(1, { id: 1, categoryId: 1, name: 'CPU', priceMin: 1800, priceMax: 2000 })
    store.selectComponent(3, { id: 30, categoryId: 3, name: 'GPU', priceMin: 4500, priceMax: 4900 })

    expect(store.selectedIds).toEqual([1, 30])
  })

  it('selectedCategoriesCount returns count of selected categories', () => {
    const store = useBuildStore()
    store.selectComponent(1, { id: 1, categoryId: 1, name: 'CPU', priceMin: 1800, priceMax: 2000 })
    store.selectComponent(3, { id: 30, categoryId: 3, name: 'GPU', priceMin: 4500, priceMax: 4900 })

    expect(store.selectedCategoriesCount).toBe(2)
  })

  it('clearAll resets everything', () => {
    const store = useBuildStore()
    store.selectComponent(1, { id: 1, categoryId: 1, name: 'CPU', priceMin: 1800, priceMax: 2000 })
    store.clearAll()

    expect(store.selectedComponents).toEqual({})
    expect(store.totalPriceMin).toBe(0)
  })

  it('restores the current build from local storage', async () => {
    const store = useBuildStore()
    const cpu = { id: 1, categoryId: 1, name: 'CPU', priceMin: 1800, priceMax: 2000 }
    store.selectComponent(1, cpu)
    await nextTick()

    setActivePinia(createPinia())
    const restoredStore = useBuildStore()

    expect(restoredStore.selectedComponents[1]).toEqual(cpu)
  })
})
