/**
 * 表单验证规则工具
 */

// 用户名验证
export const usernameValidator = {
  required: true,
  message: '请输入用户名',
  trigger: 'blur'
}

export const usernamePattern = {
  pattern: /^[a-zA-Z0-9_]{3,20}$/,
  message: '用户名只能包含字母、数字和下划线，长度3-20位',
  trigger: 'blur'
}

// 昵称验证
export const nicknameValidator = {
  required: true,
  message: '请输入昵称',
  trigger: 'blur'
}

export const nicknamePattern = {
  min: 2,
  max: 20,
  message: '昵称长度在2-20个字符之间',
  trigger: 'blur'
}

// 密码验证
export const passwordValidator = {
  required: true,
  message: '请输入密码',
  trigger: 'blur'
}

export const passwordPattern = {
  pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d@$!%*?&]{6,20}$/,
  message: '密码必须包含大小写字母和数字，长度6-20位',
  trigger: 'blur'
}

// 确认密码验证
export const confirmPasswordValidator = (passwordRef: string) => ({
  required: true,
  validator: (rule: any, value: string, callback: Function) => {
    if (!value) {
      callback(new Error('请确认密码'))
    } else if (value !== passwordRef) {
      callback(new Error('两次输入的密码不一致'))
    } else {
      callback()
    }
  },
  trigger: 'blur'
})

// 邮箱验证
export const emailValidator = {
  type: 'email',
  message: '请输入正确的邮箱地址',
  trigger: 'blur'
}

export const emailPattern = {
  pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
  message: '请输入正确的邮箱地址',
  trigger: 'blur'
}

// 手机号验证
export const phoneValidator = {
  pattern: /^1[3-9]\d{9}$/,
  message: '请输入正确的手机号码',
  trigger: 'blur'
}

// 角色编码验证
export const roleCodeValidator = {
  required: true,
  message: '请输入角色编码',
  trigger: 'blur'
}

export const roleCodePattern = {
  pattern: /^[a-zA-Z][a-zA-Z0-9_]{2,19}$/,
  message: '角色编码必须以字母开头，只能包含字母、数字和下划线，长度3-20位',
  trigger: 'blur'
}

// 角色名称验证
export const roleNameValidator = {
  required: true,
  message: '请输入角色名称',
  trigger: 'blur'
}

// 部门名称验证
export const deptNameValidator = {
  required: true,
  message: '请输入部门名称',
  trigger: 'blur'
}

// 岗位编码验证
export const postCodeValidator = {
  required: true,
  message: '请输入岗位编码',
  trigger: 'blur'
}

// 岗位名称验证
export const postNameValidator = {
  required: true,
  message: '请输入岗位名称',
  trigger: 'blur'
}

// 菜单名称验证
export const menuNameValidator = {
  required: true,
  message: '请输入菜单名称',
  trigger: 'blur'
}

// 菜单路径验证
export const menuPathValidator = {
  required: true,
  message: '请输入菜单路径',
  trigger: 'blur'
}

// 组件路径验证
export const componentPathValidator = {
  required: true,
  message: '请输入组件路径',
  trigger: 'blur'
}

// 权限标识验证
export const permissionValidator = {
  required: true,
  message: '请输入权限标识',
  trigger: 'blur'
}

// 字典类型验证
export const dictTypeValidator = {
  required: true,
  message: '请输入字典类型',
  trigger: 'blur'
}

// 字典标签验证
export const dictLabelValidator = {
  required: true,
  message: '请输入字典标签',
  trigger: 'blur'
}

// 字典键值验证
export const dictValueValidator = {
  required: true,
  message: '请输入字典键值',
  trigger: 'blur'
}

// 参数键名验证
export const paramKeyValidator = {
  required: true,
  message: '请输入参数键名',
  trigger: 'blur'
}

// 参数键值验证
export const paramValueValidator = {
  required: true,
  message: '请输入参数键值',
  trigger: 'blur'
}

// 通知标题验证
export const noticeTitleValidator = {
  required: true,
  message: '请输入通知标题',
  trigger: 'blur'
}

// 通知内容验证
export const noticeContentValidator = {
  required: true,
  message: '请输入通知内容',
  trigger: 'blur'
}

// 任务名称验证
export const jobNameValidator = {
  required: true,
  message: '请输入任务名称',
  trigger: 'blur'
}

// 调用目标字符串验证
export const invokeTargetValidator = {
  required: true,
  message: '请输入调用目标字符串',
  trigger: 'blur'
}

// Cron表达式验证
export const cronExpressionValidator = {
  required: true,
  message: '请输入Cron表达式',
  trigger: 'blur'
}

// 长度验证
export const lengthValidator = (min: number, max: number) => ({
  min,
  max,
  message: `长度在${min}-${max}个字符之间`,
  trigger: 'blur'
})

// 必填验证
export const requiredValidator = (fieldName: string) => ({
  required: true,
  message: `请输入${fieldName}`,
  trigger: 'blur'
})

// 选择验证
export const selectValidator = (fieldName: string) => ({
  required: true,
  message: `请选择${fieldName}`,
  trigger: 'change'
})

// URL验证
export const urlValidator = {
  pattern: /^(https?:\/\/)?([\da-z.-]+)\.([a-z.]{2,6})([/\w .-]*)*\/?$/,
  message: '请输入正确的URL地址',
  trigger: 'blur'
}

// IP地址验证
export const ipValidator = {
  pattern: /^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$/,
  message: '请输入正确的IP地址',
  trigger: 'blur'
}

// 端口号验证
export const portValidator = {
  pattern: /^([1-9]\d{0,3}|[1-5]\d{4}|6[0-4]\d{3}|65[0-4]\d{2}|655[0-2]\d|6553[0-5])$/,
  message: '请输入正确的端口号（1-65535）',
  trigger: 'blur'
}

// 数字验证
export const numberValidator = {
  pattern: /^\d+$/,
  message: '只能输入数字',
  trigger: 'blur'
}

// 正整数验证
export const positiveIntegerValidator = {
  pattern: /^[1-9]\d*$/,
  message: '只能输入正整数',
  trigger: 'blur'
}

// 排序号验证
export const sortOrderValidator = {
  pattern: /^[0-9]\d*$/,
  message: '排序号必须是非负整数',
  trigger: 'blur'
}

// 常用表单规则组合
export const userFormRules = {
  username: [usernameValidator, usernamePattern],
  nickname: [nicknameValidator, nicknamePattern],
  email: [emailValidator],
  phone: [phoneValidator]
}

export const roleFormRules = {
  roleCode: [roleCodeValidator, roleCodePattern],
  roleName: [roleNameValidator]
}

export const deptFormRules = {
  deptName: [deptNameValidator]
}

export const postFormRules = {
  postCode: [postCodeValidator],
  postName: [postNameValidator]
}

export const menuFormRules = {
  menuName: [menuNameValidator],
  path: [menuPathValidator],
  component: [componentPathValidator],
  permission: [permissionValidator]
}

export const dictFormRules = {
  dictType: [dictTypeValidator],
  dictLabel: [dictLabelValidator],
  dictValue: [dictValueValidator]
}

export const paramFormRules = {
  paramKey: [paramKeyValidator],
  paramValue: [paramValueValidator]
}

export const noticeFormRules = {
  noticeTitle: [noticeTitleValidator],
  noticeContent: [noticeContentValidator]
}

export const jobFormRules = {
  jobName: [jobNameValidator],
  invokeTarget: [invokeTargetValidator],
  cronExpression: [cronExpressionValidator]
}
