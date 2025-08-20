<template>
  <div class="dish-detail">
    <el-skeleton :loading="loading" animated>
      <template #template>
        <div class="skeleton-content">
          <el-skeleton-item variant="image" style="width: 100%; height: 400px"/>
          <div style="padding: 20px">
            <el-skeleton-item variant="h1" style="width: 50%"/>
            <el-skeleton-item variant="text" style="margin-top: 16px"/>
            <el-skeleton-item variant="text" style="width: 80%"/>
          </div>
        </div>
      </template>
      
      <template #default>
        <div class="back-button">
          <el-button 
            @click="goBack" 
            class="custom-back-btn"
            link>
            <div class="back-content">
              <el-icon class="back-icon"><ArrowLeft /></el-icon>
              <span class="back-text">返回上一页</span>
            </div>
          </el-button>
        </div>

        <el-card class="main-card" :body-style="{ padding: '0px' }">
          <div class="dish-banner">
            <el-image 
              :src="dish.image_url" 
              :alt="dish.name"
              fit="cover"
              :preview-src-list="[dish.image_url]"
              :initial-index="0"
              class="banner-image"
              loading="lazy">
              <template #placeholder>
                <div class="image-placeholder">
                  <el-icon class="is-loading"><Loading /></el-icon>
                </div>
              </template>
              <template #error>
                <div class="image-placeholder">
                  <el-icon><Picture /></el-icon>
                  <span>暂无图片</span>
                </div>
              </template>
            </el-image>
            <div class="banner-overlay">
              <h1 class="dish-title">{{ dish.name }}</h1>
              <div class="tags">
                <el-tag effect="dark" class="tag-item">{{ dish.category }}</el-tag>
                <el-tag type="success" effect="dark" class="tag-item" v-if="dish.taste">
                  {{ getTasteLabel(dish.taste) }}
                </el-tag>
              </div>
            </div>
          </div>

          <div class="info-section">
            <div class="price-section">
              <span class="price-symbol">¥</span>
              <span class="price-amount">{{ dish.price }}</span>
              <span class="stock-tag" :class="{ 'out-of-stock': dish.stock === 0 }">
                {{ dish.stock > 0 ? `库存: ${dish.stock}` : '已售罄' }}
              </span>
            </div>

            <div class="sales-grid">
              <div class="sales-item">
                <div class="sales-number">{{ dish.monthSales || 0 }}</div>
                <div class="sales-label">月销量</div>
              </div>
              <div class="sales-divider"></div>
              <div class="sales-item">
                <div class="sales-number">{{ dish.weekSales || 0 }}</div>
                <div class="sales-label">周销量</div>
              </div>
              <div class="sales-divider"></div>
              <div class="sales-item">
                <div class="sales-number">{{ dish.daySales || 0 }}</div>
                <div class="sales-label">日销量</div>
              </div>
            </div>

            <div class="description-box">
              <p class="description-text">{{ dish.description }}</p>
            </div>

            <!-- 添加食材区域 -->
            <div v-if="dish.ingredients" class="ingredients-section">
              <h3 class="sub-section-title" style="text-align: center;">
                <el-icon><Bowl /></el-icon> 主要食材
              </h3>
              <div class="ingredients-list">
                <el-tag
                  v-for="(ingredient, index) in dish.ingredients"
                  :key="index"
                  class="ingredient-tag"
                  effect="plain"
                  round>
                  {{ ingredient }}
                </el-tag>
              </div>
            </div>

            <!-- 添加菜品特性展示区域 -->
            <div class="dish-features">
              <div v-if="dish.spicyLevel" class="feature-item spicy-indicator">
                <h3 class="feature-title">
                  <el-icon><Chicken /></el-icon> 辣度指示
                </h3>
                <div class="spicy-level">
                  <div class="spicy-icons">
                    <el-icon 
                      v-for="n in 5" 
                      :key="n" 
                      :class="['spicy-icon', { active: n <= dish.spicyLevel }]">
                      <Food />
                    </el-icon>
                  </div>
                  <div class="spicy-text">{{ getSpicyLevelText(dish.spicyLevel) }}</div>
                </div>
              </div>

              <div v-if="dish.isSignatureDish || (dish.tags && dish.tags.length > 0)" class="feature-item dish-tags">
                <h3 class="feature-title">
                  <el-icon><Collection /></el-icon> 菜品特点
                </h3>
                <div class="dish-tags-list">
                  <el-tag 
                    v-if="dish.isSignatureDish" 
                    type="danger" 
                    effect="dark" 
                    class="signature-tag">
                    招牌菜
                  </el-tag>
                  <el-tag
                    v-for="(tag, index) in dish.tags"
                    :key="index"
                    :type="getTagType(index)"
                    effect="light"
                    class="feature-tag">
                    {{ tag }}
                  </el-tag>
                </div>
              </div>
            </div>

            <!-- 优化操作按钮 -->
            <div class="action-buttons">
              <div class="primary-actions" style="max-width: 50%;">
                <el-button 
                  type="primary" 
                  class="order-btn"
                  @click="showOrderDialog"
                  :disabled="dish.stock === 0"
                  size="mini">
                  <el-icon><ShoppingCart /></el-icon>
                  立即预订
                </el-button>
                <el-button 
                  type="success" 
                  class="cart-btn"
                  @click="addToCart"
                  :disabled="dish.stock === 0"
                  size="mini">
                  <el-icon><Plus /></el-icon>
                  加入购物车
                </el-button>
              </div>
              <div class="secondary-actions">
                <el-button 
                  :type="isFavorite ? 'danger' : 'default'"
                  circle
                  @click="toggleFavorite">
                  <el-icon><Star /></el-icon>
                </el-button>
                <el-button 
                  type="primary" 
                  circle
                  @click="showShareMenu">
                  <el-icon><Share /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </el-card>

        <el-card class="reviews-card">
          <template #header>
            <div class="reviews-header">
              <h3 class="section-title">用户评价</h3>
              <div class="review-stats">
                <span class="rating">{{ averageRating }}</span>
                <el-rate
                  v-model="ratingValue"
                  disabled
                  show-score
                  text-color="#ff9900"
                  score-template="">
                </el-rate>
                <span class="review-count">({{ reviews.length }}条评价)</span>
              </div>
            </div>
          </template>

          <div class="reviews-list">
            <!-- 添加评分分布 -->
            <div class="rating-distribution">
              <div class="rating-bar" v-for="n in 5" :key="n">
                <div class="star-label">{{ 6 - n }}星</div>
                <el-progress 
                  :percentage="getRatingPercentage(6 - n)" 
                  :stroke-width="12" 
                  :color="n === 1 ? '#ff9900' : '#909399'" 
                  :show-text="false" />
                <span class="percentage">{{ getRatingPercentage(6 - n) }}%</span>
              </div>
            </div>

            <!-- 添加评价筛选 -->
            <div class="review-filters">
              <el-radio-group v-model="reviewFilter" size="small">
                <el-radio-button value="all">全部评价</el-radio-button>
                <el-radio-button value="positive">好评 (4-5星)</el-radio-button>
                <el-radio-button value="neutral">中评 (3星)</el-radio-button>
                <el-radio-button value="negative">差评 (1-2星)</el-radio-button>
                <el-radio-button value="withImages">带图评价</el-radio-button>
              </el-radio-group>
            </div>

            <el-empty 
              v-if="!filteredReviews.length" 
              description="暂无符合条件的评价"
              :image-size="200">
            </el-empty>
            <div v-else v-for="review in filteredReviews" :key="review.id" class="review-item">
              <div class="review-header">
                <el-avatar 
                  :size="50" 
                  :src="review.userAvatar"
                  class="user-avatar">
                  {{ review.userName && review.userName.length > 0 ? review.userName.charAt(0) : '匿' }}
                </el-avatar>
                <div class="review-user-info">
                  <span class="user-name">{{ review.userName }}</span>
                  <el-rate
                    v-model="review.rating"
                    disabled
                    show-score
                    text-color="#ff9900">
                  </el-rate>
                  <span class="review-time">{{ review.createTime }}</span>
                </div>
              </div>
              <div class="review-content">{{ review.content }}</div>
              <div v-if="review.images?.length" class="review-images">
                <el-image
                  v-for="(image, index) in review.images"
                  :key="index"
                  :src="image"
                  :preview-src-list="review.images"
                  fit="cover"
                  class="review-image">
                </el-image>
              </div>
            </div>
          </div>
        </el-card>

        <el-dialog 
          title="预订菜品" 
          v-model="orderDialogVisible"
          width="30%">
          <el-form :model="orderForm" :rules="orderRules" ref="orderFormRef">
            <el-form-item label="就餐时间" prop="reservedTime">
              <el-time-select
                v-model="orderForm.reservedTime"
                :picker-options="{
                  start: '10:30',
                  step: '00:15',
                  end: '20:00'
                }"
                placeholder="选择就餐时间">
              </el-time-select>
            </el-form-item>
            
            <el-form-item label="就餐方式" prop="mealType">
              <el-radio-group v-model="orderForm.mealType">
                <el-radio value="dine_in">堂食</el-radio>
                <el-radio value="take_out">打包</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="数量" prop="quantity">
              <el-input-number 
                v-model="orderForm.quantity" 
                :min="1" 
                :max="dish.stock"
                :step="1">
              </el-input-number>
            </el-form-item>
          </el-form>
          
          <template #footer>
            <el-button @click="orderDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="submitOrder">确认预订</el-button>
          </template>
        </el-dialog>

        <el-dialog
          title="分享菜品"
          v-model="shareDialogVisible"
          width="300px">
          <div class="share-options">
            <div class="share-item" @click="shareToWeChat">
              <el-icon><ChatDotRound /></el-icon>
              <span>微信</span>
            </div>
            <div class="share-item" @click="shareToWeibo">
              <el-icon><Promotion /></el-icon>
              <span>微博</span>
            </div>
            <div class="share-item" @click="copyLink">
              <el-icon><Link /></el-icon>
              <span>复制链接</span>
            </div>
          </div>
        </el-dialog>

        <!-- 添加相关推荐区域 -->
        <el-card class="recommendations-card">
          <template #header>
            <div class="section-header">
              <h3 class="section-title">相关推荐</h3>
              <el-button text @click="loadMoreRecommendations">
                查看更多 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          
          <div class="recommendations-list">
            <el-skeleton :loading="loadingRecommendations" animated :count="4">
              <template #template>
                <div class="recommendation-skeleton">
                  <el-skeleton-item variant="image" style="width: 100%; height: 150px" />
                  <div style="padding: 14px">
                    <el-skeleton-item variant="p" style="width: 50%" />
                    <div style="display: flex; align-items: center; justify-content: space-between; margin-top: 8px">
                      <el-skeleton-item variant="text" style="width: 30%" />
                      <el-skeleton-item variant="text" style="width: 20%" />
                    </div>
                  </div>
                </div>
              </template>

              <template #default>
                <div class="recommendation-grid">
                  <el-card 
                    v-for="dish in recommendedDishes" 
                    :key="dish.id" 
                    class="recommendation-item" 
                    shadow="hover"
                    :body-style="{ padding: '0px' }"
                    @click="goToDishDetail(dish.id)">
                    <el-image 
                      :src="dish.image_url" 
                      class="recommendation-image" 
                      fit="cover">
                      <template #placeholder>
                        <div class="image-placeholder">
                          <el-icon><Loading /></el-icon>
                        </div>
                      </template>
                    </el-image>
                    <div class="recommendation-info">
                      <div class="recommendation-name">{{ dish.name }}</div>
                      <div class="recommendation-footer">
                        <div class="recommendation-price">¥{{ dish.price }}</div>
                        <el-tag size="small" :type="dish.stock > 0 ? 'success' : 'danger'">
                          {{ dish.stock > 0 ? '有货' : '售罄' }}
                        </el-tag>
                      </div>
                    </div>
                  </el-card>
                </div>
              </template>
            </el-skeleton>
          </div>
        </el-card>
      </template>
    </el-skeleton>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter, onBeforeRouteLeave } from 'vue-router'
import { ElMessage, ElForm } from 'element-plus'
import { 
  ArrowLeft, ShoppingCart, Plus, Loading, Picture, Star, Share, ChatDotRound, Promotion, Link, Bowl, Chicken, Collection, Food, ArrowRight
} from '@element-plus/icons-vue'
import { getDishDetail, getDishReviews, addBrowseHistory } from '@/api/dish'
import { addToCart } from '@/api/cart'

export default {
  name: 'DishDetail',
  components: {
    ArrowLeft,
    ShoppingCart,
    Plus,
    Loading,
    Picture,
    Star,
    Share,
    ChatDotRound,
    Promotion,
    Link,
    Bowl,
    Chicken,
    Collection,
    Food,
    ArrowRight
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
    const dish = ref({})
    const orderDialogVisible = ref(false)
    const orderFormRef = ref(null)
    const reviews = ref([])
    const averageRating = ref(0)
    const loading = ref(true)
    const isFavorite = ref(false)
    const shareDialogVisible = ref(false)
    const reviewFilter = ref('all')  // 默认筛选为"全部"
    const loadingRecommendations = ref(false)
    const recommendedDishes = ref([])

    const orderForm = reactive({
      reservedTime: '',
      mealType: 'dine_in',
      quantity: 1
    })

    const orderRules = {
      reservedTime: [
        { required: true, message: '请选择就餐时间', trigger: 'change' }
      ],
      mealType: [
        { required: true, message: '请选择就餐方式', trigger: 'change' }
      ],
      quantity: [
        { required: true, message: '请选择数量', trigger: 'change' }
      ]
    }

    const ratingValue = ref(0)

    // 监听 averageRating 的变化
    watch(averageRating, (newValue) => {
      ratingValue.value = Number(newValue)
    })

    // 根据筛选条件获取评价
    const filteredReviews = computed(() => {
      if (reviewFilter.value === 'all') {
        return reviews.value
      } else if (reviewFilter.value === 'positive') {
        return reviews.value.filter(review => review.rating >= 4)
      } else if (reviewFilter.value === 'neutral') {
        return reviews.value.filter(review => review.rating === 3)
      } else if (reviewFilter.value === 'negative') {
        return reviews.value.filter(review => review.rating <= 2)
      } else if (reviewFilter.value === 'withImages') {
        return reviews.value.filter(review => review.images && review.images.length > 0)
      }
      return reviews.value
    })

    // 获取各星级评价的百分比
    const getRatingPercentage = (rating) => {
      if (!reviews.value.length) return 0
      
      const count = reviews.value.filter(review => review.rating === rating).length
      return Math.round((count / reviews.value.length) * 100)
    }

    // 获取菜品详情
    const fetchDishDetail = async () => {
      try {
        await Promise.all([
          fetchDishData(),
          fetchReviews()
        ])
      } catch (error) {
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }

    // 获取菜品数据
    const fetchDishData = async () => {
      try {
        const response = await getDishDetail(route.params.id);
        if (response.code === 200) {
          dish.value = response.data;
          
          // 添加浏览记录
          await addBrowseHistory(dish.value.id);
        } else {
          throw new Error(response.message || '获取菜品详情失败');
        }
      } catch (error) {
        console.error('获取菜品数据失败:', error);
        ElMessage.error('获取菜品数据失败');
        // 如果获取失败，返回上一页
        router.back();
      }
    };

    // 获取菜品评价
    const fetchReviews = async () => {
      try {
        const response = await getDishReviews(route.params.id, {
          page: 1,
          size: 20
        });
        
        if (response.code === 200) {
          const reviewData = response.data;
          reviews.value = reviewData.list || reviewData.records || reviewData || [];
          
          // 计算平均评分
          if (reviews.value.length > 0) {
            const totalRating = reviews.value.reduce((sum, review) => sum + review.rating, 0);
            averageRating.value = (totalRating / reviews.value.length).toFixed(1);
          } else {
            averageRating.value = dish.value.rating || 0;
          }
        } else {
          // 如果获取评价失败，使用菜品本身的评分
          averageRating.value = dish.value.rating || 0;
          reviews.value = [];
        }
      } catch (error) {
        console.error('获取评价失败:', error);
        // 获取评价失败不影响主要功能，只记录错误
        averageRating.value = dish.value.rating || 0;
        reviews.value = [];
      }
    };

    // 提交预订
    const submitOrder = async () => {
      if (!orderFormRef.value) return
      
      try {
        await orderFormRef.value.validate()
        
        // 在实际开发中替换为真实的API调用
        // await request.post('/student/orders', {
        //   dishId: dish.value.id,
        //   ...orderForm
        // })
        
        ElMessage.success('预订成功')
        orderDialogVisible.value = false
        router.push('/student/orders')
      } catch (error) {
        console.error('预订失败:', error)
        ElMessage.error('预订失败')
      }
    }

    // 添加到购物车
    const addToCartAction = async () => {
      try {
        if (!dish.value) {
          ElMessage.warning('菜品信息加载中，请稍后重试');
          return;
        }

        if (dish.value.stock <= 0) {
          ElMessage.warning('该菜品已售罄');
          return;
        }

        const response = await addToCart({
          dishId: dish.value.id,
          quantity: 1,
          windowId: dish.value.windowId,
          price: dish.value.price
        });

        if (response.code === 200) {
          ElMessage.success('已添加到购物车');
        } else {
          throw new Error(response.message || '添加购物车失败');
        }
      } catch (error) {
        console.error('添加购物车失败:', error);
        ElMessage.error(error.message || '添加购物车失败');
      }
    };

    // 获取口味标签
    const getTasteLabel = (taste) => {
      const tasteMap = {
        'spicy': '麻辣',
        'light': '清淡',
        'sweet': '甜味',
        'savory': '咸鲜'
      }
      return tasteMap[taste] || taste
    }

    // 获取辣度级别文本
    const getSpicyLevelText = (level) => {
      const spicyLevels = {
        1: '微辣',
        2: '小辣',
        3: '中辣',
        4: '特辣',
        5: '麻辣火爆'
      }
      return spicyLevels[level] || '未知'
    }
    
    // 获取标签类型
    const getTagType = (index) => {
      const types = ['success', 'info', 'warning', 'danger', 'primary']
      return types[index % types.length]
    }

    // 添加路由离开钩子
    onBeforeRouteLeave((to, from, next) => {
      // 如果是返回到菜品列表页面
      if (to.name === 'DishList') {
        // 标记这是一个返回操作
        localStorage.setItem('isReturningFromDetail', 'true')
      }
      next()
    })

    // 修改返回函数
    const goBack = () => {
      localStorage.setItem('isReturningFromDetail', 'true')
      router.back()
    }

    const toggleFavorite = async () => {
      try {
        // 调用收藏API
        isFavorite.value = !isFavorite.value
        ElMessage.success(isFavorite.value ? '收藏成功' : '已取消收藏')
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
    
    const copyLink = () => {
      // 实现复制链接功能
      const url = window.location.href
      navigator.clipboard.writeText(url)
      ElMessage.success('链接已复制')
      shareDialogVisible.value = false
    }

    const showShareMenu = () => {
      shareDialogVisible.value = true
    }

    const shareToWeChat = () => {
      ElMessage.success('已打开微信分享')
      shareDialogVisible.value = false
    }
    
    const shareToWeibo = () => {
      ElMessage.success('已打开微博分享')
      shareDialogVisible.value = false
    }

    const loadMoreRecommendations = async () => {
      try {
        loadingRecommendations.value = true
        // 在实际开发中替换为真实的API调用
        // const response = await request.get('/student/dishes/recommendations')
        // recommendedDishes.value = response.data.dishes
        
        // 测试数据
        recommendedDishes.value = [
          {
            id: 6,
            name: '鱼香肉丝',
            price: 18.8,
            image_url: 'https://images.unsplash.com/photo-1582476693547-81b4bd1af22e?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
            stock: 20
          },
          {
            id: 7,
            name: '宫保鸡丁',
            price: 19.8,
            image_url: 'https://images.unsplash.com/photo-1582476693547-81b4bd1af22e?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
            stock: 15
          },
          {
            id: 8,
            name: '红烧肉',
            price: 22.8,
            image_url: 'https://images.unsplash.com/photo-1582476693547-81b4bd1af22e?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
            stock: 10
          },
          {
            id: 9,
            name: '麻婆豆腐',
            price: 15.8,
            image_url: 'https://images.unsplash.com/photo-1582476693547-81b4bd1af22e?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80',
            stock: 28
          }
        ]
      } catch (error) {
        console.error('获取推荐菜品失败:', error)
        ElMessage.error('获取推荐菜品失败')
      } finally {
        loadingRecommendations.value = false
      }
    }

    const goToDishDetail = (id) => {
      router.push({ name: 'DishDetail', params: { id } })
    }

    onMounted(() => {
      fetchDishDetail()
      loadMoreRecommendations()
    })

    return {
      dish,
      orderDialogVisible,
      orderForm,
      orderFormRef,
      orderRules,
      showOrderDialog: () => {
        orderDialogVisible.value = true
      },
      submitOrder,
      addToCart: addToCartAction,
      getTasteLabel,
      goBack,
      reviews,
      averageRating,
      ratingValue,
      loading,
      isFavorite,
      shareDialogVisible,
      toggleFavorite,
      copyLink,
      showShareMenu,
      shareToWeChat,
      shareToWeibo,
      getSpicyLevelText,
      getTagType,
      reviewFilter,
      filteredReviews,
      getRatingPercentage,
      loadingRecommendations,
      recommendedDishes,
      loadMoreRecommendations,
      goToDishDetail
    }
  }
}
</script>

<style scoped>
.dish-detail {
  padding: 8px;
  max-width: 1200px;
  margin: 0 auto;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.main-card {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 12px;
  transition: all 0.3s ease;
}

.main-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.dish-banner {
  position: relative;
  height: 400px;
}

.banner-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.banner-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 30px;
  background: linear-gradient(to top, rgba(0,0,0,0.8), transparent);
  color: white;
}

.dish-title {
  font-size: 32px;
  margin: 0;
  margin-bottom: 16px;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
}

.tag-item {
  margin-right: 10px;
  border: none;
}

.info-section {
  padding: 24px;
}

.price-section {
  display: flex;
  align-items: baseline;
  margin-bottom: 24px;
}

.price-symbol {
  font-size: 20px;
  color: #f56c6c;
  margin-right: 4px;
}

.price-amount {
  font-size: 36px;
  font-weight: bold;
  color: #f56c6c;
}

.stock-tag {
  margin-left: 16px;
  padding: 4px 12px;
  border-radius: 16px;
  background-color: #e1f3d8;
  color: #67c23a;
  font-size: 14px;
}

.out-of-stock {
  background-color: #fef0f0;
  color: #f56c6c;
}

.sales-grid {
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 24px;
  background: #fafafa;
  border-radius: 12px;
  margin-bottom: 24px;
}

.sales-divider {
  width: 1px;
  height: 40px;
  background-color: #dcdfe6;
}

.sales-item {
  text-align: center;
}

.sales-number {
  font-size: 28px;
  color: #409EFF;
  font-weight: bold;
  margin-bottom: 8px;
}

.sales-label {
  font-size: 14px;
  color: #909399;
}

.description-box {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 24px;
  border: 1px solid #ebeef5;
}

.description-text {
  font-size: 16px;
  line-height: 1.8;
  color: #606266;
  margin: 0;
}

.ingredients-section {
  margin-bottom: 20px;
}

.sub-section-title {
  font-size: 24px;
  margin: 0;
  color: #303133;
}

.ingredients-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.ingredient-tag {
  padding: 4px 12px;
  border-radius: 16px;
  background-color: #f0f0f0;
  color: #606266;
}

.dish-features {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: flex-start;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 24px;
  gap: 20px;
}

.feature-item {
  flex: 1;
  text-align: center;
}

.feature-title {
  font-size: 24px;
  margin: 0;
  color: #303133;
}

.spicy-indicator {
  flex: 1;
}

.spicy-level {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 8px;
}

.spicy-icons {
  display: flex;
  align-items: center;
  margin-right: 8px;
}

.spicy-icon {
  width: 20px;
  height: 20px;
  margin-right: 4px;
}

.spicy-icon.active {
  fill: #ff9900;
}

.spicy-text {
  font-size: 16px;
  color: #303133;
}

.dish-tags {
  flex: 1;
}

.dish-tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.signature-tag {
  background-color: #ff9900;
  color: #fff;
  border: none;
}

.feature-tag {
  padding: 4px 12px;
  border-radius: 16px;
  background-color: #f0f0f0;
  color: #606266;
}

.action-buttons {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-top: 24px;
}

.primary-actions {
  display: flex;
  gap: 8px;
  flex: 1;
  align-items: center;
}

.order-btn,
.cart-btn {
  min-width: 80px;
  height: 30px;
  font-size: 10px;
  border-radius: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 2px;
  transition: all 0.3s ease;
  border: none;
  padding: 0 8px;
}

.order-btn {
  background: linear-gradient(135deg, #409EFF, #007aff);
  box-shadow: 0 5px 15px rgba(0, 122, 255, 0.2);
}

.cart-btn {
  background: linear-gradient(135deg, #67c23a, #4caf50);
  box-shadow: 0 5px 15px rgba(103, 194, 58, 0.2);
}

.order-btn:hover,
.cart-btn:hover {
  transform: translateY(-3px);
  filter: brightness(1.1);
}

.order-btn:active,
.cart-btn:active {
  transform: translateY(0);
}

.secondary-actions {
  display: flex;
  gap: 8px;
}

.secondary-actions .el-button {
  transition: all 0.3s ease;
}

.secondary-actions .el-button:hover {
  transform: rotate(12deg);
}

.reviews-card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 24px;
  margin: 0;
  color: #303133;
}

.review-stats {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rating {
  font-size: 32px;
  font-weight: bold;
  color: #ff9900;
}

.review-count {
  color: #909399;
  font-size: 14px;
}

.review-item {
  padding: 24px 0;
  border-bottom: 1px solid #ebeef5;
}

.user-avatar {
  border: 2px solid #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.review-user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.review-time {
  font-size: 12px;
  color: #909399;
}

.review-content {
  padding: 16px 0;
  font-size: 15px;
  line-height: 1.8;
  color: #606266;
}

.review-images {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 12px;
  margin-top: 16px;
}

.review-image {
  width: 100%;
  height: 120px;
  border-radius: 8px;
  transition: transform 0.3s ease;
}

.review-image:hover {
  transform: scale(1.05);
}

.back-button {
  margin-bottom: 12px;
  padding: 0 8px;
}

.custom-back-btn {
  height: auto;
  padding: 8px 0;
  transition: all 0.3s ease;
  position: relative;
  overflow: visible;
}

.back-content {
  display: flex;
  align-items: center;
  font-size: 15px;
  color: #606266;
}

.back-icon {
  margin-right: 8px;
  font-size: 16px;
  transition: transform 0.3s ease;
}

.back-text {
  position: relative;
  font-weight: 500;
}

.back-text::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 2px;
  background-color: #409EFF;
  transition: width 0.3s ease;
}

.custom-back-btn:hover .back-content {
  color: #409EFF;
}

.custom-back-btn:hover .back-icon {
  transform: translateX(-4px);
}

.custom-back-btn:hover .back-text::after {
  width: 100%;
}

@media (max-width: 768px) {
  .dish-detail {
    padding: 12px;
  }

  .dish-banner {
    height: 250px;
  }

  .dish-title {
    font-size: 24px;
  }

  .price-amount {
    font-size: 28px;
  }

  .sales-grid {
    padding: 16px;
  }

  .sales-number {
    font-size: 24px;
  }

  .action-buttons {
    flex-direction: row;
    flex-wrap: wrap;
    align-items: stretch;
    gap: 12px;
  }

  .primary-actions {
    flex-direction: row;
    gap: 12px;
    flex: 1;
    min-width: 0;
  }

  .order-btn,
  .cart-btn {
    padding: 0 8px;
    font-size: 10px;
    height: 30px;
    min-width: 70px;
  }

  .secondary-actions {
    margin-top: 0;
    gap: 12px;
  }

  .review-images {
    grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  }

  @media (max-width: 360px) {
    .action-buttons {
      flex-direction: column;
    }
    
    .secondary-actions {
      margin-top: 12px;
    }
  }

  .order-btn .el-icon,
  .cart-btn .el-icon {
    font-size: 12px;
    margin-right: 2px;
  }
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: #f5f7fa;
  color: #909399;
}

.image-placeholder .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.secondary-actions {
  display: flex;
  gap: 8px;
  margin-left: auto;
}

.share-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  padding: 16px;
}

.share-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 12px;
  border-radius: 8px;
  transition: all 0.3s;
}

.share-item:hover {
  background-color: #f5f7fa;
}

.rating-distribution {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.rating-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.star-label {
  width: 40px;
  text-align: right;
}

.percentage {
  width: 40px;
}

.review-filters {
  margin-bottom: 20px;
}

@media (max-width: 768px) {
  .dish-features {
    flex-direction: column;
  }
  
  .feature-item {
    width: 100%;
    margin-bottom: 20px;
  }
  
  .feature-item:last-child {
    margin-bottom: 0;
  }
  
  .review-filters .el-radio-group {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
}

/* 添加页面入场动画 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.main-card, .reviews-card, .recommendations-card {
  animation: fadeIn 0.6s ease-out forwards;
}

.reviews-card {
  animation-delay: 0.2s;
}

.recommendations-card {
  animation-delay: 0.4s;
}

/* 修复移动端菜品特性布局 */
@media (max-width: 768px) {
  .dish-detail {
    padding: 12px;
  }

  .dish-features {
    flex-direction: column;
  }
  
  .feature-item {
    width: 100%;
    margin-bottom: 20px;
  }
  
  .feature-item:last-child {
    margin-bottom: 0;
  }
  
  .review-filters .el-radio-group {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
}

.recommendations-card {
  border-radius: 16px;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  margin-top: 24px;
  overflow: hidden;
  border: none;
  background: linear-gradient(to bottom, #ffffff, #f9f9f9);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  background: #fff;
}

.section-title {
  font-size: 22px;
  margin: 0;
  color: #303133;
  position: relative;
  padding-left: 12px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 20px;
  background: linear-gradient(to bottom, #409EFF, #87CEFA);
  border-radius: 2px;
}

.recommendations-list {
  padding: 20px;
}

.recommendation-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.recommendation-item {
  width: 100%;
  margin-bottom: 0;
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 12px;
  overflow: hidden;
  border: none;
  background: #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.recommendation-item:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.recommendation-image {
  width: 100%;
  height: 160px;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.recommendation-item:hover .recommendation-image {
  transform: scale(1.05);
}

.recommendation-info {
  padding: 16px;
  background-color: #fff;
  border-top: none;
}

.recommendation-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.recommendation-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.recommendation-price {
  font-size: 18px;
  font-weight: bold;
  color: #ff9900;
}

@media (max-width: 1200px) {
  .recommendation-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 992px) {
  .recommendation-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 576px) {
  .recommendation-grid {
    grid-template-columns: 1fr;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}
</style> 