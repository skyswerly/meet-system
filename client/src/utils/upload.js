/**
 * 上传文件到阿里云 OSS（后端中转，避免跨域）
 *
 * @param {File} file - 要上传的文件
 * @param {string} fileType - OSS 素材类型 (AVATAR/DIARY/ALBUM/WISH/BG_IMAGE)
 * @param {Function} onProgress - 进度回调 (percent: 0-100)
 * @returns {Promise<{ossKey: string, url: string}>}
 */
export async function uploadFileToOss(file, fileType, onProgress) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('fileType', fileType)

  // 从 localStorage 读取 token（pinia store 可能未初始化）
  let token = ''
  try {
    const raw = localStorage.getItem('meet-auth')
    if (raw) token = JSON.parse(raw).accessToken || ''
  } catch { /* ignore */ }

  const xhr = new XMLHttpRequest()
  const result = await new Promise((resolve, reject) => {
    xhr.open('POST', '/api/v1/oss/upload')
    xhr.setRequestHeader('Authorization', `Bearer ${token}`)

    xhr.upload.addEventListener('progress', (e) => {
      if (e.lengthComputable && onProgress) {
        onProgress(Math.round((e.loaded / e.total) * 100))
      }
    })

    xhr.addEventListener('load', () => {
      try {
        const res = JSON.parse(xhr.responseText)
        if (res.code === 200) resolve(res.data)
        else reject(new Error(res.message || 'Upload failed'))
      } catch { reject(new Error('Invalid response')) }
    })

    xhr.addEventListener('error', () => reject(new Error('Network error')))
    xhr.addEventListener('abort', () => reject(new Error('Upload cancelled')))
    xhr.send(formData)
  })

  if (onProgress) onProgress(100)
  return { ossKey: result.ossKey, url: result.url || result.ossKey }
}
