<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑兑换地点' : '添加兑换地点'"
    width="600px"
    @close="handleClose"
  >
    <el-form 
      ref="formRef" 
      :model="form" 
      :rules="rules" 
      label-width="100px"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="地点名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入地点名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="地点编码" prop="code">
            <el-input v-model="form.code" placeholder="请输入地点编码" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="地点类型" prop="locationType">
            <el-select v-model="form.locationType" placeholder="请选择地点类型">
              <el-option label="食堂" value="canteen" />
              <el-option label="办公室" value="office" />
              <el-option label="商店" value="store" />
              <el-option label="其他" value="other" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" placeholder="请选择状态">
              <el-option label="正常" value="active" />
              <el-option label="暂停" value="inactive" />
              <el-option label="维护中" value="maintenance" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="详细地址">
        <el-input v-model="form.address" placeholder="请输入详细地址" />
      </el-form-item>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="联系人">
            <el-input v-model="form.contactPerson" placeholder="请输入联系人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系电话">
            <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="工作时间">
        <el-input v-model="form.workingHours" placeholder="例如：周一至周日 08:00-22:00" />
      </el-form-item>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="日处理能力">
            <el-input-number 
              v-model="form.capacity" 
              :min="1" 
              :max="9999"
              style="width: 100%"
              placeholder="单位：件/天"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="排序权重">
            <el-input-number 
              v-model="form.sort" 
              :min="0" 
              :max="9999"
              style="width: 100%"
              placeholder="数值越小排序越靠前"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="经度">
            <el-input-number 
              v-model="form.longitude" 
              :precision="6"
              :min="-180" 
              :max="180"
              style="width: 100%"
              placeholder="GPS经度坐标"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="纬度">
            <el-input-number 
              v-model="form.latitude" 
              :precision="6"
              :min="-90" 
              :max="90"
              style="width: 100%"
              placeholder="GPS纬度坐标"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="地点描述">
        <el-input 
          v-model="form.description" 
          type="textarea" 
          :rows="3"
          placeholder="请输入地点描述信息"
        />
      </el-form-item>

      <el-form-item label="领取须知">
        <el-input 
          v-model="form.notice" 
          type="textarea" 
          :rows="3"
          placeholder="请输入领取须知，如需要携带证件、工作时间等"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleSubmit" 
          :loading="loading"
        >
          {{ isEdit ? '更新' : '添加' }}
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { exchangeAPI } from '@/api/exchange'

const props = defineProps({
  modelValue: Boolean,
  location: Object
})

const emit = defineEmits(['update:modelValue', 'success'])

// 响应式数据
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const formRef = ref()
const loading = ref(false)

const isEdit = computed(() => !!(props.location && props.location.id))

const form = reactive({
  name: '',
  code: '',
  address: '',
  contactPerson: '',
  contactPhone: '',
  workingHours: '',
  locationType: 'canteen',
  canteenId: null,
  capacity: 100,
  longitude: null,
  latitude: null,
  description: '',
  notice: '',
  sort: 0,
  status: 'active'
})

// 验证规则
const rules = {
  name: [
    { required: true, message: '请输入地点名称', trigger: 'blur' },
    { min: 2, max: 50, message: '地点名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入地点编码', trigger: 'blur' },
    { min: 2, max: 20, message: '地点编码长度在 2 到 20 个字符', trigger: 'blur' },
    { validator: validateCode, trigger: 'blur' }
  ],
  locationType: [
    { required: true, message: '请选择地点类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 方法定义
const resetForm = () => {
  Object.assign(form, {
    name: '',
    code: '',
    address: '',
    contactPerson: '',
    contactPhone: '',
    workingHours: '',
    locationType: 'canteen',
    canteenId: null,
    capacity: 100,
    longitude: null,
    latitude: null,
    description: '',
    notice: '',
    sort: 0,
    status: 'active'
  })
}

// 自定义验证器
async function validateCode(rule, value, callback) {
  if (!value) {
    callback()
    return
  }
  
  try {
    const excludeId = isEdit.value ? props.location.id : null
    const res = await exchangeAPI.checkLocationCodeUnique(value, excludeId)
    if (!res.data) {
      callback(new Error('地点编码已存在'))
    } else {
      callback()
    }
  } catch (error) {
    callback(new Error('验证地点编码失败'))
  }
}

// 监听地点变化
watch(() => props.location, (newLocation) => {
  if (newLocation) {
    Object.assign(form, {
      name: newLocation.name || '',
      code: newLocation.code || '',
      address: newLocation.address || '',
      contactPerson: newLocation.contactPerson || '',
      contactPhone: newLocation.contactPhone || '',
      workingHours: newLocation.workingHours || '',
      locationType: newLocation.locationType || 'canteen',
      canteenId: newLocation.canteenId || null,
      capacity: newLocation.capacity || 100,
      longitude: newLocation.longitude || null,
      latitude: newLocation.latitude || null,
      description: newLocation.description || '',
      notice: newLocation.notice || '',
      sort: newLocation.sort || 0,
      status: newLocation.status || 'active'
    })
  } else {
    resetForm()
  }
}, { immediate: true })

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    loading.value = true

    if (isEdit.value) {
      await exchangeAPI.updateExchangeLocation(props.location.id, form)
      ElMessage.success('更新地点成功')
    } else {
      await exchangeAPI.addExchangeLocation(form)
      ElMessage.success('添加地点成功')
    }

    emit('success')
    handleClose()
  } catch (error) {
    if (error.message) {
      ElMessage.error(error.message)
    }
  } finally {
    loading.value = false
  }
}

const handleClose = () => {
  visible.value = false
  if (formRef.value) {
    formRef.value.resetFields()
  }
  resetForm()
}
</script>

<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style> 