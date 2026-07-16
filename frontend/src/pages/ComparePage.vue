<template>
  <div class="compare-page">
    <div class="header">
      <button class="back-btn" @click="$router.push('/')">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
          <path d="m15 18-6-6 6-6"/>
        </svg>
        返回选配
      </button>
      <h2>京东比价</h2>
    </div>

    <div v-if="components.length > 0" class="summary">
      <div class="sum-stat">
        <span class="sum-num">{{ components.length }}</span>
        <span class="sum-unit">件配件</span>
      </div>
      <div class="sum-divider"></div>
      <div class="sum-stat">
        <span class="sum-num">¥{{ store.totalPriceMin.toLocaleString() }}</span>
        <span class="sum-unit">~ ¥{{ store.totalPriceMax.toLocaleString() }}</span>
      </div>
    </div>

    <div v-if="loading" class="loading">
      <div class="loading-spinner"></div>
      <span>生成比价链接中...</span>
    </div>

    <div v-else-if="error" class="load-error" role="alert">
      <span>{{ error }}</span>
      <button type="button" class="retry-btn" @click="loadLinks">重新获取</button>
    </div>

    <div v-else-if="components.length > 0" class="compare-list">
      <div
        v-for="(comp, idx) in components"
        :key="comp.id"
        :class="['compare-row', { viewed: clickedIds.has(comp.id) }]"
        :style="{ animationDelay: idx * 40 + 'ms' }"
      >
        <div class="row-info">
          <span class="row-brand">{{ comp.brand }}</span>
          <span class="row-name">{{ comp.name }}</span>
        </div>
        <div class="row-price">
          ¥{{ comp.priceMin }} ~ ¥{{ comp.priceMax }}
        </div>
        <button
          v-if="links[comp.id]"
          class="row-btn"
          @click="openLink(comp)"
        >
          {{ clickedIds.has(comp.id) ? '已查看 ✓' : '去比价 →' }}
        </button>
        <span v-else class="row-wait">暂无链接</span>
      </div>
    </div>

    <div v-else class="empty">
      <div class="empty-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="40" height="40">
          <circle cx="11" cy="11" r="8"/><path d="m21 21-4.35-4.35"/>
        </svg>
      </div>
      <p>还没有添加配件</p>
      <router-link to="/" class="empty-link">去选配 →</router-link>
    </div>
  </div>
</template>

<script setup>
import { reactive, computed, onMounted, ref } from 'vue'
import { useBuildStore } from '../stores/build.js'
import { generatePriceLinks } from '../api/index.js'

const store = useBuildStore()
const links = reactive({})
const clickedIds = reactive(new Set())
const loading = ref(true)
const error = ref('')

const components = computed(() =>
  Object.values(store.selectedComponents)
)

function openLink(comp) {
  if (links[comp.id]) {
    clickedIds.add(comp.id)
    const opened = window.open(links[comp.id], '_blank', 'noopener,noreferrer')
    if (opened) opened.opener = null
  }
}

async function loadLinks() {
  if (store.selectedIds.length === 0) {
    loading.value = false
    return
  }
  loading.value = true
  error.value = ''
  try {
    const result = await generatePriceLinks(store.selectedIds)
    Object.keys(links).forEach(id => delete links[id])
    result.forEach(link => {
      links[link.componentId] = link.url
    })
  } catch {
    error.value = '比价链接获取失败，请检查网络后重试。'
  } finally {
    loading.value = false
  }
}

onMounted(loadLinks)
</script>

<style scoped>
.compare-page {
  max-width: 720px;
  margin: 0 auto;
  padding: 48px 20px;
}

.header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 28px;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-sm);
  background: var(--bg-card);
  color: var(--text-secondary);
  cursor: pointer;
  font-size: 13px;
  padding: 6px 12px;
  font-family: var(--font-body);
  transition: all var(--transition-fast);
}

.back-btn:hover {
  color: var(--text-primary);
  border-color: var(--text-muted);
}

h2 {
  margin: 0;
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 600;
  color: var(--text-primary);
  letter-spacing: 1px;
}

.summary {
  display: flex;
  align-items: center;
  gap: 0;
  padding: 16px 20px;
  background: var(--bg-card);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-md);
  margin-bottom: 28px;
}

.sum-stat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.sum-divider {
  width: 1px;
  height: 36px;
  background: var(--border-default);
}

.sum-num {
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 700;
  color: var(--price-amber);
}

.sum-unit {
  font-size: 11px;
  color: var(--text-muted);
  letter-spacing: 0.5px;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  padding: 60px 20px;
  color: var(--text-muted);
  font-size: 13px;
}

.loading-spinner {
  width: 28px;
  height: 28px;
  border: 2px solid var(--border-default);
  border-top-color: var(--accent);
  border-radius: 50%;
  animation: spin 700ms linear infinite;
}

.load-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 56px 20px;
  color: var(--danger);
  text-align: center;
}

.retry-btn {
  min-width: 112px;
  min-height: 44px;
  padding: 8px 16px;
  border: 1px solid var(--danger);
  border-radius: var(--radius-sm);
  background: transparent;
  color: var(--text-primary);
  cursor: pointer;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.compare-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.compare-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 16px;
  background: var(--bg-card);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-sm);
  transition: all var(--transition-fast);
  animation: rowEnter 350ms ease backwards;
}

@keyframes rowEnter {
  from { opacity: 0; transform: translateX(-8px); }
  to { opacity: 1; transform: translateX(0); }
}

.compare-row:hover {
  border-color: var(--text-muted);
  background: var(--bg-card-hover);
}

.compare-row.viewed {
  opacity: 0.55;
}

.row-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.row-brand {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
}

.row-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.row-price {
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--price-amber);
  white-space: nowrap;
  flex-shrink: 0;
}

.row-btn {
  padding: 7px 16px;
  border: 1px solid var(--accent);
  border-radius: var(--radius-sm);
  background: transparent;
  color: var(--accent);
  cursor: pointer;
  font-family: var(--font-body);
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
  transition: all var(--transition-fast);
  flex-shrink: 0;
}

.row-btn:hover {
  background: var(--accent);
  color: var(--bg-deep);
}

.row-wait {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--text-muted);
  flex-shrink: 0;
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 80px 20px;
  color: var(--text-muted);
}

.empty-icon { opacity: 0.25; }

.empty p {
  font-size: 15px;
}

.empty-link {
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--accent);
  padding: 8px 20px;
  border: 1px solid var(--accent);
  border-radius: var(--radius-sm);
  transition: all var(--transition-fast);
}

.empty-link:hover {
  background: var(--accent-dim);
}

@media (max-width: 600px) {
  .compare-page {
    padding: 24px 16px 40px;
  }

  .header {
    align-items: flex-start;
  }

  .compare-row {
    align-items: stretch;
    flex-wrap: wrap;
    gap: 10px;
  }

  .row-info {
    flex-basis: 100%;
  }

  .row-price {
    flex: 1;
    align-self: center;
  }

  .row-btn {
    min-height: 44px;
  }
}
</style>
