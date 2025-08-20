import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getCartList } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  // 状态
  const cartList = ref([])
  const loading = ref(false)
  const lastUpdateTime = ref(null)

  // 计算属性
  const totalCount = computed(() => {
    let count = 0
    cartList.value.forEach(cart => {
      cart.items.forEach(item => {
        count += item.quantity
      })
    })
    return count
  })

  const totalPrice = computed(() => {
    let total = 0
    cartList.value.forEach(cart => {
      cart.items.forEach(item => {
        total += item.totalPrice || (item.price * item.quantity)
      })
    })
    return total
  })

  const hasItems = computed(() => {
    return cartList.value.length > 0 && cartList.value.some(cart => cart.items.length > 0)
  })

  // 获取指定餐厅的购物车
  const getRestaurantCart = computed(() => {
    return (restaurantId) => {
      return cartList.value.find(cart => cart.restaurantId === restaurantId)
    }
  })

  // 方法
  const loadCartData = async (force = false) => {
    // 如果不是强制刷新且数据较新，则不重新加载
    if (!force && lastUpdateTime.value && Date.now() - lastUpdateTime.value < 30000) {
      return
    }

    try {
      loading.value = true
      const response = await getCartList()
      
      if (response.code === 200 && response.data) {
        cartList.value = response.data.map(cart => ({
          ...cart,
          items: cart.items.map(item => ({
            ...item,
            selected: false // 初始化选中状态
          }))
        }))
        lastUpdateTime.value = Date.now()
      } else {
        cartList.value = []
      }
    } catch (error) {
      console.error('加载购物车数据失败:', error)
      cartList.value = []
    } finally {
      loading.value = false
    }
  }

  // 添加商品后刷新购物车
  const refreshAfterAdd = async () => {
    await loadCartData(true)
  }

  // 更新商品后刷新购物车
  const refreshAfterUpdate = async () => {
    await loadCartData(true)
  }

  // 删除商品后刷新购物车
  const refreshAfterDelete = async () => {
    await loadCartData(true)
  }

  // 清空本地状态
  const clearLocalState = () => {
    cartList.value = []
    lastUpdateTime.value = null
  }

  // 获取购物车摘要信息（用于其他页面显示）
  const getCartSummary = () => {
    return {
      totalCount: totalCount.value,
      totalPrice: totalPrice.value,
      hasItems: hasItems.value,
      restaurantCount: cartList.value.length
    }
  }

  return {
    // 状态
    cartList,
    loading,
    lastUpdateTime,
    
    // 计算属性
    totalCount,
    totalPrice,
    hasItems,
    getRestaurantCart,
    
    // 方法
    loadCartData,
    refreshAfterAdd,
    refreshAfterUpdate,
    refreshAfterDelete,
    clearLocalState,
    getCartSummary
  }
}) 