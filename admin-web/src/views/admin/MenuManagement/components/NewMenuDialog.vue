<template>
  <el-dialog 
    v-model="visible" 
    title="新建菜单" 
    width="500px"
    @close="handleClose">
    
    <el-form 
      ref="formRef" 
      :model="formData" 
      :rules="rules" 
      label-width="100px">
      
      <!-- 基本信息 -->
      <el-form-item label="菜单名称" prop="templateName">
        <el-input 
          v-model="formData.templateName" 
          placeholder="请输入菜单名称"
          clearable />
      </el-form-item>
      
      <el-form-item label="餐次类型" prop="mealType">
        <el-select 
          v-model="formData.mealType" 
          placeholder="选择餐次"
          style="width: 100%">
          <el-option label="早餐" value="breakfast" />
          <el-option label="午餐" value="lunch" />
          <el-option label="晚餐" value="dinner" />
          <el-option label="夜宵" value="midnight" />
        </el-select>
      </el-form-item>
      
      <!-- 创建方式 -->
      <el-form-item label="创建方式">
        <el-radio-group v-model="formData.createMode">
          <el-radio value="blank">空白菜单</el-radio>
          <el-radio value="copy" :disabled="availableMenus.length === 0">复制现有菜单</el-radio>
        </el-radio-group>
      </el-form-item>
      
      <!-- 复制来源 -->
      <el-form-item 
        v-if="formData.createMode === 'copy'"
        label="复制来源" 
        prop="copyFromMenuId">
        <el-select 
          v-model="formData.copyFromMenuId" 
          placeholder="选择要复制的菜单"
          style="width: 100%"
          filterable>
          <el-option
            v-for="menu in availableMenus"
            :key="menu.id"
            :label="`${menu.name || menu.template_name} (${menu.date})`"
            :value="menu.id">
            <div style="display: flex; justify-content: space-between;">
              <span>{{ menu.name || menu.template_name }}</span>
              <span style="color: #8492a6; font-size: 13px;">
                {{ menu.date }} - {{ getMealTypeName(menu.meal_type) }}
              </span>
            </div>
          </el-option>
        </el-select>
      </el-form-item>
      
      <!-- 菜单描述 -->
      <el-form-item label="菜单描述">
        <el-input 
          v-model="formData.description" 
          type="textarea"
          placeholder="请输入菜单描述（可选）"
          :rows="3"
          maxlength="200"
          show-word-limit />
      </el-form-item>
      
      <!-- 简化的设置选项 -->
      <el-form-item label="菜单状态">
        <el-radio-group v-model="formData.menuStatus">
          <el-radio value="active">立即上架（作为当前菜单）</el-radio>
          <el-radio value="standby">备用状态（稍后切换上架）</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button 
          type="primary" 
          :loading="loading"
          @click="handleSubmit">
          {{ loading ? '创建中...' : '创建菜单' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { menuAPI } from '@/api/menu'

export default {
  name: 'NewMenuDialog',
  props: {
    modelValue: {
      type: Boolean,
      default: false
    },
    windowId: {
      type: Number,
      required: true
    },
    selectedDate: {
      type: String,
      required: true
    },
    currentMealType: {
      type: String,
      default: 'lunch'
    },
    existingMenus: {
      type: Array,
      default: () => []
    }
  },
  emits: ['update:modelValue', 'success'],
  setup(props, { emit }) {
    const formRef = ref(null)
    const loading = ref(false)
    const availableMenus = ref([])
    
    const visible = computed({
      get: () => props.modelValue,
      set: (value) => emit('update:modelValue', value)
    })
    
    const formData = reactive({
      templateName: '',
      mealType: 'lunch',
      createMode: 'blank',
      copyFromMenuId: null,
      description: '',
      menuStatus: 'active' // 'active' 或 'standby'
    })
    
    // 简化的表单验证规则
    const rules = {
      templateName: [
        { required: true, message: '请输入菜单名称', trigger: 'blur' },
        { min: 2, max: 50, message: '名称长度在 2 到 50 个字符', trigger: 'blur' }
      ],
      mealType: [
        { required: true, message: '请选择餐次类型', trigger: 'change' }
      ],
      copyFromMenuId: [
        { 
          validator: (rule, value, callback) => {
            if (formData.createMode === 'copy' && !value) {
              callback(new Error('请选择要复制的菜单'))
            } else {
              callback()
            }
          }, 
          trigger: 'change' 
        }
      ]
    }
    
    // 监听对话框打开，加载数据
    watch(() => props.modelValue, (newVal) => {
      if (newVal) {
        loadAvailableMenus()
        resetForm()
      }
    })
    
    const loadAvailableMenus = async () => {
      try {
        // 获取当前系统中可复制的菜单
        const response = await menuAPI.getMenuHistory({ limit: 20 })
        if (response.code === 200) {
          availableMenus.value = response.data || []
        }
      } catch (error) {
        console.error('加载菜单列表失败:', error)
        availableMenus.value = []
      }
    }
    
    const resetForm = () => {
      // 使用传入的餐次类型作为默认值
      const currentMealTypeName = getMealTypeName(props.currentMealType)
      formData.templateName = `${currentMealTypeName}菜单-${formatDate(props.selectedDate)}`
      formData.mealType = props.currentMealType
      formData.createMode = 'blank'
      formData.copyFromMenuId = null
      formData.description = ''
      
      // 根据现有菜单数量决定默认状态
      if (props.existingMenus.length === 0) {
        formData.menuStatus = 'active' // 第一个菜单默认为活跃
      } else {
        formData.menuStatus = 'standby' // 第二个菜单默认为备用
      }
      
      if (formRef.value) {
        formRef.value.clearValidate()
      }
    }
    
    const getCurrentMealTypeName = () => {
      const hour = new Date().getHours()
      if (hour >= 6 && hour < 10) return '早餐菜单'
      if (hour >= 10 && hour < 14) return '午餐菜单'
      if (hour >= 14 && hour < 20) return '晚餐菜单'
      return '夜宵菜单'
    }
    
    const getDefaultMealType = () => {
      const hour = new Date().getHours()
      if (hour >= 6 && hour < 10) return 'breakfast'
      if (hour >= 10 && hour < 14) return 'lunch'
      if (hour >= 14 && hour < 20) return 'dinner'
      return 'midnight'
    }
    
    const formatDate = (dateStr) => {
      const date = new Date(dateStr)
      const month = date.getMonth() + 1
      const day = date.getDate()
      return `${month}月${day}日`
    }
    
    const getMealTypeName = (mealType) => {
      const types = {
        breakfast: '早餐',
        lunch: '午餐', 
        dinner: '晚餐',
        midnight: '夜宵'
      }
      return types[mealType] || mealType
    }
    
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      try {
        const valid = await formRef.value.validate()
        if (!valid) return
        
        loading.value = true
        
        // 检查是否超过菜单数量限制
        if (props.existingMenus.length >= 2) {
          ElMessage.warning('每个窗口最多只能有2个菜单模板')
          return
        }
        
        const submitData = {
          windowId: props.windowId,
          date: props.selectedDate,
          templateName: formData.templateName,
          mealType: formData.mealType,
          description: formData.description,
          isActive: formData.menuStatus === 'active',
          createMode: formData.createMode,
          copyFromMenuId: formData.copyFromMenuId,
          dishes: formData.createMode === 'blank' ? [] : undefined // 空白菜单或从复制源获取
        }
        
        const response = await menuAPI.createMenu(submitData)
        
        if (response.code === 200) {
          ElMessage.success('菜单创建成功')
          emit('success', {
            menu: response.data,
            mealType: formData.mealType,
            shouldSwitchMealType: formData.mealType !== props.currentMealType
          })
          handleClose()
        } else {
          ElMessage.error(response.message || '创建失败')
        }
      } catch (error) {
        console.error('创建菜单失败:', error)
        ElMessage.error('创建菜单失败')
      } finally {
        loading.value = false
      }
    }
    
    const handleClose = () => {
      visible.value = false
    }
    
    return {
      formRef,
      visible,
      formData,
      rules,
      loading,
      availableMenus,
      getMealTypeName,
      handleSubmit,
      handleClose
    }
  }
}
</script>

<style scoped>
.dialog-footer {
  text-align: right;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}

.el-select .el-option {
  height: auto;
  line-height: 1.5;
  padding: 8px 20px;
}

:deep(.el-radio) {
  margin-bottom: 8px;
  display: block;
}

:deep(.el-radio__label) {
  white-space: normal;
  line-height: 1.4;
}
</style>