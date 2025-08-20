<template>
  <div class="datetime-selector">
    <div class="selector-container">
      <!-- 左侧日期列表 -->
      <div class="date-list">
        <div 
          v-for="(date, index) in dateList" 
          :key="date.value"
          class="date-item"
          :class="{ 'active': selectedDate === date.value }"
          @click="selectDate(date.value)">
          <div class="date-text">{{ date.label }}</div>
        </div>
      </div>
      
      <!-- 右侧时间段列表 -->
      <div class="time-list">
        <div 
          v-for="time in availableTimeSlots" 
          :key="time.value"
          class="time-item"
          :class="{ 'active': selectedTime === time.value, 'disabled': !time.available }"
          @click="selectTime(time)">
          <div class="time-text">{{ time.label }}</div>
        </div>
        
        <!-- 无可选时间提示 -->
        <div v-if="availableTimeSlots.length === 0" class="no-time-tip">
          该日期暂无可选时间段
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue';

const props = defineProps({
  modelValue: {
    type: Object,
    default: () => ({ date: '', time: '' })
  },
  // 窗口ID，用于获取可选时间
  windowId: {
    type: Number,
    default: null
  }
});

const emit = defineEmits(['update:modelValue', 'change']);

// 选中的日期和时间
const selectedDate = ref('');
const selectedTime = ref('');

// 生成未来7天的日期列表
const dateList = computed(() => {
  const dates = [];
  const today = new Date();
  
  for (let i = 0; i < 7; i++) {
    const date = new Date(today);
    date.setDate(today.getDate() + i);
    
    const month = date.getMonth() + 1;
    const day = date.getDate();
    const weekDay = getWeekDay(date.getDay());
    
    dates.push({
      value: formatDate(date), // YYYY-MM-DD格式
      label: `${month}月${day}日(${weekDay})`,
      date: date
    });
  }
  
  return dates;
});

// 可选时间段
const availableTimeSlots = ref([]);

// 获取星期几的中文表示
const getWeekDay = (day) => {
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
  return weekDays[day];
};

// 格式化日期为YYYY-MM-DD
const formatDate = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};

// 选择日期
const selectDate = (dateValue) => {
  selectedDate.value = dateValue;
  selectedTime.value = ''; // 清空时间选择
  loadAvailableTimeSlots(dateValue);
  updateModelValue();
};

// 选择时间
const selectTime = (timeSlot) => {
  if (!timeSlot.available) return;
  
  selectedTime.value = timeSlot.value;
  updateModelValue();
};

// 更新v-model值
const updateModelValue = () => {
  const value = {
    date: selectedDate.value,
    time: selectedTime.value,
    dateLabel: dateList.value.find(d => d.value === selectedDate.value)?.label || '',
    timeLabel: availableTimeSlots.value.find(t => t.value === selectedTime.value)?.label || ''
  };
  
  emit('update:modelValue', value);
  emit('change', value);
};

// 加载可选时间段
const loadAvailableTimeSlots = (dateValue) => {
  if (!dateValue) {
    availableTimeSlots.value = [];
    return;
  }
  
  // 模拟从后端获取可选时间段
  // 实际应用中这里应该调用API
  availableTimeSlots.value = generateTimeSlots(dateValue);
};

// 生成时间段（模拟数据，实际应从后端获取）
const generateTimeSlots = (dateValue) => {
  const slots = [];
  const selectedDateObj = new Date(dateValue);
  const now = new Date();
  const isToday = formatDate(selectedDateObj) === formatDate(now);
  
  // 早餐时段 7:00-9:00
  addTimeSlotsForPeriod(slots, '7:00', '9:00', 20, isToday, now);
  
  // 午餐时段 11:00-13:00  
  addTimeSlotsForPeriod(slots, '11:00', '13:00', 20, isToday, now);
  
  // 晚餐时段 17:00-19:00
  addTimeSlotsForPeriod(slots, '17:00', '19:00', 20, isToday, now);
  
  // 夜宵时段 22:00-24:00
  addTimeSlotsForPeriod(slots, '22:00', '23:40', 20, isToday, now);
  
  return slots;
};

// 添加时间段
const addTimeSlotsForPeriod = (slots, startTime, endTime, intervalMinutes, isToday, now) => {
  const [startHour, startMinute] = startTime.split(':').map(Number);
  const [endHour, endMinute] = endTime.split(':').map(Number);
  
  let currentHour = startHour;
  let currentMinute = startMinute;
  
  while (currentHour < endHour || (currentHour === endHour && currentMinute <= endMinute)) {
    const nextHour = currentMinute + intervalMinutes >= 60 ? currentHour + 1 : currentHour;
    const nextMinute = (currentMinute + intervalMinutes) % 60;
    
    if (nextHour > endHour || (nextHour === endHour && nextMinute > endMinute)) {
      break;
    }
    
    const startTimeStr = `${String(currentHour).padStart(2, '0')}:${String(currentMinute).padStart(2, '0')}`;
    const endTimeStr = `${String(nextHour).padStart(2, '0')}:${String(nextMinute).padStart(2, '0')}`;
    
    // 检查是否可用（今天的话需要比当前时间晚30分钟）
    let available = true;
    if (isToday) {
      const slotTime = new Date();
      slotTime.setHours(currentHour, currentMinute, 0, 0);
      const minTime = new Date(now.getTime() + 30 * 60 * 1000); // 当前时间 + 30分钟
      available = slotTime >= minTime;
    }
    
    slots.push({
      value: `${startTimeStr}-${endTimeStr}`,
      label: `${startTimeStr}-${endTimeStr}`,
      available: available
    });
    
    currentHour = nextHour;
    currentMinute = nextMinute;
  }
};

// 初始化
onMounted(() => {
  // 默认选中今天
  if (dateList.value.length > 0) {
    selectedDate.value = dateList.value[0].value;
    loadAvailableTimeSlots(selectedDate.value);
  }
  
  // 如果有初始值，设置选中状态
  if (props.modelValue?.date) {
    selectedDate.value = props.modelValue.date;
    selectedTime.value = props.modelValue.time || '';
    loadAvailableTimeSlots(selectedDate.value);
  }
});

// 监听props变化
watch(() => props.modelValue, (newValue) => {
  if (newValue?.date !== selectedDate.value) {
    selectedDate.value = newValue?.date || '';
    selectedTime.value = newValue?.time || '';
    if (selectedDate.value) {
      loadAvailableTimeSlots(selectedDate.value);
    }
  }
}, { deep: true });
</script>

<style scoped>
.datetime-selector {
  width: 100%;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
}

.selector-container {
  display: flex;
  height: 280px;
}

/* 左侧日期列表 */
.date-list {
  width: 140px;
  border-right: 1px solid #e4e7ed;
  background: #fafafa;
  overflow-y: auto;
}

.date-item {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  color: #606266;
}

.date-item:hover {
  background: #f5f7fa;
}

.date-item.active {
  background: #e6f7ff;
  color: #1890ff;
  font-weight: 500;
}

.date-item:last-child {
  border-bottom: none;
}

.date-text {
  text-align: center;
}

/* 右侧时间列表 */
.time-list {
  flex: 1;
  padding: 8px;
  overflow-y: auto;
  background: #fff;
}

.time-item {
  padding: 8px 12px;
  margin-bottom: 6px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  color: #606266;
  text-align: center;
}

.time-item:last-child {
  margin-bottom: 0;
}

.time-item:hover:not(.disabled) {
  border-color: #1890ff;
  background: #f6ffed;
}

.time-item.active {
  background: #1890ff;
  border-color: #1890ff;
  color: #fff;
  font-weight: 500;
}

.time-item.disabled {
  background: #f5f5f5;
  color: #c0c4cc;
  cursor: not-allowed;
  border-color: #e4e7ed;
}

.time-text {
  font-size: 13px;
}

/* 无时间提示 */
.no-time-tip {
  text-align: center;
  color: #909399;
  font-size: 14px;
  padding: 40px 20px;
  line-height: 1.5;
}

/* 滚动条样式 */
.date-list::-webkit-scrollbar,
.time-list::-webkit-scrollbar {
  width: 4px;
}

.date-list::-webkit-scrollbar-track,
.time-list::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.date-list::-webkit-scrollbar-thumb,
.time-list::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 2px;
}

.date-list::-webkit-scrollbar-thumb:hover,
.time-list::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .selector-container {
    height: 240px;
  }
  
  .date-list {
    width: 120px;
  }
  
  .date-item {
    padding: 10px 12px;
    font-size: 13px;
  }
  
  .time-item {
    padding: 6px 8px;
    font-size: 13px;
  }
  
  .time-text {
    font-size: 12px;
  }
}
</style> 