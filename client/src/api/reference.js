/**
 * 参考数据 API 模块
 */
const BASE = '/api/v1/reference'

export async function fetchAgriStatsOverview() {
  const res = await fetch(`${BASE}/agri-stats/overview`)
  return res.json()
}

export async function fetchAgriStatsByYear(year = 2024) {
  const res = await fetch(`${BASE}/agri-stats/by-year?year=${year}`)
  return res.json()
}

export async function fetchCropVarieties(cropType, recommendLevel) {
  const params = new URLSearchParams()
  if (cropType) params.set('cropType', cropType)
  if (recommendLevel) params.set('recommendLevel', recommendLevel)
  const res = await fetch(`${BASE}/crop-varieties?${params}`)
  return res.json()
}

export async function fetchGeoProducts(county, category) {
  const params = new URLSearchParams()
  if (county) params.set('county', county)
  if (category) params.set('category', category)
  const res = await fetch(`${BASE}/geo-products?${params}`)
  return res.json()
}

export async function fetchGeoProductsStats() {
  const res = await fetch(`${BASE}/geo-products/stats`)
  return res.json()
}

export async function fetchPestKnowledge(type, keyword) {
  const params = new URLSearchParams()
  if (type) params.set('pestType', type)
  if (keyword) params.set('keyword', keyword)
  const res = await fetch(`/api/v1/pest/knowledge/list?${params}`)
  return res.json()
}

export async function fetchClimate() {
  const res = await fetch(`${BASE}/climate`)
  return res.json()
}

export async function fetchCropPrices(cropType, priceType) {
  const params = new URLSearchParams()
  if (cropType) params.set('cropType', cropType)
  if (priceType) params.set('priceType', priceType)
  const res = await fetch(`${BASE}/crop-prices?${params}`)
  return res.json()
}

export async function fetchFacilityAgri(district) {
  const params = new URLSearchParams()
  if (district) params.set('district', district)
  const res = await fetch(`${BASE}/facility-agri?${params}`)
  return res.json()
}

// ==================== 天气（实时 + 历史） ====================
export async function fetchWeatherRealtime(city = '商丘市') {
  const res = await fetch(`/api/v1/weather/realtime?city=${encodeURIComponent(city)}`)
  return res.json()
}

export async function fetchWeatherHistory(city = '商丘市', days = 7) {
  const res = await fetch(`/api/v1/weather/history?city=${encodeURIComponent(city)}&days=${days}`)
  return res.json()
}

export async function fetchWeatherFetch(city = '商丘市') {
  const res = await fetch(`/api/v1/weather/fetch?city=${encodeURIComponent(city)}`, { method: 'POST' })
  return res.json()
}
