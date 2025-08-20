<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑兑换物品' : '添加兑换物品'"
    width="800px"
    @close="handleClose"
  >
    <el-form 
      ref="formRef" 
      :model="form" 
      :rules="rules" 
      label-width="120px"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="物品名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入物品名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="物品编码" prop="code">
            <el-input v-model="form.code" placeholder="请输入物品编码" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="物品分类" prop="category">
            <el-select v-model="form.category" placeholder="请选择分类">
              <el-option label="校园纪念品" value="memorial" />
              <el-option label="学习用品" value="study" />
              <el-option label="生活用品" value="life" />
              <el-option label="数码配件" value="digital" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所需积分" prop="pointsRequired">
            <el-input-number 
              v-model="form.pointsRequired" 
              :min="1" 
              :max="99999"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="市场价格">
            <el-input-number 
              v-model="form.originalPrice" 
              :min="0" 
              :precision="2"
              style="width: 100%"
              placeholder="原价（可选）"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="库存数量" prop="stock">
            <el-input-number 
              v-model="form.stock" 
              :min="0" 
              :max="99999"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="品牌">
            <el-input v-model="form.brand" placeholder="品牌（可选）" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="重量(g)">
            <el-input-number 
              v-model="form.weight" 
              :min="0" 
              :precision="1"
              style="width: 100%"
              placeholder="重量（可选）"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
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
        <el-col :span="12">
          <el-form-item label="有效天数">
            <el-input-number 
              v-model="form.validDays" 
              :min="1" 
              :max="365"
              style="width: 100%"
              placeholder="兑换码有效天数"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="主图">
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              :before-upload="beforeUpload"
              :on-change="file => handleSingleUpload(file, 'image')"
              :http-request="() => {}"
            >
              <img v-if="form.image" :src="form.image" class="avatar" />
              <div v-else class="upload-placeholder">
                <el-icon><Plus /></el-icon>
                <span>添加图片</span>
              </div>
            </el-upload>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="附加图案">
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              :before-upload="beforeUpload"
              :on-change="file => handleSingleUpload(file, 'patternImage')"
              :http-request="() => {}"
            >
              <img v-if="form.patternImage" :src="form.patternImage" class="avatar" />
              <div v-else class="upload-placeholder">
                <el-icon><Plus /></el-icon>
                <span>添加图片</span>
              </div>
            </el-upload>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="是否精选">
            <el-switch v-model="form.isFeatured" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="是否新品">
            <el-switch v-model="form.isNew" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="是否热门">
            <el-switch v-model="form.isHot" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="物品描述">
        <el-input 
          v-model="form.description" 
          type="textarea" 
          :rows="3"
          placeholder="请输入物品描述"
        />
      </el-form-item>

      <el-form-item label="规格参数">
        <el-input 
          v-model="form.specifications" 
          type="textarea" 
          :rows="2"
          placeholder="请输入规格参数（JSON格式或文本描述）"
        />
      </el-form-item>

      <el-form-item label="标签">
        <el-input 
          v-model="form.tags" 
          placeholder="多个标签用逗号分隔"
        />
      </el-form-item>

      <el-form-item label="兑换地点">
        <el-input 
          v-model="form.exchangeLocation" 
          placeholder="兑换地点（将被动态地点管理取代）"
        />
      </el-form-item>

      <el-form-item label="备注">
        <el-input 
          v-model="form.remark" 
          type="textarea" 
          :rows="2"
          placeholder="备注信息"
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
import { Plus } from '@element-plus/icons-vue'
import { exchangeAPI } from '@/api/exchange'

const props = defineProps({
  modelValue: Boolean,
  item: Object
})

const emit = defineEmits(['update:modelValue', 'success'])

// 响应式数据
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const formRef = ref()
const loading = ref(false)

const isEdit = computed(() => !!(props.item && props.item.id))

const form = reactive({
  name: '',
  code: '',
  description: '',
  category: 'memorial',
  pointsRequired: 1,
  originalPrice: null,
  stock: 100,
  image: '',
  patternImage: '',
  brand: '',
  specifications: '',
  weight: null,
  tags: '',
  isFeatured: false,
  isNew: false,
  isHot: false,
  sort: 0,
  validDays: 7,
  exchangeLocation: '食堂服务台',
  remark: ''
})

// 验证规则
const rules = {
  name: [
    { required: true, message: '请输入物品名称', trigger: 'blur' },
    { min: 2, max: 100, message: '物品名称长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入物品编码', trigger: 'blur' },
    { min: 2, max: 50, message: '物品编码长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择物品分类', trigger: 'change' }
  ],
  pointsRequired: [
    { required: true, message: '请输入所需积分', trigger: 'blur' },
    { type: 'number', min: 1, max: 99999, message: '积分必须在 1 到 99999 之间', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存数量', trigger: 'blur' },
    { type: 'number', min: 0, max: 99999, message: '库存必须在 0 到 99999 之间', trigger: 'blur' }
  ]
}

// 方法定义
const resetForm = () => {
  Object.assign(form, {
    name: '',
    code: '',
    description: '',
    category: 'memorial',
    pointsRequired: 1,
    originalPrice: null,
    stock: 100,
  image: '',
  patternImage: '',
    brand: '',
    specifications: '',
    weight: null,
    tags: '',
    isFeatured: false,
    isNew: false,
    isHot: false,
    sort: 0,
    validDays: 7,
    exchangeLocation: '食堂服务台',
    remark: ''
  })
}

// 图片上传校验
const beforeUpload = (rawFile) => {
  const file = rawFile.raw || rawFile
  const isImg = file.type && file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImg) ElMessage.error('只能上传图片文件')
  if (!isLt5M) ElMessage.error('图片大小不能超过 5MB')
  return isImg && isLt5M
}

// 单图上传通用处理
const handleSingleUpload = async (file, field) => {
  const raw = file.raw || file
  if (!beforeUpload(raw)) return false
  try {
    loading.value = true
    const res = await exchangeAPI.uploadImage(raw, 'exchange')
    if (res.code === 200 && res.data?.url) {
      form[field] = res.data.url
      ElMessage.success('图片已上传')
    } else {
      throw new Error(res.message || '上传失败')
    }
  } catch (e) {
    ElMessage.error(e.message || '上传失败')
  } finally {
    loading.value = false
  }
}

// 监听物品变化
watch(() => props.item, (newItem) => {
  if (newItem) {
    Object.assign(form, {
      name: newItem.name || '',
      code: newItem.code || '',
      description: newItem.description || '',
      category: newItem.category || 'memorial',
      pointsRequired: newItem.points_required || 1,
      originalPrice: newItem.original_price || null,
      stock: newItem.stock || 100,
  image: newItem.image || '',
  patternImage: newItem.pattern_image || '',
      brand: newItem.brand || '',
      specifications: newItem.specifications || '',
      weight: newItem.weight || null,
      tags: newItem.tags || '',
      isFeatured: newItem.is_featured || false,
      isNew: newItem.is_new || false,
      isHot: newItem.is_hot || false,
      sort: newItem.sort || 0,
      validDays: newItem.valid_days || 7,
      exchangeLocation: newItem.exchange_location || '食堂服务台',
      remark: newItem.remark || ''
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

    // 构建提交数据
    const submitData = {
      name: form.name,
      code: form.code,
      description: form.description,
      category: form.category,
      pointsRequired: form.pointsRequired,
      originalPrice: form.originalPrice,
      stock: form.stock,
  image: form.image,
  patternImage: form.patternImage,
      brand: form.brand,
      specifications: form.specifications,
      weight: form.weight,
      tags: form.tags,
      isFeatured: form.isFeatured,
      isNew: form.isNew,
      isHot: form.isHot,
      sort: form.sort,
      status: 'active',
      validDays: form.validDays,
      exchangeLocation: form.exchangeLocation,
      remark: form.remark
    }

    if (isEdit.value) {
      await exchangeAPI.updateExchangeItem(props.item.id, submitData)
      ElMessage.success('更新物品成功')
    } else {
      await exchangeAPI.addExchangeItem(submitData)
      ElMessage.success('添加物品成功')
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

.avatar-uploader {
  width: 160px;
  height: 160px;
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}
.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 6px;
}
.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: var(--el-text-color-placeholder);
}
</style> 