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
      <div class="search-box">
        <label class="sr-only" for="component-search">搜索当前品类</label>
        <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/><path d="m21 21-4.35-4.35"/>
        </svg>
        <input
          id="component-search"
          v-model="keyword"
          class="search-input"
          type="text"
          placeholder="搜索当前品类..."
          @input="scheduleSearch"
        />
        <button
          v-if="keyword"
          type="button"
          class="search-clear"
          aria-label="清空搜索"
          @click="clearSearch"
        >esc</button>
      </div>
      <div v-if="loading" class="request-state" role="status" aria-live="polite">
        正在加载配件…
      </div>
      <div v-else-if="error" class="request-state error-state" role="alert">
        <span>{{ error }}</span>
        <button type="button" class="retry-btn" @click="retryCurrent">重试</button>
      </div>
      <ComponentGrid
        v-else
        :components="displayedComponents"
        :selected-id="selectedIdForCurrentCategory"
        @select="onSelect"
      />
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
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
const loading = ref(false)
const error = ref('')
let searchTimer
let requestSequence = 0

async function loadCategories() {
  categories.value = await fetchCategories()
}

async function loadComponents(categoryId, { resetKeyword = true } = {}) {
  if (resetKeyword) keyword.value = ''
  const sequence = ++requestSequence
  loading.value = true
  error.value = ''
  try {
    const result = await fetchComponents(categoryId)
    if (sequence === requestSequence && categoryId === activeCategoryId.value) {
      components.value = result
    }
  } catch {
    if (sequence === requestSequence) error.value = '配件加载失败，请检查网络后重试。'
  } finally {
    if (sequence === requestSequence) loading.value = false
  }
}

function scheduleSearch() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(performSearch, 250)
}

async function performSearch() {
  const currentKeyword = keyword.value.trim()
  const categoryId = activeCategoryId.value
  if (!currentKeyword) {
    await loadComponents(categoryId, { resetKeyword: false })
    return
  }
  const sequence = ++requestSequence
  loading.value = true
  error.value = ''
  try {
    const result = await searchComponents(currentKeyword, categoryId)
    if (sequence === requestSequence && categoryId === activeCategoryId.value && currentKeyword === keyword.value.trim()) {
      components.value = result
    }
  } catch {
    if (sequence === requestSequence) error.value = '搜索失败，请稍后重试。'
  } finally {
    if (sequence === requestSequence) loading.value = false
  }
}

function clearSearch() {
  keyword.value = ''
  clearTimeout(searchTimer)
  loadComponents(activeCategoryId.value, { resetKeyword: false })
}

function retryCurrent() {
  if (categories.value.length === 0) {
    initialize()
  } else if (keyword.value.trim()) {
    performSearch()
  } else {
    loadComponents(activeCategoryId.value, { resetKeyword: false })
  }
}

const displayedComponents = computed(() => components.value)

const selectedIdForCurrentCategory = computed(() =>
  store.selectedComponents[activeCategoryId.value]?.id ?? null
)

async function switchCategory(categoryId) {
  clearTimeout(searchTimer)
  activeCategoryId.value = categoryId
  await loadComponents(categoryId)
}

function onSelect(component) {
  store.selectComponent(activeCategoryId.value, component)
}

function goCompare() {
  router.push('/compare')
}

async function initialize() {
  loading.value = true
  error.value = ''
  try {
    await loadCategories()
    if (categories.value.length > 0) {
      activeCategoryId.value = categories.value[0].id
      await loadComponents(activeCategoryId.value)
    } else {
      loading.value = false
    }
  } catch {
    loading.value = false
    error.value = '品类加载失败，请检查后端服务后重试。'
  }
}

onMounted(initialize)

onBeforeUnmount(() => {
  clearTimeout(searchTimer)
  requestSequence += 1
})
</script>

<style scoped>
.builder-page {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  width: 350px;
  border-right: 1px solid var(--border-default);
  overflow-y: auto;
  flex-shrink: 0;
  background: var(--bg-sidebar);
  position: relative;
}

/* Subtle scan line on sidebar edge */
.sidebar::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 1px;
  height: 100%;
  background: linear-gradient(
    180deg,
    transparent 0%,
    var(--accent) 30%,
    var(--accent) 32%,
    transparent 33%,
    transparent 100%
  );
  opacity: 0.35;
  animation: scanLine 6s ease-in-out infinite;
}

@keyframes scanLine {
  0%, 100% { transform: translateY(-100%); }
  50% { transform: translateY(100%); }
}

.main {
  flex: 1;
  padding: 24px 28px;
  overflow-y: auto;
  background: var(--bg-deep);
}

.search-box {
  position: relative;
  margin-bottom: 20px;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 16px;
  height: 16px;
  color: var(--text-muted);
  pointer-events: none;
  transition: color var(--transition-base);
}

.search-input {
  width: 100%;
  padding: 10px 70px 10px 38px;
  border: 1px solid var(--border-default);
  border-radius: var(--radius-md);
  background: var(--bg-card);
  color: var(--text-primary);
  font-family: var(--font-body);
  font-size: 13px;
  outline: none;
  transition: all var(--transition-base);
}

.search-input::placeholder {
  color: var(--text-muted);
}

.search-input:focus {
  border-color: var(--border-active);
  box-shadow: 0 0 0 3px var(--accent-dim);
}

.search-input:focus + .search-clear,
.search-input:focus ~ .search-icon {
  color: var(--accent);
}

.search-clear {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--text-muted);
  background: var(--bg-surface);
  padding: 2px 7px;
  border-radius: 2px;
  cursor: pointer;
  text-transform: uppercase;
  letter-spacing: 1px;
  border: 1px solid var(--border-subtle);
  min-height: 44px;
}

.search-clear:hover {
  color: var(--danger);
  border-color: var(--danger-glow);
}

.request-state {
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: var(--text-muted);
  font-size: 13px;
}

.error-state {
  flex-direction: column;
  color: var(--danger);
  text-align: center;
}

.retry-btn {
  min-width: 88px;
  padding: 8px 16px;
  border: 1px solid var(--danger);
  border-radius: var(--radius-sm);
  background: transparent;
  color: var(--text-primary);
  cursor: pointer;
}

@media (max-width: 800px) {
  .builder-page {
    display: block;
    min-height: 100dvh;
    height: auto;
    overflow: visible;
  }

  .sidebar {
    width: 100%;
    max-height: none;
    border-right: 0;
    border-bottom: 1px solid var(--border-default);
    overflow: visible;
  }

  .sidebar::after {
    display: none;
  }

  .main {
    padding: 20px 16px 32px;
    overflow: visible;
  }

  .search-input {
    font-size: 16px;
  }
}
</style>
