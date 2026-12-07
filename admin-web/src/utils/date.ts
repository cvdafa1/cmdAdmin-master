/**
 * 日期格式化工具函数
 */

/**
 * 格式化日期为指定格式
 * @param date 日期字符串、Date对象或时间戳
 * @param format 格式化模板，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns 格式化后的日期字符串
 */
export function formatDate(
  date: string | Date | number | undefined | null,
  format: string = 'YYYY-MM-DD HH:mm:ss'
): string {
  if (!date) return '-'

  const d = new Date(date)
  if (isNaN(d.getTime())) return '-'

  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', String(year))
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * 格式化日期为日期部分
 * @param date 日期
 * @returns YYYY-MM-DD
 */
export function formatDateOnly(date: string | Date | number | undefined | null): string {
  return formatDate(date, 'YYYY-MM-DD')
}

/**
 * 格式化日期为时间部分
 * @param date 日期
 * @returns HH:mm:ss
 */
export function formatTimeOnly(date: string | Date | number | undefined | null): string {
  return formatDate(date, 'HH:mm:ss')
}

/**
 * 格式化日期为中文格式
 * @param date 日期
 * @returns YYYY年MM月DD日 HH:mm:ss
 */
export function formatDateChinese(date: string | Date | number | undefined | null): string {
  return formatDate(date, 'YYYY年MM月DD日 HH:mm:ss')
}

/**
 * 获取相对时间描述
 * @param date 日期
 * @returns 刚刚、几分钟前、几小时前、几天前等
 */
export function getRelativeTime(date: string | Date | number | undefined | null): string {
  if (!date) return '-'

  const d = new Date(date)
  if (isNaN(d.getTime())) return '-'

  const now = new Date()
  const diff = now.getTime() - d.getTime()
  const seconds = Math.floor(diff / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  const days = Math.floor(hours / 24)

  if (seconds < 60) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`

  return formatDateOnly(date)
}

/**
 * 格式化时长（毫秒转为可读格式）
 * @param milliseconds 毫秒数
 * @returns 格式化后的时长字符串
 */
export function formatDuration(milliseconds: number | undefined | null): string {
  if (!milliseconds || milliseconds < 0) return '0秒'

  const seconds = Math.floor(milliseconds / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  const days = Math.floor(hours / 24)

  if (days > 0) {
    return `${days}天${hours % 24}小时${minutes % 60}分钟`
  } else if (hours > 0) {
    return `${hours}小时${minutes % 60}分钟`
  } else if (minutes > 0) {
    return `${minutes}分钟${seconds % 60}秒`
  } else {
    return `${seconds}秒`
  }
}

/**
 * 格式化文件大小
 * @param bytes 字节数
 * @returns 格式化后的大小字符串
 */
export function formatFileSize(bytes: number | undefined | null): string {
  if (!bytes || bytes < 0) return '0 B'

  const units = ['B', 'KB', 'MB', 'GB', 'TB', 'PB']
  let size = bytes
  let unitIndex = 0

  while (size >= 1024 && unitIndex < units.length - 1) {
    size /= 1024
    unitIndex++
  }

  return `${size.toFixed(2)} ${units[unitIndex]}`
}

/**
 * 获取当前时间戳
 * @returns 时间戳（毫秒）
 */
export function getTimestamp(): number {
  return Date.now()
}

/**
 * 获取今天的开始时间
 * @returns Date对象
 */
export function getTodayStart(): Date {
  const now = new Date()
  now.setHours(0, 0, 0, 0)
  return now
}

/**
 * 获取今天的结束时间
 * @returns Date对象
 */
export function getTodayEnd(): Date {
  const now = new Date()
  now.setHours(23, 59, 59, 999)
  return now
}

/**
 * 获取最近N天的日期范围
 * @param days 天数
 * @returns [开始日期, 结束日期]
 */
export function getRecentDaysRange(days: number): [Date, Date] {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - days)
  start.setHours(0, 0, 0, 0)
  end.setHours(23, 59, 59, 999)
  return [start, end]
}

// 默认导出所有函数
export default {
  formatDate,
  formatDateOnly,
  formatTimeOnly,
  formatDateChinese,
  getRelativeTime,
  formatDuration,
  formatFileSize,
  getTimestamp,
  getTodayStart,
  getTodayEnd,
  getRecentDaysRange
}
