// 日志工具 - 只在开发环境输出日志
// 使用 Vite 的环境变量判断是否为开发环境
const isDev = import.meta.env.DEV as boolean

export const logger = {
  log: (...args: any[]) => {
    if (isDev) console.log(...args)
  },
  error: (...args: any[]) => {
    // 错误日志始终输出，但生产环境可以上报到服务器
    console.error(...args)
  },
  warn: (...args: any[]) => {
    if (isDev) console.warn(...args)
  },
  info: (...args: any[]) => {
    if (isDev) console.info(...args)
  }
}

export default logger
