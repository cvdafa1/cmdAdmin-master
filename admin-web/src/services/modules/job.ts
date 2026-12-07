import { get, post, del } from '../request'

export interface Job {
  id: string
  jobName: string
  jobGroup: string
  invokeTarget: string
  cronExpression: string
  misfirePolicy: string
  concurrent: string
  status: string
  remark: string
  createTime: string
}

export interface JobLog {
  id: string
  jobName: string
  jobGroup: string
  jobParams: string
  status: string
  result: string
  startTime: string
  endTime: string
  executeTime: number
  errorMsg: string
  createTime: string
}

export interface PageResponse<T> {
  content?: T[]
  rows?: T[]
  page?: {
    totalElements?: number
  }
  totalElements?: number
  total?: number
}

export const jobApi = {
  // 获取任务列表
  getList: async (params: any): Promise<{ rows: Job[], total: number }> => {
    // 转换前端分页参数为后端Pageable格式
    const transformedParams: any = {
      page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
      size: params.pageSize || 10,
    }
    
    // 只添加有值的参数
    if (params.jobName !== undefined && params.jobName !== '') {
      transformedParams.jobName = params.jobName
    }
    
    if (params.status !== undefined && params.status !== '') {
      transformedParams.status = params.status
    }
    
    const response = await get<PageResponse<Job>>('/system/job/list', transformedParams)
    
    // 处理后端返回的分页格式（兼容 page.totalElements 和 totalElements 两种格式）
    const dataList = response.content || response.rows || []
    const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
    
    return { rows: dataList, total: totalCount }
  },

  // 获取任务详情
  getById: (id: string) => get<Job>(`/system/job/${id}`),

  // 新增任务
  add: (data: Partial<Job>) => post<Job>('/system/job/add', data),

  // 修改任务
  update: (data: Partial<Job>) => post<Job>('/system/job/update', data),

  // 删除任务
  delete: (id: string) => del<void>(`/system/job/delete/${id}`),

  // 暂停任务
  pause: (id: string) => post<void>(`/system/job/pause/${id}`),

  // 恢复任务
  resume: (id: string) => post<void>(`/system/job/resume/${id}`),

  // 立即执行任务
  run: (id: string) => post<void>(`/system/job/run/${id}`),

  // 检查任务名称是否唯一
  checkUnique: (jobName: string, jobGroup: string) =>
    get<boolean>('/system/job/checkUnique', { jobName, jobGroup })
}

export const jobLogApi = {
  // 获取日志列表
  getList: async (params: any): Promise<{ rows: JobLog[], total: number }> => {
    // 转换前端分页参数为后端Pageable格式
    const transformedParams: any = {
      page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
      size: params.pageSize || 10,
    }
    
    // 只添加有值的参数
    if (params.jobName !== undefined && params.jobName !== '') {
      transformedParams.jobName = params.jobName
    }
    
    if (params.status !== undefined && params.status !== '') {
      transformedParams.status = params.status
    }
    
    const response = await get<PageResponse<JobLog>>('/system/job/log/list', transformedParams)
    
    // 处理后端返回的分页格式（兼容 page.totalElements 和 totalElements 两种格式）
    const dataList = response.content || response.rows || []
    const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
    
    return { rows: dataList, total: totalCount }
  },

  // 删除日志
  delete: (ids: string[]) => del<void>('/system/job/log/batchDelete', { data: ids }),

  // 清理过期日志
  clean: (days: number) => post<void>('/system/job/log/clean', null, { params: { days } })
}
