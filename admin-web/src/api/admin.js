// 导入所有管理相关的API
import * as order from './order'
import * as dish from './dish'
import * as menu from './menu'
import * as window from './window'
import * as staff from './staff'
import * as inventory from './inventory'
import * as statistics from './statistics'
import * as traffic from './traffic'
import * as dashboard from './dashboard'
import * as canteen from './canteen'
import { accountAPI } from './account'  // 修改为命名导入
import { settingsAPI } from './settings'  // 导入 settingsAPI

// 导出所有API
export const orderAPI = order
export const dishAPI = dish
export const menuAPI = menu
export const windowAPI = window
export const staffAPI = staff
export const inventoryAPI = inventory
export const statisticsAPI = statistics
export const trafficAPI = traffic
export const dashboardAPI = dashboard
export const canteenAPI = canteen
export { accountAPI, settingsAPI }  // 导出 settingsAPI 