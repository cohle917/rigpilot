<template>
  <div class="builder-page">
    <aside class="sidebar">
      <BuildList
        :categories="categories"
        :selected-components="store.selectedComponents"
        :total-price-min="store.totalPriceMin"
        :total-price-max="store.totalPriceMax"
        :selected-categories-count="store.selectedCategoriesCount"
        @select-category="switchCategory"
        @remove="store.removeComponent"
        @compare="goCompare"
      />
    </aside>
    <main class="main">
      <CategoryTabs
        :categories="categories"
        :active-category-id="activeCategoryId"
        @select="switchCategory"
      />
      <input
        v-model="keyword"
        class="search-input"
        type="text"
        placeholder="搜索当前品类..."
        @input="onSearch"
      />
      <ComponentGrid
        :components="displayedComponents"
        :selected-id="selectedIdForCurrentCategory"
        @select="onSelect"
      />
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useBuildStore } from '../stores/build.js'
import { fetchCategories, fetchComponents, searchComponents } from '../api/index.js'
import BuildList from '../components/BuildList.vue'
import CategoryTabs from '../components/CategoryTabs.vue'
import ComponentGrid from '../components/ComponentGrid.vue'

const store = useBuildStore()
const router = useRouter()

const categories = ref([])
const components = ref([])
const activeCategoryId = ref(1)
const keyword = ref('')

async function loadCategories() {
  categories.value = await fetchCategories()
}

async function loadComponents(categoryId) {
  keyword.value = ''
  components.value = await fetchComponents(categoryId)
}

async function onSearch() {
  if (!keyword.value.trim()) {
    await loadComponents(activeCategoryId.value)
    return
  }
  components.value = await searchComponents(keyword.value, activeCategoryId.value)
}

const displayedComponents = computed(() => components.value)

const selectedIdForCurrentCategory = computed(() =>
  store.selectedComponents[activeCategoryId.value]?.id ?? null
)

async function switchCategory(categoryId) {
  activeCategoryId.value = categoryId
  await loadComponents(categoryId)
}

function onSelect(component) {
  store.selectComponent(activeCategoryId.value, component)
}

function goCompare() {
  router.push('/compare')
}

onMounted(async () => {
  await loadCategories()
  if (categories.value.length > 0) {
    activeCategoryId.value = categories.value[0].id
    await loadComponents(activeCategoryId.value)
  }
})
</script>

<style scoped>
.builder-page {
  display: flex;
  height: 100vh;
  overflow: hidden;
}
.sidebar {
  width: 340px;
  border-right: 1px solid #eee;
  overflow-y: auto;
  flex-shrink: 0;
}
.main {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}
.search-input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
  margin-bottom: 16px;
  outline: none;
}
.search-input:focus {
  border-color: #409eff;
}
</style>
