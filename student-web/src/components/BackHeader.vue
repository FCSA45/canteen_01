<template>
  <div class="back-header">
    <el-page-header :title="title" @back="goBack" class="custom-header">
      <template #icon>
        <div class="custom-back-icon">
          <el-icon><ArrowLeft /></el-icon>
        </div>
      </template>
    </el-page-header>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

export default {
  name: 'BackHeader',
  components: {
    ArrowLeft,
  },
  props: {
    title: {
      type: String,
      required: true
    }
  },
  setup() {
    const router = useRouter()
    
    const goBack = () => {
      router.back()
    }

    return {
      goBack
    }
  }
}
</script>

<style scoped>
.back-header {
  margin-bottom: 20px;
  padding: 8px 0;
}

.custom-header {
  --el-page-header-height: 40px;
  --el-page-header-line-height: 40px;
}

.custom-header :deep(.el-page-header__left) {
  position: relative;
  display: inline-flex;
  align-items: center;
  margin-right: 40px;
  cursor: pointer;
  font-size: 15px;
  color: #409EFF;
  transition: all 0.3s;
}

.custom-header :deep(.el-page-header__left):hover {
  opacity: 0.8;
  transform: translateX(-3px);
}

.custom-header :deep(.el-page-header__left):hover .custom-back-icon {
  background: #ecf5ff;
  box-shadow: 0 0 0 6px rgba(64, 158, 255, 0.1);
}

.custom-header :deep(.el-page-header__left)::after {
  content: '';
  position: absolute;
  left: 0;
  bottom: -2px;
  width: 0;
  height: 2px;
  background-color: #409EFF;
  transition: width 0.3s ease;
}

.custom-header :deep(.el-page-header__left):hover::after {
  width: 100%;
}

.custom-back-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #f0f2f5;
  color: #409EFF;
  margin-right: 8px;
  transition: all 0.3s ease;
  box-shadow: 0 0 0 0 rgba(64, 158, 255, 0);
}

.custom-header :deep(.el-page-header__title) {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
</style>