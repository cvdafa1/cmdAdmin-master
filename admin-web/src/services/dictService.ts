import { dictApi } from './modules/dict'

// 字典缓存
const dictCache = new Map<string, any[]>()

// 字典服务
export const dictService = {
  // 获取字典数据
  async getDictData(dictType: string): Promise<any[]> {
    // 先从缓存获取
    if (dictCache.has(dictType)) {
      return dictCache.get(dictType) || []
    }
    
    try {
      // 从API获取（使用新的字典API）
      const data = await dictApi.item.getListByType(dictType)
      if (data) {
        // 存入缓存
        dictCache.set(dictType, data)
        return data
      }
    } catch (error) {
      // 获取字典数据失败
    }
    
    return []
  },
  
  // 清除字典缓存
  clearCache(dictType?: string): void {
    if (dictType) {
      dictCache.delete(dictType)
    } else {
      dictCache.clear()
    }
  },
  
  // 刷新字典缓存
  async refreshCache(dictType: string): Promise<any[]> {
    try {
      // 先刷新后端缓存
      await dictApi.item.refreshCache(dictType)
    } catch (error) {
      // 刷新后端字典缓存失败
    }
    // 清除前端缓存并重新获取
    this.clearCache(dictType)
    return this.getDictData(dictType)
  },
  
  // 根据字典值获取标签
  async getDictLabel(dictType: string, dictValue: any): Promise<string> {
    try {
      // 直接调用API获取标签
      const label = await dictApi.item.getLabel(dictType, String(dictValue))
      return label
    } catch (error) {
      return String(dictValue)
    }
  }
}
