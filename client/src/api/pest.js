import request from './request'

export function getDetectList(params) { return request.get('/pest/detect/list', { params }) }
export function getDetectById(id) { return request.get(`/pest/detect/${id}`) }
export function createDetect(data) { return request.post('/pest/detect', data) }
export function confirmDetect(id) { return request.put(`/pest/detect/${id}/confirm`) }

export function getWarningList(params) { return request.get('/pest/warning/list', { params }) }
export function createWarning(data) { return request.post('/pest/warning', data) }
export function cancelWarning(id) { return request.put(`/pest/warning/${id}/cancel`) }

export function getKnowledgeList(params) { return request.get('/pest/knowledge/list', { params }) }
export function createKnowledge(data) { return request.post('/pest/knowledge', data) }
export function deleteKnowledge(id) { return request.delete(`/pest/knowledge/${id}`) }
