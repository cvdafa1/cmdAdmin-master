import { defineStore } from 'pinia'
import { get } from '@/services/request'

export const useDemoStore = defineStore('demo', () => {
  // 获取订单列表
  const getOrderList = async (params: any) => {
    // 转换前端分页参数为后端Pageable格式
    const transformedParams: any = {
      page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
      size: params.pageSize || 10,
      orderNo: params.orderNo,
      customerName: params.customerName
    }
    
    const response: any = await get('/example/demo-order/list', transformedParams)
    
    // 处理后端返回的分页格式（兼容 page.totalElements 和 totalElements 两种格式）
    const dataList = response.content || response.rows || []
    const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
    
    return { rows: dataList, total: totalCount }
  }

  return {
    getOrderList
  }
})
