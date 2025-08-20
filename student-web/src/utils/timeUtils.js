/**
 * 时间工具类
 * 处理营业时间相关的逻辑
 */

/**
 * 检查当前是否在营业时间内
 * @param {String} openTime 开始营业时间 (HH:mm:ss格式)
 * @param {String} closeTime 结束营业时间 (HH:mm:ss格式)
 * @returns {Boolean} 是否营业中
 */
export function isOpenNow(openTime, closeTime) {
  if (!openTime || !closeTime) return false;
  
  const now = new Date();
  const currentTime = now.getHours() * 60 + now.getMinutes(); // 转换为分钟
  
  // 解析营业时间
  const parseTime = (timeStr) => {
    const [hours, minutes] = timeStr.split(':').map(Number);
    return hours * 60 + minutes;
  };
  
  const openMinutes = parseTime(openTime);
  const closeMinutes = parseTime(closeTime);
  
  // 处理跨日营业的情况（如18:00-02:00）
  if (openMinutes < closeMinutes) {
    // 正常营业时间（如10:30-19:00）
    return currentTime >= openMinutes && currentTime <= closeMinutes;
  } else {
    // 跨日营业时间（如18:00-02:00）
    return currentTime >= openMinutes || currentTime <= closeMinutes;
  }
}

/**
 * 检查餐厅是否营业中（兼容对象参数）
 * @param {Object} canteen 餐厅对象
 * @returns {Boolean} 是否营业中
 */
export function isCanteenOpen(canteen) {
  if (!canteen) return false;
  
  // 检查餐厅状态
  if (canteen.status !== 'open') return false;
  
  // 检查营业时间
  return isOpenNow(canteen.openTime, canteen.closeTime);
}

/**
 * 获取当前用餐时段
 * @returns {Object} 用餐时段信息
 */
export function getCurrentMealPeriod() {
  const now = new Date();
  const hour = now.getHours();
  
  if (hour >= 7 && hour < 9) {
    return { text: '早餐时段', isActive: true, type: 'warning' };
  } else if (hour >= 11 && hour < 14) {
    return { text: '午餐时段', isActive: true, type: 'danger' };
  } else if (hour >= 17 && hour < 20) {
    return { text: '晚餐时段', isActive: true, type: 'warning' };
  } else {
    return { text: '非用餐时段', isActive: false, type: 'info' };
  }
}

/**
 * 格式化营业时间显示
 * @param {String} openTime 开始营业时间
 * @param {String} closeTime 结束营业时间
 * @returns {String} 格式化后的营业时间字符串
 */
export function formatBusinessHours(openTime, closeTime) {
  if (!openTime || !closeTime) return '暂无营业时间';
  
  // 格式化时间显示（去掉秒）
  const formatTime = (timeStr) => {
    if (!timeStr) return '';
    const parts = timeStr.split(':');
    return `${parts[0]}:${parts[1]}`;
  };
  
  return `营业时间：${formatTime(openTime)} - ${formatTime(closeTime)}`;
}

/**
 * 格式化餐厅营业时间显示（兼容对象参数）
 * @param {Object} canteen 餐厅对象
 * @returns {String} 格式化后的营业时间字符串
 */
export function formatCanteenBusinessHours(canteen) {
  if (!canteen) return '暂无营业时间';
  return formatBusinessHours(canteen.openTime, canteen.closeTime);
}

/**
 * 获取下一个营业时间
 * @param {String} openTime 开始营业时间
 * @param {String} closeTime 结束营业时间
 * @returns {String} 下一个营业时间描述
 */
export function getNextBusinessHours(openTime, closeTime) {
  if (!openTime || !closeTime) return '暂无营业时间';
  
  const now = new Date();
  const currentTime = now.getHours() * 60 + now.getMinutes();
  
  // 解析营业时间
  const parseTime = (timeStr) => {
    const [hours, minutes] = timeStr.split(':').map(Number);
    return hours * 60 + minutes;
  };
  
  const openMinutes = parseTime(openTime);
  const closeMinutes = parseTime(closeTime);
  
  // 格式化时间显示
  const formatTime = (timeStr) => {
    const parts = timeStr.split(':');
    return `${parts[0]}:${parts[1]}`;
  };
  
  // 如果当前在营业时间内
  if (isOpenNow(openTime, closeTime)) {
    if (openMinutes < closeMinutes) {
      // 正常营业时间
      return `营业至 ${formatTime(closeTime)}`;
    } else {
      // 跨日营业时间
      if (currentTime >= openMinutes) {
        return `营业至明日 ${formatTime(closeTime)}`;
      } else {
        return `营业至 ${formatTime(closeTime)}`;
      }
    }
  }
  
  // 如果当前不在营业时间内
  if (openMinutes < closeMinutes) {
    // 正常营业时间
    if (currentTime < openMinutes) {
      return `今日 ${formatTime(openTime)} 开始营业`;
    } else {
      return `明日 ${formatTime(openTime)} 开始营业`;
    }
  } else {
    // 跨日营业时间
    if (currentTime > closeMinutes && currentTime < openMinutes) {
      return `今日 ${formatTime(openTime)} 开始营业`;
    } else {
      return `明日 ${formatTime(openTime)} 开始营业`;
    }
  }
}

/**
 * 获取餐厅下一个营业时间（兼容对象参数）
 * @param {Object} canteen 餐厅对象
 * @returns {String} 下一个营业时间描述
 */
export function getCanteenNextBusinessHours(canteen) {
  if (!canteen) return '暂无营业时间';
  return getNextBusinessHours(canteen.openTime, canteen.closeTime);
}

/**
 * 检查时间是否有效
 * @param {String} timeStr 时间字符串
 * @returns {Boolean} 时间是否有效
 */
export function isValidTime(timeStr) {
  if (!timeStr) return false;
  const timeRegex = /^([01]?[0-9]|2[0-3]):[0-5][0-9](:[0-5][0-9])?$/;
  return timeRegex.test(timeStr);
} 