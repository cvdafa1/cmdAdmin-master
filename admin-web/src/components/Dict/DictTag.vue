<template>
  <span>{{ dictLabel }}</span>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { dictService } from '@/services/dictService'

const props = defineProps({
  value: {
    type: String,
    default: ''
  },
  dictType: {
    type: String,
    required: true
  }
})

const dictLabel = ref('')

// 获取字典标签
const loadDictLabel = async () => {
  if (!props.dictType || props.value === undefined || props.value === null) {
    dictLabel.value = props.value || ''
    return
  }
  
  try {
    dictLabel.value = await dictService.getDictLabel(props.dictType, props.value)
  } catch (error) {
    dictLabel.value = props.value
  }
}

// 监听属性变化
watch([() => props.value, () => props.dictType], () => {
  loadDictLabel()
})

onMounted(() => {
  loadDictLabel()
})
</script>

<style scoped>
/* 组件样式 */
</style>
