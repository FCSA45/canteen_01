<template>
  <el-dialog
    :model-value="modelValue"
    @update:model-value="$emit('update:modelValue', $event)"
    title="复制菜单"
    width="50%">
    <div class="copy-menu-content">
      <p>复制菜单功能开发中...</p>
    </div>
    
    <template #footer>
      <el-button @click="$emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" @click="$emit('executeCopy')" :loading="loading">
        确认复制
      </el-button>
    </template>
  </el-dialog>
</template>

<script>
export default {
  name: 'CopyMenuDialog',
  props: {
    modelValue: Boolean,
    form: Object,
    availableWindows: Array,
    loading: Boolean
  },
  emits: ['update:modelValue', 'update:form', 'executeCopy']
}
</script>

<style scoped>
.copy-menu-content {
  padding: 20px 0;
}
</style> 