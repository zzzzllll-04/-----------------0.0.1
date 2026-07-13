/**
 * 商丘市智能农田管理系统 — 统一数据访问模块
 *
 * 本模块汇总所有基础数据，提供统一的数据访问接口。
 * 数据来源：商丘市统计局、农业农村局、气象局等官方渠道。
 *
 * 使用方式：
 *   import { districtData, agriStats, climateData } from '@/data'
 *   // 或按需导入
 *   import { getDistrictList, getCropVarieties } from '@/data'
 */

// ============================================================
// 数据文件导入
// ============================================================

import districtRaw from './行政区划数据.json'
import agriStatsRaw from './农业统计数据.json'
import climateRaw from './气候数据.json'
import soilRaw from './土壤数据.json'
import cropVarietyRaw from './作物品种数据.json'
import pestRaw from './病虫害数据.json'
import geoProductRaw from './地理标志农产品.json'
import facilityAgriRaw from './设施农业数据.json'
import priceRaw from './农产品价格数据.json'
import highStandardFarmlandRaw from './高标准农田数据.json'

// ============================================================
// 原始数据导出（供高级使用）
// ============================================================

export const districtData = districtRaw
export const agriStats = agriStatsRaw
export const climateData = climateRaw
export const soilData = soilRaw
export const cropVarietyData = cropVarietyRaw
export const pestData = pestRaw
export const geoProductData = geoProductRaw
export const facilityAgriData = facilityAgriRaw
export const priceData = priceRaw
export const highStandardFarmlandData = highStandardFarmlandRaw

// ============================================================
// 便捷访问方法
// ============================================================

/**
 * 获取所有区县列表（含县级市）
 * @returns {Array} 区县数组，每项含 name, code, type, subdistricts, towns, townships
 */
export function getDistrictList() {
  return districtRaw.districts
}

/**
 * 根据区县编码获取区县信息
 * @param {string} code - 行政区划代码（如 '411481'）
 * @returns {Object|null}
 */
export function getDistrictByCode(code) {
  return districtRaw.districts.find(d => d.code === code) || null
}

/**
 * 获取某区县下的所有乡镇（含街道和乡）
 * @param {string} districtCode - 区县代码
 * @returns {Object} { subdistricts: [], towns: [], townships: [] }
 */
export function getTownsByDistrict(districtCode) {
  const district = getDistrictByCode(districtCode)
  if (!district) return { subdistricts: [], towns: [], townships: [] }
  return {
    subdistricts: district.subdistricts || [],
    towns: district.towns || [],
    townships: district.townships || []
  }
}

/**
 * 获取全市乡镇总数统计
 * @returns {Object} { totalSubdistricts, totalTowns, totalTownships }
 */
export function getTownStatistics() {
  return districtRaw.city.summary
}

/**
 * 获取农业核心指标（耕地面积、粮食产量等）
 * @returns {Object}
 */
export function getAgricultureOverview() {
  return {
    farmland: agriStatsRaw.farmland,
    plantingArea2024: agriStatsRaw.plantingArea2024,
    grainYield2024: agriStatsRaw.grainYield2024,
    grainYield2025: agriStatsRaw.grainYield2025,
    perMuYield2024: agriStatsRaw.perMuYield2024,
    agriculturalEconomy: agriStatsRaw.agriculturalEconomy2024
  }
}

/**
 * 获取气候核心指标
 * @returns {Object}
 */
export function getClimateOverview() {
  return {
    type: climateRaw.climateType,
    temperature: climateRaw.temperature,
    precipitation: climateRaw.precipitation,
    sunshine: climateRaw.sunshine,
    frost: climateRaw.frost,
    growingSeason: climateRaw.growingSeason
  }
}

/**
 * 获取土壤概览（类型、养分）
 * @returns {Object}
 */
export function getSoilOverview() {
  return {
    primarySoil: soilRaw.soilTypes.primary,
    overallFertility: soilRaw.overallFertility,
    improvementNeeds: soilRaw.improvement.mainIssues
  }
}

/**
 * 获取小麦品种推荐（按区县）
 * @param {string} districtName - 区县名称（可选），不传则返回全市省级推荐
 * @returns {Object}
 */
export function getWheatVarieties(districtName) {
  const wheat = cropVarietyRaw.wheat
  if (districtName === '睢县' && wheat.suixianRecommendations) {
    return wheat.suixianRecommendations
  }
  return {
    leadingVarieties: wheat.leadingVarieties,
    supportingVarieties: wheat.supportingVarieties,
    demonstrationVarieties: wheat.demonstrationVarieties,
    lateVarieties: wheat.lateVarieties
  }
}

/**
 * 获取玉米品种推荐
 * @param {string} districtName - 区县名称（可选）
 * @returns {Object}
 */
export function getCornVarieties(districtName) {
  const corn = cropVarietyRaw.corn
  if (districtName === '永城市' && corn.yongchengRecommendations) {
    return corn.yongchengRecommendations
  }
  return corn.provincialLeading2024
}

/**
 * 获取小麦病虫害防治方案
 * @returns {Object}
 */
export function getWheatPestControl() {
  return pestRaw.wheat
}

/**
 * 获取玉米病虫害防治方案
 * @returns {Object}
 */
export function getCornPestControl() {
  return pestRaw.corn
}

/**
 * 根据病虫害名称搜索防治方案
 * @param {string} keyword - 病虫害名称关键词
 * @returns {Array} 匹配的病虫害防治信息
 */
export function searchPestControl(keyword) {
  const results = []
  const search = (items, cropType) => {
    items.forEach(item => {
      if (item.name.includes(keyword) || item.pathogen?.includes(keyword)) {
        results.push({ ...item, cropType })
      }
    })
  }
  search(pestRaw.wheat.diseases, '小麦')
  search(pestRaw.wheat.pests, '小麦')
  search(pestRaw.corn.diseases, '玉米')
  search(pestRaw.corn.pests, '玉米')
  return results
}

/**
 * 获取地理标志产品列表
 * @param {string} county - 按区县筛选（可选）
 * @returns {Array}
 */
export function getGeographicalIndicationProducts(county) {
  const products = geoProductRaw.geographicalIndicationProducts
  if (county) {
    return products.filter(p => p.county === county)
  }
  return products
}

/**
 * 获取设施农业数据
 * @param {string} district - 按区县筛选（可选）
 * @returns {Array}
 */
export function getFacilityAgriculture(district) {
  const areas = facilityAgriRaw.byDistrict
  if (district) {
    return areas.filter(a => a.district === district)
  }
  return areas
}

/**
 * 获取农产品价格信息
 * @param {string} cropType - 作物类型：'wheat'|'corn'|'soybean'|'peanut'
 * @returns {Object}
 */
export function getCropPrice(cropType) {
  const prices = priceRaw.marketPrices
  return prices[cropType] || null
}

/**
 * 获取最低收购价格
 * @param {string} cropType - 作物类型：'wheat'|'rice'
 * @returns {Object}
 */
export function getMinimumPurchasePrice(cropType) {
  return priceRaw.minimumPurchasePrices[cropType] || null
}

/**
 * 获取高标准农田概览
 * @param {string} district - 按区县筛选（可选）
 * @returns {Object|Array}
 */
export function getHighStandardFarmland(district) {
  if (district) {
    const data = highStandardFarmlandRaw.annualConstructionByDistrict.data
    const idx = highStandardFarmlandRaw.annualConstructionByDistrict.data
      .findIndex(d => d.district === district)
    if (idx >= 0) return data[idx]
    return null
  }
  return {
    summary: highStandardFarmlandRaw.summary,
    layout: highStandardFarmlandRaw.summary.layoutDescription,
    construction2024: highStandardFarmlandRaw.construction2024,
    construction2025: highStandardFarmlandRaw.construction2025
  }
}

/**
 * 获取数据来源信息
 * @returns {Object} 所有数据文件的来源和更新日期
 */
export function getDataSourceInfo() {
  return {
    district: { source: districtRaw.source, updateDate: districtRaw.updateDate },
    agriStats: { source: agriStatsRaw.source, dataYear: agriStatsRaw.dataYear },
    climate: { source: climateRaw.source, climateType: climateRaw.climateType },
    soil: { source: soilRaw.source },
    cropVariety: { source: cropVarietyRaw.source, region: cropVarietyRaw.regionCategory },
    pest: { source: pestRaw.source, updateDate: pestRaw.updateDate },
    geoProduct: { source: geoProductRaw.source, updateDate: geoProductRaw.updateDate },
    facilityAgri: { source: facilityAgriRaw.source, updateDate: facilityAgriRaw.updateDate },
    price: { source: priceRaw.source, updateDate: priceRaw.updateDate },
    highStandardFarmland: { source: highStandardFarmlandRaw.source, updateDate: highStandardFarmlandRaw.updateDate }
  }
}
