import request from './request'

export function getTaskList(params) { return request.get('/farming/task/list', { params }) }
export function getTaskById(id) { return request.get(`/farming/task/${id}`) }
export function createTask(data) { return request.post('/farming/task', data) }
export function updateTask(id, data) { return request.put(`/farming/task/${id}`, data) }
export function deleteTask(id) { return request.delete(`/farming/task/${id}`) }

export function getFertilizerList(farmlandId) { return request.get('/farming/fertilizer/list', { params: { farmlandId } }) }
export function createFertilizer(data) { return request.post('/farming/fertilizer', data) }
export function deleteFertilizer(id) { return request.delete(`/farming/fertilizer/${id}`) }

export function getPesticideList(farmlandId) { return request.get('/farming/pesticide/list', { params: { farmlandId } }) }
export function createPesticide(data) { return request.post('/farming/pesticide', data) }
export function deletePesticide(id) { return request.delete(`/farming/pesticide/${id}`) }

export function getIrrigationList(farmlandId) { return request.get('/farming/irrigation/list', { params: { farmlandId } }) }
export function createIrrigation(data) { return request.post('/farming/irrigation', data) }
export function deleteIrrigation(id) { return request.delete(`/farming/irrigation/${id}`) }
