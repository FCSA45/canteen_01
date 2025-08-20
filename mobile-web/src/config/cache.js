/**
 * 应用缓存配置
 * 定义不同类型资源的缓存策略
 */

// 缓存版本 - 当修改缓存策略时需要更新此版本号
export const CACHE_VERSION = '1.0.0';

// 缓存名称
export const CACHE_NAMES = {
  STATIC: `static-cache-v${CACHE_VERSION}`,
  DYNAMIC: `dynamic-cache-v${CACHE_VERSION}`,
  IMAGES: `images-cache-v${CACHE_VERSION}`,
  API: `api-cache-v${CACHE_VERSION}`,
  USER: `user-cache-v${CACHE_VERSION}`
};

// 预缓存的静态资源列表 - 应用核心资源，保证离线时可用
export const PRECACHE_ASSETS = [
  '/',
  '/index.html',
  '/assets/js/vendor.js',
  '/assets/js/app.js',
  '/assets/css/app.css',
  '/favicon.ico',
  '/icons/icon-192x192.png',
  '/icons/icon-512x512.png'
];

// 缓存过期策略
export const EXPIRATION = {
  STATIC: {
    maxAgeSeconds: 30 * 24 * 60 * 60, // 30天
    maxEntries: 100
  },
  IMAGES: {
    maxAgeSeconds: 7 * 24 * 60 * 60, // 7天
    maxEntries: 100
  },
  API: {
    maxAgeSeconds: 24 * 60 * 60, // 1天
    maxEntries: 50
  },
  DYNAMIC: {
    maxAgeSeconds: 7 * 24 * 60 * 60, // 7天
    maxEntries: 50
  }
};

// API缓存策略配置
export const API_CACHE_CONFIG = {
  // 使用缓存优先策略的API端点
  CACHE_FIRST: [
    '/api/restaurants',
    '/api/categories',
    '/api/config'
  ],
  
  // 使用网络优先策略的API端点
  NETWORK_FIRST: [
    '/api/dishes',
    '/api/orders/history'
  ],
  
  // 使用仅网络策略的API端点（不缓存）
  NETWORK_ONLY: [
    '/api/orders/create',
    '/api/orders/update',
    '/api/auth/login',
    '/api/auth/logout',
    '/api/user/profile'
  ]
};

// 缓存清理配置
export const CACHE_CLEANUP = {
  // 定期清理过期缓存的时间间隔（毫秒）
  INTERVAL: 24 * 60 * 60 * 1000, // 24小时
  
  // 当存储空间不足时优先清理的缓存类型（按优先级排序）
  PRIORITY: [
    CACHE_NAMES.DYNAMIC,
    CACHE_NAMES.IMAGES,
    CACHE_NAMES.API,
    CACHE_NAMES.STATIC
  ]
};

// 缓存工具函数
export const cacheUtils = {
  /**
   * 清除所有缓存
   * @returns {Promise<boolean>} 是否成功清除
   */
  clearAllCaches: async () => {
    try {
      const cacheKeys = await caches.keys();
      await Promise.all(
        cacheKeys.map(key => caches.delete(key))
      );
      return true;
    } catch (error) {
      console.error('清除缓存失败:', error);
      return false;
    }
  },
  
  /**
   * 清除特定版本的缓存
   * @param {string} version 缓存版本号
   * @returns {Promise<boolean>} 是否成功清除
   */
  clearCachesByVersion: async (version) => {
    try {
      const cacheKeys = await caches.keys();
      const targetCaches = cacheKeys.filter(key => key.includes(`-v${version}`));
      await Promise.all(
        targetCaches.map(key => caches.delete(key))
      );
      return true;
    } catch (error) {
      console.error(`清除版本 ${version} 的缓存失败:`, error);
      return false;
    }
  },
  
  /**
   * 清除用户相关的缓存
   * @returns {Promise<boolean>} 是否成功清除
   */
  clearUserCache: async () => {
    try {
      await caches.delete(CACHE_NAMES.USER);
      return true;
    } catch (error) {
      console.error('清除用户缓存失败:', error);
      return false;
    }
  }
};

export default {
  CACHE_VERSION,
  CACHE_NAMES,
  PRECACHE_ASSETS,
  EXPIRATION,
  API_CACHE_CONFIG,
  CACHE_CLEANUP,
  cacheUtils
}; 