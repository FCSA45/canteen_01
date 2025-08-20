import { createI18n } from 'vue-i18n'
import zhCn from './zh-cn.js'
import en from './en.js'

// Element Plus 语言包
import enLocale from 'element-plus/es/locale/lang/en'
import zhCnLocale from 'element-plus/es/locale/lang/zh-cn'

// 合并应用语言包和Element Plus语言包
const messages = {
  'zh-cn': {
    ...zhCn,
    el: zhCnLocale.el
  },
  'en': {
    ...en,
    el: enLocale.el
  }
}

// 获取浏览器默认语言
const getDefaultLang = () => {
  const saved = localStorage.getItem('language')
  if (saved && messages[saved]) {
    return saved
  }
  
  const browserLang = navigator.language || navigator.userLanguage
  if (browserLang.startsWith('zh')) {
    return 'zh-cn'
  }
  return 'en'
}

// 创建i18n实例
const i18n = createI18n({
  legacy: false, // 使用Composition API模式
  locale: getDefaultLang(),
  fallbackLocale: 'zh-cn',
  messages
})

// 语言切换函数
export const setLanguage = (lang) => {
  if (messages[lang]) {
    i18n.global.locale.value = lang
    localStorage.setItem('language', lang)
    document.documentElement.lang = lang
    
    // 触发语言变更事件
    window.dispatchEvent(new CustomEvent('language-changed', {
      detail: { lang, elementPlusLocale: getElementPlusLocale(lang) }
    }))
    
    return true
  }
  return false
}

// 获取Element Plus语言包
export const getElementPlusLocale = (lang) => {
  switch (lang) {
    case 'en':
      return enLocale
    case 'zh-cn':
    default:
      return zhCnLocale
  }
}

// 获取当前语言
export const getCurrentLanguage = () => {
  return i18n.global.locale.value
}

// 获取可用语言列表
export const getAvailableLanguages = () => {
  return [
    { code: 'zh-cn', name: '简体中文', flag: '🇨🇳' },
    { code: 'en', name: 'English', flag: '🇺🇸' }
  ]
}

export default i18n 