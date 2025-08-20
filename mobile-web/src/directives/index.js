import lazyload from './lazyload'

export default {
  install(app) {
    // 注册v-lazy指令
    app.directive('lazy', lazyload)
    
    // 未来可以在这里添加更多指令
    // app.directive('指令名', 指令对象)
  }
} 