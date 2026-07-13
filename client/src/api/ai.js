import request from './request'

/** AI 农技助手 API */

/** 流式对话（SSE） */
export function chatStream(data) {
  return fetch('/api/v1/ai/chat/stream', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${localStorage.getItem('token')}` },
    body: JSON.stringify(data)
  })
}

/** 同步对话 */
export function chat(data) {
  return request.post('/ai/chat', data)
}

/** 获取AI状态 */
export function getAiStatus() {
  return request.get('/ai/status')
}
