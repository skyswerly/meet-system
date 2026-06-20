/**
 * 前端校验规则
 */

/** 用户名: 2-50 位，非空即可 */
export function isValidUsername(val) {
  return val && val.trim().length >= 2 && val.length <= 50
}

/** 邮箱 */
export function isValidEmail(val) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(val)
}

/** 文件类型是否允许的图片 */
const ALLOWED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']

export function isAllowedImage(file) {
  return ALLOWED_IMAGE_TYPES.includes(file.type)
}

/** 文件类型是否允许的视频 */
const ALLOWED_VIDEO_TYPES = ['video/mp4', 'video/webm']

export function isAllowedVideo(file) {
  return ALLOWED_VIDEO_TYPES.includes(file.type)
}

/** 文件是否在大小限制内 */
export function isFileSizeValid(file, maxMB = 10) {
  return file.size <= maxMB * 1024 * 1024
}

