import request from '../request'

export interface ExampleForm {
  id?: string
  formName: string
  description?: string
  status: number
  formConfig: {
    rule: any[]
    option?: any
  }
  createTime?: string
  updateTime?: string
}

export interface ExampleFormQuery {
  pageNum?: number
  pageSize?: number
  formName?: string
  status?: number
}

// 查询示例表单列表
export function getExampleFormList(params: ExampleFormQuery) {
  return request.get('/example/form/list', { params })
}

// 获取示例表单详情
export function getExampleFormById(id: string) {
  return request.get(`/example/form/${id}`)
}

// 新增示例表单
export function addExampleForm(data: ExampleForm) {
  return request.post('/example/form', data)
}

// 修改示例表单
export function updateExampleForm(data: ExampleForm) {
  return request.put('/example/form', data)
}

// 删除示例表单
export function deleteExampleForm(ids: string[]) {
  return request.delete('/example/form', { data: ids })
}

// 修改示例表单状态
export function updateExampleFormStatus(id: string, status: number) {
  return request.put(`/example/form/status`, { id, status })
}
