/**
 * 通用CRUD操作Hook
 * 封装了列表查询、分页、加载状态管理等常用功能
 */
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 分页参数接口
export interface PaginationParams {
  pageNum: number
  pageSize: number
}

// 分页结果接口
export interface PageResult<T> {
  rows: T[]
  total: number
}

// 查询参数接口
export interface QueryParams extends PaginationParams {
  [key: string]: any
}

// CRUD API接口
export interface CrudApi<T> {
  getList: (params: QueryParams) => Promise<PageResult<T>>
  save?: (data: Partial<T>) => Promise<any>
  delete?: (ids: string[]) => Promise<any>
  getById?: (id: string) => Promise<T>
}

// CRUD配置选项
export interface UseCrudOptions<T> {
  api: CrudApi<T>
  defaultQuery?: Partial<QueryParams>
  immediate?: boolean
}

export function useCrud<T extends { id?: string }>(options: UseCrudOptions<T>) {
  const { api, defaultQuery = {}, immediate = true } = options

  // 加载状态
  const loading = ref(false)
  
  // 表格数据
  const tableData = ref<T[]>([])
  
  // 总条数
  const total = ref(0)
  
  // 选中的行ID
  const selectedIds = ref<string[]>([])
  
  // 查询参数
  const queryParams = reactive<QueryParams>({
    pageNum: 1,
    pageSize: 10,
    ...defaultQuery
  })

  // 是否有选中项
  const hasSelection = computed(() => selectedIds.value.length > 0)

  // 获取列表数据
  const fetchList = async () => {
    loading.value = true
    try {
      // 过滤掉空值参数
      const params = Object.entries(queryParams).reduce((acc, [key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
          acc[key] = value
        }
        return acc
      }, {} as QueryParams)
      
      const res = await api.getList(params)
      tableData.value = res.rows
      total.value = res.total
      return res
    } catch (error) {
      console.error('Fetch list error:', error)
      tableData.value = []
      total.value = 0
      throw error
    } finally {
      loading.value = false
    }
  }

  // 查询（重置到第一页）
  const handleQuery = () => {
    queryParams.pageNum = 1
    return fetchList()
  }

  // 重置查询
  const resetQuery = () => {
    // 重置分页参数
    queryParams.pageNum = 1
    queryParams.pageSize = 10
    
    // 重置其他查询参数
    Object.keys(defaultQuery).forEach(key => {
      queryParams[key] = defaultQuery[key]
    })
    
    return fetchList()
  }

  // 处理分页变化
  const handlePageChange = (page: number) => {
    queryParams.pageNum = page
    return fetchList()
  }

  // 处理每页条数变化
  const handleSizeChange = (size: number) => {
    queryParams.pageSize = size
    queryParams.pageNum = 1
    return fetchList()
  }

  // 处理选择变化
  const handleSelectionChange = (selection: T[]) => {
    selectedIds.value = selection.map(item => item.id!).filter(Boolean)
  }

  // 删除单条数据
  const handleDelete = async (row: T, message?: string) => {
    if (!api.delete) {
      console.warn('Delete API not provided')
      return
    }
    
    const confirmMessage = message || `确定要删除该记录吗？`
    
    try {
      await ElMessageBox.confirm(confirmMessage, '提示', { type: 'warning' })
      await api.delete([row.id!])
      ElMessage.success('删除成功')
      
      // 如果当前页只有一条数据且不是第一页，则返回上一页
      if (tableData.value.length === 1 && queryParams.pageNum > 1) {
        queryParams.pageNum--
      }
      
      await fetchList()
    } catch (error) {
      // 用户取消或删除失败
      if (error !== 'cancel') {
        console.error('Delete error:', error)
      }
    }
  }

  // 批量删除
  const handleBatchDelete = async (message?: string) => {
    if (!api.delete) {
      console.warn('Delete API not provided')
      return
    }
    
    if (selectedIds.value.length === 0) {
      ElMessage.warning('请选择要删除的记录')
      return
    }
    
    const confirmMessage = message || `确定要删除选中的 ${selectedIds.value.length} 条记录吗？`
    
    try {
      await ElMessageBox.confirm(confirmMessage, '提示', { type: 'warning' })
      await api.delete(selectedIds.value)
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      
      // 如果当前页数据全部删除且不是第一页，则返回上一页
      if (tableData.value.length === selectedIds.value.length && queryParams.pageNum > 1) {
        queryParams.pageNum--
      }
      
      await fetchList()
    } catch (error) {
      if (error !== 'cancel') {
        console.error('Batch delete error:', error)
      }
    }
  }

  // 保存数据（新增/编辑）
  const handleSave = async (data: Partial<T>, isEdit: boolean = false) => {
    if (!api.save) {
      console.warn('Save API not provided')
      return
    }
    
    try {
      await api.save(data)
      ElMessage.success(isEdit ? '修改成功' : '新增成功')
      await fetchList()
      return true
    } catch (error) {
      console.error('Save error:', error)
      return false
    }
  }

  // 获取单条数据详情
  const fetchDetail = async (id: string) => {
    if (!api.getById) {
      console.warn('GetById API not provided')
      return null
    }
    
    try {
      return await api.getById(id)
    } catch (error) {
      console.error('Fetch detail error:', error)
      return null
    }
  }

  // 立即执行查询
  if (immediate) {
    fetchList()
  }

  return {
    // 状态
    loading,
    tableData,
    total,
    selectedIds,
    queryParams,
    hasSelection,
    
    // 方法
    fetchList,
    handleQuery,
    resetQuery,
    handlePageChange,
    handleSizeChange,
    handleSelectionChange,
    handleDelete,
    handleBatchDelete,
    handleSave,
    fetchDetail
  }
}

export default useCrud
