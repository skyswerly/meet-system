import DOMPurify from 'dompurify'

/**
 * HTML 安全渲染工具 — 用于 v-html 场景的 XSS 防护
 *
 * 使用 DOMPurify 清理所有不可信 HTML 内容，移除 <script>、事件处理器等危险元素。
 * 配置遵循项目需求：允许富文本标签（Quill 编辑器输出），禁止脚本执行。
 */

const SANITIZE_CONFIG = {
  // 允许的 HTML 标签（Quill 编辑器常用输出）
  ALLOWED_TAGS: [
    'h1', 'h2', 'h3', 'h4', 'h5', 'h6',
    'p', 'br', 'hr',
    'strong', 'b', 'em', 'i', 'u', 's', 'del',
    'a', 'img',
    'ul', 'ol', 'li',
    'blockquote', 'pre', 'code',
    'span', 'div',
    'table', 'thead', 'tbody', 'tr', 'th', 'td',
    'sub', 'sup'
  ],
  // 允许的属性
  ALLOWED_ATTR: [
    'href', 'target', 'rel',
    'src', 'alt', 'width', 'height',
    'class', 'style',
    'data-*'
  ],
  // 禁止的协议（防止 javascript: URL）
  ALLOWED_URI_REGEXP: /^(?:(?:https?|ftp|mailto|tel):|[^a-z]|[a-z+.-]+(?:[^a-z+.-:]|$))/i
}

/**
 * 清理 HTML 字符串，移除潜在的 XSS 攻击代码
 *
 * @param {string} html - 可能包含恶意代码的 HTML 内容
 * @returns {string} 安全的 HTML 字符串，可直接用于 v-html
 */
export function sanitizeHtml(html) {
  if (!html || typeof html !== 'string') return ''
  return DOMPurify.sanitize(html, SANITIZE_CONFIG)
}

export default sanitizeHtml
