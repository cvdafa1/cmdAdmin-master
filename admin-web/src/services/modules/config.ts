import request from '../request'

/**
 * 获取单个参数值
 * @param paramKey 参数键名
 */
export function getParamValue(paramKey: string) {
  return request.get('/system/param/value', { paramKey })
}

/**
 * 批量获取参数值
 * @param paramKeys 参数键名列表，逗号分隔
 */
export function getParamValues(paramKeys: string) {
  return request.get('/system/param/values', { paramKeys })
}
