import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 5000
})

api.interceptors.response.use(
  response => response.data,
  error => {
    const message = error.response?.data?.message || '网络错误，请稍后重试'
    console.error('API Error:', message)
    return Promise.reject(error)
  }
)

export function fetchCategories() {
  return api.get('/categories')
}

export function fetchComponents(categoryId) {
  return api.get('/components', { params: { categoryId } })
}

export function fetchComponent(id) {
  return api.get(`/components/${id}`)
}

export function searchComponents(keyword, categoryId) {
  return api.get('/components/search', { params: { keyword, categoryId } })
}

export function generatePriceLinks(componentIds) {
  return api.post('/price/links', { componentIds })
}
