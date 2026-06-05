<template>
  <div class="compare-page">
    <div class="header">
      <button class="back-btn" @click="$router.push('/')">← 返回选配</button>
      <h2>去识货比价</h2>
    </div>

    <div class="summary">
      共 {{ components.length }} 件配件 | 参考总价 ¥{{ store.totalPriceMin }} ~ ¥{{ store.totalPriceMax }}
    </div>

    <table v-if="components.length > 0" class="compare-table">
      <thead>
        <tr>
          <th>品牌</th>
          <th>型号</th>
          <th>参考价格</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="comp in components" :key="comp.id">
          <td>{{ comp.brand }}</td>
          <td>{{ comp.name }}</td>
          <td class="price-cell">¥{{ comp.priceMin }} ~ ¥{{ comp.priceMax }}</td>
          <td>
            <a
              :href="links[comp.id]"
              target="_blank"
              class="compare-link"
              @click="markClicked(comp.id)"
            >
              {{ clickedIds.has(comp.id) ? '已查看 ✓' : '去识货比价 →' }}
            </a>
          </td>
        </tr>
      </tbody>
    </table>

    <div v-if="components.length === 0" class="empty">
      还没有添加配件，<router-link to="/">去选配</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useBuildStore } from '../stores/build.js'
import { generatePriceLinks } from '../api/index.js'

const store = useBuildStore()
const links = ref({})
const clickedIds = ref(new Set())

const components = computed(() =>
  Object.values(store.selectedComponents)
)

async function loadLinks() {
  if (store.selectedIds.length === 0) return
  try {
    const result = await generatePriceLinks(store.selectedIds)
    result.forEach(link => {
      links.value[link.componentId] = link.url
    })
  } catch (e) {
    console.error('获取比价链接失败', e)
  }
}

function markClicked(id) {
  clickedIds.value = new Set([...clickedIds.value, id])
}

onMounted(loadLinks)
</script>

<style scoped>
.compare-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
}
.header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}
.back-btn {
  border: none;
  background: none;
  color: #409eff;
  cursor: pointer;
  font-size: 14px;
}
h2 { margin: 0; font-size: 20px; color: #333; }
.summary {
  padding: 14px 18px;
  background: #fef0d5;
  border-radius: 8px;
  margin-bottom: 24px;
  font-size: 15px;
  color: #e6a23c;
}
.compare-table {
  width: 100%;
  border-collapse: collapse;
}
.compare-table th, .compare-table td {
  padding: 12px 14px;
  text-align: left;
  border-bottom: 1px solid #eee;
}
.compare-table th {
  font-size: 13px;
  color: #999;
  font-weight: 500;
}
.price-cell { color: #e6a23c; }
.compare-link {
  color: #409eff;
  text-decoration: none;
  font-size: 14px;
}
.compare-link:hover { text-decoration: underline; }
.empty {
  text-align: center;
  color: #999;
  margin-top: 80px;
  font-size: 16px;
}
</style>
