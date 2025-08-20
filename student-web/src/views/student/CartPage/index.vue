<template>
  <div class="cart-page">
    <!-- 头部 -->
    <CartHeader
      :has-cart-items="hasCartItems"
      :select-all="selectAll"
      @update:select-all="handleSelectAllChange"
      @clear-all-cart="clearAllCart"
      @go-back="goBack"
    />

    <div class="cart-content">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <div class="loading-spinner">
          <i class="el-icon-loading"></i>
          <span>加载购物车中...</span>
        </div>
      </div>
      
      <!-- 空购物车 -->
      <EmptyCart
        v-else-if="!hasCartItems"
        @go-shopping="goShopping"
      />
      
      <!-- 有商品 -->
      <template v-else>
        <!-- 按餐厅分组 -->
        <CartWindowGroup
          v-for="cart in cartList"
          :key="cart.restaurantId"
          :window-id="cart.restaurantId"
          :items="cart.items"
          :windowSelected="windowSelected[cart.restaurantId]"
          :deliveryTime="getDeliveryTime(cart.restaurantId)"
          :address="cart.restaurantName"
          @update:window-selected="(val) => handleWindowSelectChange(val, cart.restaurantId)"
          @clear-window="clearCart(cart.restaurantId)"
          @checkout="goToCheckout(cart.restaurantId)"
        >
          <template #items>
            <!-- 购物车项 -->
            <CartItem
              v-for="item in cart.items"
              :key="item.id"
              :item="item"
              @update:selected="(val) => handleItemSelectChange(item, cart.restaurantId, val)"
              @update:quantity="(val) => handleQuantityChange(item, cart.restaurantId, val)"
              @delete="deleteCartItem(item, cart.restaurantId)"
            />
          </template>
        </CartWindowGroup>
      </template>
    </div>

    <!-- 底部结算栏 -->
    <CartFooter
      v-if="hasCartItems"
      :select-all="selectAll"
      @update:select-all="handleSelectAllChange"
      :total-price="totalSelectedPrice"
      :selected-items-count="selectedItemsCount"
      @batch-checkout="batchCheckout"
    />

    <!-- 结算确认对话框 -->
    <CheckoutDialog
      :visible="checkoutDialogVisible"
      @update:visible="checkoutDialogVisible = $event"
      :selected-items="selectedItemsForCheckout"
      :submitting="submitting"
      @submit="submitOrder"
      @cancel="checkoutDialogVisible = false"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';

// 导入组件
import CartHeader from './components/CartHeader.vue';
import EmptyCart from './components/EmptyCart.vue';
import CartWindowGroup from './components/CartWindowGroup.vue';
import CartItem from './components/CartItem.vue';
import CartFooter from './components/CartFooter.vue';
import CheckoutDialog from './components/CheckoutDialog.vue';

// 导入API
import { 
  getCartList, 
  updateCartItemQuantity, 
  removeCartItem, 
  clearCart as clearCartAPI, 
  clearAllCarts 
} from '@/api/cart';

const router = useRouter();
const route = useRoute();

// 数据状态
const loading = ref(false);
const cartList = ref([]);

// 结算状态管理
const checkoutDialogVisible = ref(false);
const selectedItemsForCheckout = ref([]);
const currentRestaurantId = ref(null);
const submitting = ref(false);

// 选择状态管理
const selectAll = ref(false);
const windowSelected = ref({});

// 计算属性
const hasCartItems = computed(() => {
  return cartList.value.length > 0 && cartList.value.some(cart => cart.items.length > 0);
});

// 计算总价
const totalSelectedPrice = computed(() => {
  let total = 0;
  cartList.value.forEach(cart => {
    cart.items.forEach(item => {
      if (item.selected) {
        total += item.totalPrice || (item.price * item.quantity);
      }
    });
  });
  return total;
});

// 计算选中的商品数量
const selectedItemsCount = computed(() => {
  let count = 0;
  cartList.value.forEach(cart => {
    cart.items.forEach(item => {
      if (item.selected) {
        count += item.quantity;
      }
    });
  });
  return count;
});

// 判断是否有选中的商品
const hasSelectedItems = computed(() => selectedItemsCount.value > 0);

// 加载购物车数据
const loadCartData = async () => {
  try {
    loading.value = true;
    const response = await getCartList();
    
    if (response.code === 200 && response.data) {
      // 处理后端返回的购物车数据
      cartList.value = response.data.map(cart => ({
        ...cart,
        items: cart.items.map(item => ({
          ...item,
          selected: false // 初始化选中状态
        }))
      }));
      
      // 初始化窗口选择状态
      cartList.value.forEach(cart => {
        windowSelected.value[cart.restaurantId] = false;
      });

      // 若从店铺页携带了 restaurantId，则自动勾选该餐厅商品
      const rid = route.query.restaurantId ? String(route.query.restaurantId) : null;
      if (rid) {
        const target = cartList.value.find(c => String(c.restaurantId) === rid);
        if (target) {
          windowSelected.value[target.restaurantId] = true;
          target.items.forEach(it => (it.selected = true));
          updateSelectAllStatus();
          // 可选：滚动到该餐厅分组（若页面有长列表场景）
          await nextTick();
          const el = document.querySelector(`[data-restaurant-id="${target.restaurantId}"]`);
          if (el && typeof el.scrollIntoView === 'function') {
            el.scrollIntoView({ behavior: 'smooth', block: 'start' });
          }
        }
      }
    } else {
      cartList.value = [];
    }
  } catch (error) {
    console.error('加载购物车失败:', error);
    ElMessage.error('加载购物车失败');
    cartList.value = [];
  } finally {
    loading.value = false;
  }
};

// 处理全选切换
const handleSelectAllChange = (value) => {
  selectAll.value = value;
  cartList.value.forEach(cart => {
    windowSelected.value[cart.restaurantId] = value;
    cart.items.forEach(item => {
      item.selected = value;
    });
  });
};

// 处理窗口全选切换
const handleWindowSelectChange = (value, restaurantId) => {
  windowSelected.value[restaurantId] = value;
  const cart = cartList.value.find(c => c.restaurantId === restaurantId);
  if (cart) {
    cart.items.forEach(item => {
      item.selected = value;
    });
  }
  updateSelectAllStatus();
};

// 处理单个商品选择状态切换
const handleItemSelectChange = (item, restaurantId, value) => {
  item.selected = value;
  
  // 更新窗口选择状态
  const cart = cartList.value.find(c => c.restaurantId === restaurantId);
  if (cart) {
    const allSelected = cart.items.every(item => item.selected);
    windowSelected.value[restaurantId] = allSelected;
  }
  
  // 更新全选状态
  updateSelectAllStatus();
};

// 更新全选状态
const updateSelectAllStatus = () => {
  selectAll.value = cartList.value.every(cart => 
    cart.items.every(item => item.selected)
  );
};

// 处理数量变更
const handleQuantityChange = async (item, restaurantId, value) => {
  if (value <= 0) {
    await deleteCartItem(item, restaurantId);
    return;
  }
  
  try {
    await updateCartItemQuantity(item.id, value);
    item.quantity = value;
    item.totalPrice = item.price * value;
    ElMessage.success('数量更新成功');
    
    // 触发全局购物车更新事件
    window.dispatchEvent(new CustomEvent('cartUpdated'));
  } catch (error) {
    console.error('更新数量失败:', error);
    ElMessage.error('更新数量失败');
  }
};

// 删除购物车项
const deleteCartItem = async (item, restaurantId) => {
  try {
    await removeCartItem(item.id);
    
    // 从本地数据中移除
    const cart = cartList.value.find(c => c.restaurantId === restaurantId);
    if (cart) {
      cart.items = cart.items.filter(i => i.id !== item.id);
      
      // 如果餐厅购物车为空，移除整个餐厅
      if (cart.items.length === 0) {
        cartList.value = cartList.value.filter(c => c.restaurantId !== restaurantId);
        delete windowSelected.value[restaurantId];
      }
    }
    
    ElMessage.success('已删除该商品');
    
    // 触发全局购物车更新事件
    window.dispatchEvent(new CustomEvent('cartUpdated'));
  } catch (error) {
    console.error('删除商品失败:', error);
    ElMessage.error('删除商品失败');
  }
};

// 清空指定餐厅的购物车
const clearCart = async (restaurantId) => {
  try {
    await clearCartAPI(restaurantId);
    
    // 从本地数据中移除
    cartList.value = cartList.value.filter(c => c.restaurantId !== restaurantId);
    delete windowSelected.value[restaurantId];
    
    ElMessage.success('已清空该餐厅商品');
  } catch (error) {
    console.error('清空购物车失败:', error);
    ElMessage.error('清空购物车失败');
  }
};

// 清空所有购物车
const clearAllCart = async () => {
  try {
    await clearAllCarts();
    cartList.value = [];
    windowSelected.value = {};
    ElMessage.success('已清空所有购物车');
  } catch (error) {
    console.error('清空所有购物车失败:', error);
    ElMessage.error('清空所有购物车失败');
  }
};

// 去结算指定餐厅的商品
const goToCheckout = (restaurantId) => {
  currentRestaurantId.value = restaurantId;
  const cart = cartList.value.find(c => c.restaurantId === restaurantId);
  if (cart) {
    selectedItemsForCheckout.value = cart.items.filter(item => item.selected);
    checkoutDialogVisible.value = true;
  }
};

// 批量结算多个餐厅的商品
const batchCheckout = () => {
  selectedItemsForCheckout.value = [];
  cartList.value.forEach(cart => {
    const selectedItems = cart.items.filter(item => item.selected);
    if (selectedItems.length > 0) {
      selectedItemsForCheckout.value.push(...selectedItems);
    }
  });
  checkoutDialogVisible.value = true;
};

// 提交订单
const submitOrder = async (orderData) => {
  try {
    submitting.value = true;
    
    console.log('提交订单数据:', orderData);
    
    // 构建订单请求数据，符合后端OrderSubmitRequest结构
    const orderRequest = {
      windowId: orderData.windowId,
      restaurantId: orderData.restaurantId,
      type: orderData.type, // 1-堂食 2-外带 3-预约
      pickupDate: orderData.pickupDate,
      pickupTimeSlot: orderData.pickupTimeSlot,
      paymentMethod: orderData.paymentMethod || 'alipay',
      diningType: orderData.diningType, // 添加diningType字段传递
      items: orderData.items.map(item => ({
        dishId: item.dishId,
        dishName: item.name,
        dishImage: item.image,
        windowId: item.windowId,
        windowName: item.windowName,
        quantity: item.quantity,
        price: item.price,
        specifications: item.specifications || {},
        totalAmount: item.totalPrice || (item.price * item.quantity)
      })),
      remark: orderData.remark || '',
      totalAmount: orderData.items.reduce((sum, item) => 
        sum + (item.totalPrice || item.price * item.quantity), 0),
      dishAmount: orderData.items.reduce((sum, item) => 
        sum + (item.totalPrice || item.price * item.quantity), 0),
      discountAmount: 0,
      actualAmount: orderData.items.reduce((sum, item) => 
        sum + (item.totalPrice || item.price * item.quantity), 0)
    };
    
    // 调用提交订单API
    const { submitOrder: submitOrderAPI } = await import('@/api/order');
    const response = await submitOrderAPI(orderRequest);
    
    if (response.code === 200) {
      const orderId = response.data.id;
      console.log('订单创建成功，订单ID:', orderId);
      
      // 根据支付方式处理支付
      try {
        const paymentSuccess = await handleOrderPayment(orderId, orderData.paymentMethod, orderRequest.actualAmount);
        
        if (paymentSuccess) {
          ElMessage.success('下单并支付成功！请到窗口取餐');
          checkoutDialogVisible.value = false;
          
          // 清空已下单的购物车商品
          const orderItemIds = orderData.items.map(item => item.id);
          for (const itemId of orderItemIds) {
            try {
              await removeCartItem(itemId);
            } catch (error) {
              console.warn('清理购物车商品失败:', error);
            }
          }
          
          // 重新加载购物车数据
          await loadCartData();
          
          // 触发全局购物车更新事件
          window.dispatchEvent(new CustomEvent('cartUpdated'));
          
          // 跳转到订单页面
          router.push('/student/orders');
        } else {
          ElMessage.error('支付失败，订单已创建但未支付，请到订单页面继续支付');
          // 跳转到订单页面让用户重新支付
          router.push('/student/orders');
        }
      } catch (paymentError) {
        console.error('支付处理失败:', paymentError);
        ElMessage.error('支付失败：' + (paymentError.message || '未知错误') + '，请到订单页面继续支付');
        // 跳转到订单页面让用户重新支付
        router.push('/student/orders');
      }
    } else {
      ElMessage.error(response.message || '下单失败，请稍后再试');
    }
  } catch (error) {
    console.error('下单失败:', error);
    ElMessage.error('下单失败，请稍后再试');
  } finally {
    submitting.value = false;
  }
};

// 处理订单支付
const handleOrderPayment = async (orderId, paymentMethod, amount) => {
  console.log('开始处理支付，订单ID:', orderId, '支付方式:', paymentMethod, '金额:', amount);
  
  try {
    switch (paymentMethod) {
      case 'balance':
        return await handleBalancePayment(orderId, amount);
      case 'alipay':
        return await handleAlipayPayment(orderId, amount);
      case 'wechat':
        return await handleWechatPayment(orderId, amount);
      default:
        throw new Error('不支持的支付方式: ' + paymentMethod);
    }
  } catch (error) {
    console.error('支付处理异常:', error);
    throw error;
  }
};

// 余额支付处理
const handleBalancePayment = async (orderId, amount) => {
  try {
    // 弹出密码输入框
    const password = await showPasswordInput();
    if (!password) {
      throw new Error('支付密码不能为空');
    }
    
    // 导入支付API
    const { balancePay } = await import('@/api/payment');
    
    // 构建支付请求数据
    const paymentData = {
      orderId: orderId,
      amount: amount,
      password: password,
      paymentMethod: 'balance'
    };
    
    console.log('发起余额支付请求:', { ...paymentData, password: '***' }); // 隐藏密码日志
    const response = await balancePay(paymentData);
    
    if (response.code === 200) {
      console.log('余额支付成功');
      ElMessage.success('支付成功！');
      return true;
    } else {
      throw new Error(response.message || '余额支付失败');
    }
  } catch (error) {
    console.error('余额支付失败:', error);
    throw new Error('余额支付失败：' + (error.message || '未知错误'));
  }
};

// 显示支付密码输入框
const showPasswordInput = async () => {
  return new Promise((resolve, reject) => {
    ElMessageBox.prompt('请输入支付密码', '余额支付', {
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      inputType: 'password',
      inputPlaceholder: '请输入6位支付密码',
      inputValidator: (value) => {
        if (!value) {
          return '支付密码不能为空';
        }
        if (!/^\d{6}$/.test(value)) {
          return '支付密码必须是6位数字';
        }
        return true;
      },
      inputErrorMessage: '请输入正确的6位数字支付密码'
    }).then(({ value }) => {
      resolve(value);
    }).catch(() => {
      reject(new Error('用户取消支付'));
    });
  });
};

// 支付宝支付处理
const handleAlipayPayment = async (orderId, amount) => {
  try {
    // 导入支付API
    const { alipayPay } = await import('@/api/payment');
    
    const paymentData = {
      orderId: orderId,
      amount: amount,
      subject: `餐厅订单支付`,
      returnUrl: window.location.origin + '/student/order/success'
    };
    
    console.log('发起支付宝支付请求:', paymentData);
    const response = await alipayPay(paymentData);
    
    if (response.code === 200) {
      // 支付宝支付需要跳转到支付页面
      if (response.data.paymentUrl) {
        window.open(response.data.paymentUrl, '_blank');
        // 模拟支付成功（实际应该由回调确认）
        ElMessage.info('请在新窗口中完成支付宝支付');
        return true;
      }
      return true;
    } else {
      throw new Error(response.message || '支付宝支付失败');
    }
  } catch (error) {
    console.error('支付宝支付失败:', error);
    throw new Error('支付宝支付失败：' + (error.message || '未知错误'));
  }
};

// 微信支付处理
const handleWechatPayment = async (orderId, amount) => {
  try {
    // 导入支付API
    const { wechatPay } = await import('@/api/payment');
    
    const paymentData = {
      orderId: orderId,
      amount: amount,
      subject: `餐厅订单支付`
    };
    
    console.log('发起微信支付请求:', paymentData);
    const response = await wechatPay(paymentData);
    
    if (response.code === 200) {
      // 微信支付需要显示二维码
      if (response.data.qr_code) {
        await showWechatQRCode(response.data.qr_code);
        return true;
      }
      return true;
    } else {
      throw new Error(response.message || '微信支付失败');
    }
  } catch (error) {
    console.error('微信支付失败:', error);
    throw new Error('微信支付失败：' + (error.message || '未知错误'));
  }
};

// 显示微信二维码支付
const showWechatQRCode = async (qrCode) => {
  return new Promise((resolve) => {
    ElMessageBox.alert(
      `<div style="text-align: center;">
        <p>请使用微信扫码支付</p>
        <img src="${qrCode}" style="width: 200px; height: 200px; margin: 10px auto;" />
        <p style="color: #909399; font-size: 12px;">扫码后请在微信中完成支付</p>
      </div>`,
      '微信支付',
      {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '已完成支付',
        callback: () => {
          resolve();
        }
      }
    );
  });
};

// 获取配送时间
const getDeliveryTime = (restaurantId) => {
  // 这里模拟不同餐厅的配送时间
  const timeMap = {
    '1': '35分钟达',
    '2': '29分钟达',
    '3': '40分钟达',
    '4': '25分钟达'
  };
  
  return timeMap[restaurantId] || '30分钟达';
};

// 导航方法
const goBack = () => {
  router.back();
};

const goShopping = () => {
  router.push('/student/home');
};

// 在组件挂载时加载数据
onMounted(() => {
  loadCartData();
});
</script>

<style scoped>
.cart-page {
  padding: 0;
  max-width: 100%;
  margin: 0 auto;
  background-color: #f5f5f5;
  min-height: 100vh;
  position: relative;
  display: flex;
  flex-direction: column;
}

.cart-content {
  flex: 1;
  padding: 10px 10px 90px;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
}

.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .cart-page {
    padding: 0;
  }
  
  .cart-content {
    padding: 8px 8px 80px;
  }
}

/* 深色模式优化 */
@media (prefers-color-scheme: dark) {
  .cart-page {
    background-color: #1a1a1a;
  }
}
</style> 