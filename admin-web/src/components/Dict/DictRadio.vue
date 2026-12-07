<template>
  <el-radio-group v-model="localValue">
    <el-radio
      v-for="item in dictData"
      :key="item.dictValue"
      :value="item.dictValue"
    >
      {{ item.dictLabel }}
    </el-radio>
  </el-radio-group>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { dictService } from '@/services/dictService'

const props = defineProps({
  modelValue: {
    type: [String, Number],
    default: ''
  },
  dictType: {
    type: String,
    required: true
  }
})

const emit = defineEmits(['update:modelValue'])

const dictData = ref<any[]>([])
const loading = ref(false)
const localValue = ref(props.modelValue)

// 同步本地值与传入值
const syncLocalValue = () => {
  localValue.value = props.modelValue || ''
}

// 获取字典数据
const loadDictData = async () => {
  if (!props.dictType) return
  
  loading.value = true
  try {
    dictData.value = await dictService.getDictData(props.dictType)
    // 字典数据加载完成后，重新同步值
    syncLocalValue()
  } catch (error) {
    console.error('获取字典数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 监听 modelValue 变化
watch(() => props.modelValue, () => {
  syncLocalValue()
}, { immediate: true })

// 监听 localValue 变化（用户选择）
watch(() => localValue.value, (newVal) => {
  emit('update:modelValue', newVal)
})

// 监听字典类型变化
watch(() => props.dictType, () => {
  loadDictData()
})

onMounted(() => {
  loadDictData()
})
</script>

<style scoped>
/* 组件样式 */
</style>
