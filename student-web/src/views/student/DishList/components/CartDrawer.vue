<template>
  <Teleport to="body">
    <el-drawer
      :model-value="visible"
      @update:modelValue="onUpdateVisible"
      :with-header="false"
      size="80%"
      class="cart-drawer"
    >
      <div class="drawer-header">
        <div class="title">购物车</div>
        <div class="actions">
          <el-button size="small" text type="primary" @click="emitRefresh">刷新</el-button>
          <el-button size="small" text type="danger" @click="clearSelection">清空选择</el-button>
        </div>
      </div>

      <div class="select-all" v-if="normalizedItems.length">
        <el-checkbox v-model="selectAll" @change="toggleSelectAll">全选</el-checkbox>
        <span class="hint">已选 {{ selectedCount }} 件</span>
      </div>

      <div v-if="normalizedItems.length" class="items">
        <div class="item" v-for="it in normalizedItems" :key="it.key">
          <el-checkbox :model-value="selected.has(it.key)" @change="() => toggleItem(it.key)" />
          <el-image :src="it.image || ''" class="thumb" fit="cover" />
          <div class="info">
            <div class="name">{{ it.name }}</div>
            <div class="price">¥{{ it.price.toFixed(2) }}</div>
          </div>
          <div class="qty">
            <el-tag size="small">x {{ it.quantity }}</el-tag>
          </div>
        </div>
      </div>
      
      <el-empty v-else description="购物车是空的" />

      <template #footer>
        <div class="footer-bar">
          <div class="total">
            已选：<span class="strong">{{ selectedCount }}</span> 件，合计
            <span class="amount">¥{{ selectedAmount.toFixed(2) }}</span>
          </div>
          <el-button type="primary" :disabled="selectedCount === 0" @click="checkout">
            去结算
          </el-button>
        </div>
      </template>
    </el-drawer>
  </Teleport>
</template>

<script setup>
import { computed, ref, watch, onMounted } from 'vue'

const props = defineProps({
  visible: { type: Boolean, default: false },
  items: { type: Array, default: () => [] }, // 兼容两种结构
  restaurantId: { type: [String, Number], default: null }
})

const emit = defineEmits(['update:visible', 'checkout', 'changed', 'refresh'])

const onUpdateVisible = (v) => emit('update:visible', v)
const emitRefresh = () => emit('refresh')

// 统一规格化：支持 {dish:{id, name, price, image_url}, quantity} 和 {dishId, name, price, quantity, image}
const normalizedItems = computed(() => {
  return (props.items || []).map((raw, idx) => {
    const dish = raw.dish || {}
    const id = raw.dishId ?? dish.id ?? idx
    return {
      key: id,
      dishId: id,
      name: raw.name ?? dish.name ?? '',
      price: Number(raw.price ?? dish.price ?? 0),
      quantity: Number(raw.quantity ?? 0),
      image: raw.image ?? dish.image_url ?? dish.imageUrl ?? ''
    }
  })
})

// 选择逻辑
const selected = ref(new Set())
const selectAll = ref(true)

const rebuildSelection = () => {
  selected.value = new Set(normalizedItems.value.map(it => it.key))
  selectAll.value = true
}

onMounted(() => {
  if (props.visible) rebuildSelection()
})

watch(() => props.visible, (v) => {
  if (v) rebuildSelection()
})

watch(normalizedItems, () => {
  // 列表变化时尽量保留已有选择
  const keys = new Set(normalizedItems.value.map(it => it.key))
  selected.value = new Set([...selected.value].filter(k => keys.has(k)))
  selectAll.value = selected.value.size === keys.size && keys.size > 0
})

const selectedCount = computed(() => [...selected.value].length)
const selectedAmount = computed(() => {
  const map = new Map(normalizedItems.value.map(it => [it.key, it]))
  let total = 0
  selected.value.forEach(k => {
    const it = map.get(k)
    if (it) total += it.price * it.quantity
  })
  return total
})

function toggleSelectAll(v){
  selectAll.value = !!v
  if (selectAll.value) {
    rebuildSelection()
  } else {
    selected.value = new Set()
  }
}

function toggleItem(key){
  if (selected.value.has(key)) selected.value.delete(key)
  else selected.value.add(key)
  // 同步全选状态
  selectAll.value = selected.value.size === normalizedItems.value.length && normalizedItems.value.length > 0
}

function clearSelection(){
  selected.value = new Set()
  selectAll.value = false
}

function checkout(){
  const map = new Map(normalizedItems.value.map(it => [it.key, it]))
  const picked = [...selected.value].map(k => map.get(k)).filter(Boolean)
  emit('checkout', { items: picked, restaurantId: props.restaurantId, total: selectedAmount.value })
}
</script>

<style scoped>
.cart-drawer :deep(.el-drawer__body){
  display: flex; flex-direction: column; gap: 8px; padding-bottom: 12px;
}
.drawer-header{ display:flex; align-items:center; justify-content:space-between; padding: 4px 4px 8px; border-bottom:1px solid #f0f0f0; }
.title{ font-weight: 600; font-size: 16px; }
.select-all{ display:flex; align-items:center; gap:12px; padding: 8px 4px; }
.hint{ color:#909399; font-size:12px; }
.items{ display:flex; flex-direction:column; gap:10px; overflow:auto; max-height: 50vh; }
.item{ display:flex; align-items:center; gap:10px; padding:8px; border:1px solid #f2f2f2; border-radius:8px; background:#fff; }
.thumb{ width:56px; height:56px; border-radius:6px; background:#f5f7fa; }
.info{ flex:1; min-width:0; }
.name{ font-size:14px; font-weight:600; color:#333; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }
.price{ font-size:12px; color:#ff4757; margin-top:2px; }
.qty{ width:60px; text-align:right; }
.footer-bar{ display:flex; align-items:center; justify-content:space-between; width:100%; }
.total{ font-size:14px; }
.strong{ font-weight:600; }
.amount{ color:#ff4757; font-weight:700; }
</style>
