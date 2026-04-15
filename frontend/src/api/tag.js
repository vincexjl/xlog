import request from '@/utils/request'

// 获取所有标签
export const getAllTags = () => {
  return request.get('/tag/list')
}

// 创建标签
export const createTag = (data) => {
  return request.post('/tag/create', data)
}

// 更新标签
export const updateTag = (data) => {
  return request.put('/tag/update', data)
}

// 删除标签
export const deleteTag = (id) => {
  return request.delete(`/tag/delete/${id}`)
}
