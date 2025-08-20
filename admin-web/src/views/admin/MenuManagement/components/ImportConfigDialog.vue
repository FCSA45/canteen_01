<template>
  <el-dialog
    :model-value="modelValue"
    @update:model-value="$emit('update:modelValue', $event)"
    title="导入菜单配置"
    width="60%">
    <div class="import-config-content">
      <p>导入功能开发中...</p>
    </div>
    
    <template #footer>
      <el-button @click="$emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" @click="$emit('executeImport')" :loading="loading">
        确认导入
      </el-button>
    </template>
  </el-dialog>
</template>

<script>
export default {
  name: 'ImportConfigDialog',
  props: {
    modelValue: Boolean,
    preview: Array,
    loading: Boolean
  },
  emits: ['update:modelValue', 'fileChange', 'executeImport']
}
</script>

<style scoped>
.import-config-content {
  padding: 10px 0;
}
</style> 