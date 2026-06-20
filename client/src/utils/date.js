import dayjs from 'dayjs'

/**
 * 日期工具函数
 */

/** 格式化日期 */
export function formatDate(date, fmt = 'YYYY-MM-DD') {
  return dayjs(date).format(fmt)
}

