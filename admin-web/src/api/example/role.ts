import { get } from '@/services/request'

/**
 * 角色权限示例API
 */

// 获取当前用户角色信息
export function getRoleInfo() {
  return get('/example/role/info')
}

// 管理员专属接口
export function adminOnly() {
  return get('/example/role/admin')
}

// 部门经理接口
export function deptManagerOnly() {
  return get('/example/role/dept-manager')
}

// 财务经理接口
export function financeManagerOnly() {
  return get('/example/role/finance-manager')
}

// HR经理接口
export function hrManagerOnly() {
  return get('/example/role/hr-manager')
}

// 管理层接口（多角色）
export function managementOnly() {
  return get('/example/role/management')
}

// 权限字符串接口
export function permissionOnly() {
  return get('/example/role/permission')
}

// 组合权限接口
export function combinedCheck() {
  return get('/example/role/combined')
}

// 普通用户接口
export function userOnly() {
  return get('/example/role/user')
}

// 权限检查
export function checkPermissions() {
  return get('/example/role/check')
}
