/**
 * 银行卡和支付方式的工具函数
 */

// 银行代码映射表
export const BANK_MAPPING = {
  ICBC: { name: '工商银行', icon: '/icons/icbc.png' },
  ABC: { name: '农业银行', icon: '/icons/abc.png' },
  BOC: { name: '中国银行', icon: '/icons/boc.png' },
  CCB: { name: '建设银行', icon: '/icons/ccb.png' },
  CMB: { name: '招商银行', icon: '/icons/cmb.png' },
  PSBC: { name: '邮政储蓄银行', icon: '/icons/psbc.png' },
  COMM: { name: '交通银行', icon: '/icons/comm.png' },
  SPDB: { name: '浦发银行', icon: '/icons/spdb.png' },
  CMBC: { name: '民生银行', icon: '/icons/cmbc.png' },
  CIB: { name: '兴业银行', icon: '/icons/cib.png' },
  CNCB: { name: '中信银行', icon: '/icons/cncb.png' },
  CEB: { name: '光大银行', icon: '/icons/ceb.png' },
  alipay: { name: '支付宝', icon: '/icons/alipay.png' },
  wechat: { name: '微信支付', icon: '/icons/wechat.png' }
}

/**
 * 获取银行图标
 * @param {string} bankCode 银行代码或账户类型
 * @returns {string} 图标路径
 */
export function getBankIcon(bankCode) {
  if (!bankCode) return '/icons/default.png'
  
  const bank = BANK_MAPPING[bankCode]
  return bank ? bank.icon : '/icons/default.png'
}

/**
 * 获取银行卡或支付方式名称
 * @param {string} bankCode 银行代码或支付方式
 * @returns {string} 银行名称
 */
export function getBankName(bankCode) {
  if (!bankCode) return '未知银行'
  
  const bank = BANK_MAPPING[bankCode]
  return bank ? bank.name : bankCode
}

/**
 * 格式化卡号显示
 * @param {string} accountNumber 账号
 * @returns {string} 格式化后的账号
 */
export function formatCardNumber(accountNumber) {
  if (!accountNumber) return ''
  
  // 如果已经是掩码格式则直接返回
  if (accountNumber.includes('*')) return accountNumber
  
  // 银行卡号掩码
  if (accountNumber.length >= 16) {
    return `**** **** **** ${accountNumber.slice(-4)}`
  }
  
  // 支付宝账号掩码 (邮箱)
  if (accountNumber.includes('@')) {
    const parts = accountNumber.split('@')
    let username = parts[0]
    
    if (username.length <= 2) {
      return `${username.charAt(0)}***@${parts[1]}`
    } else {
      return `${username.charAt(0)}***${username.charAt(username.length-1)}@${parts[1]}`
    }
  }
  
  // 手机号掩码
  if (accountNumber.length === 11) {
    return accountNumber.replace(/(\d{3})(\d{4})(\d{4})/, '$1****$3')
  }
  
  // 其他情况
  if (accountNumber.length > 4) {
    return `${accountNumber.slice(0, 2)}****${accountNumber.slice(-2)}`
  }
  
  return accountNumber
}

/**
 * 根据银行卡信息获取显示标签
 * @param {Object} bankCard 银行卡信息
 * @returns {string} 显示标签
 */
export function getBankCardLabel(bankCard) {
  if (!bankCard) return ''
  
  if (bankCard.accountType === 'bank') {
    return `${getBankName(bankCard.bankCode)} (${bankCard.accountNumber.slice(-4)})`
  } else if (bankCard.accountType === 'alipay') {
    return `支付宝 (${formatCardNumber(bankCard.accountNumber)})`
  } else if (bankCard.accountType === 'wechat') {
    return `微信支付 (${bankCard.holderName || '微信用户'})`
  }
  
  return bankCard.accountNumber || ''
}

/**
 * 格式化后端返回的银行卡数据，用于前端显示
 * @param {Object} bankCard 后端返回的银行卡数据
 * @returns {Object} 格式化后的银行卡数据
 */
export function formatBankCardData(bankCard) {
  if (!bankCard) return null
  
  return {
    ...bankCard,
    icon: getBankIcon(bankCard.bankCode || bankCard.accountType),
    bankName: bankCard.bankName || getBankName(bankCard.bankCode || bankCard.accountType),
    label: bankCard.label || getBankCardLabel(bankCard),
    accountNumber: formatCardNumber(bankCard.accountNumber)
  }
}

/**
 * 格式化银行卡列表
 * @param {Array} bankCards 银行卡列表
 * @returns {Array} 格式化后的银行卡列表
 */
export function formatBankCardList(bankCards) {
  if (!Array.isArray(bankCards)) return []
  
  return bankCards.map(formatBankCardData).filter(Boolean)
}

export default {
  getBankIcon,
  getBankName,
  formatCardNumber,
  getBankCardLabel,
  formatBankCardData,
  formatBankCardList,
  BANK_MAPPING
} 