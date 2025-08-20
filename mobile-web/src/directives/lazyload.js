/**
 * 图片懒加载指令
 * 使用方法：v-lazy="图片路径"
 */

// 默认加载中的图片
const LOADING_IMG = 'data:image/gif;base64,R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7'

// 创建观察者实例
const createObserver = (el, binding, loadImg) => {
  const observer = new IntersectionObserver(entries => {
    entries.forEach(entry => {
      // 如果元素进入可视区域
      if (entry.isIntersecting) {
        // 加载图片
        loadImg(el, binding.value)
        // 停止观察
        observer.unobserve(el)
      }
    })
  }, {
    // 设置阈值，当元素有10%进入可视区域时触发回调
    threshold: 0.1,
    // 设置根元素的margin，使得元素未完全进入可视区域也能触发
    rootMargin: '0px 0px 50px 0px'
  })
  
  // 开始观察元素
  observer.observe(el)
}

// 加载图片
const loadImg = (el, src) => {
  // 创建一个新的图片实例来预加载
  const img = new Image()
  
  img.onload = () => {
    el.src = src
    el.classList.add('lazy-loaded')
  }
  
  img.onerror = () => {
    console.error('图片加载失败:', src)
    // 可以设置一个默认的错误图片
    // el.src = ERROR_IMG
  }
  
  img.src = src
}

export default {
  // 在绑定元素的父组件
  // 及他自己的所有子节点都挂载完成后调用
  mounted(el, binding) {
    // 初始设置为加载中的图片
    el.src = LOADING_IMG
    
    // 检查浏览器是否支持IntersectionObserver
    if ('IntersectionObserver' in window) {
      createObserver(el, binding, loadImg)
    } else {
      // 降级处理：不支持IntersectionObserver的浏览器直接加载
      loadImg(el, binding.value)
    }
  },
  
  // 当传入的值更新时调用
  updated(el, binding) {
    if (binding.value !== binding.oldValue) {
      el.src = LOADING_IMG
      loadImg(el, binding.value)
    }
  }
} 