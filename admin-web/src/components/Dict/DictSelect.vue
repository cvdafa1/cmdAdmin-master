<template>
  <el-select
    v-model="localValue"
    :placeholder="placeholder"
    :disabled="disabled"
    @change="handleChange"
  >
    <el-option
      v-for="item in dictData"
      :key="item.dictValue"
      :label="item.dictLabel"
      :value="item.dictValue"
    />
  </el-select>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { dictService } from '@/services/dictService'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  dictType: {
    type: String,
    required: true
  },
  placeholder: {
    type: String,
    default: '请选择'
  },
  disabled: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue'])

const dictData = ref<any[]>([])
const localValue = ref(props.modelValue)

// 处理值变化
const handleChange = (value: string) => {
  localValue.value = value
  emit('update:modelValue', value)
}

// 获取字典数据
const loadDictData = async () => {
  if (!props.dictType) return
  
  try {
    dictData.value = await dictService.getDictData(props.dictType)
  } catch (error) {
    // 获取字典数据失败
  }
}

// 监听字典类型变化
watch(() => props.dictType, () => {
  loadDictData()
})

// 监听外部值变化
watch(() => props.modelValue, (newValue) => {
  localValue.value = newValue
})

onMounted(() => {
  loadDictData()
})
</script>

<style scoped>
/* 组件样式 */
</style>
