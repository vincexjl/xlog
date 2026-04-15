import request from '@/utils/request'

// 获取分类树
export const getCategoryTree = () => {
  return request.get('/category/tree')
}

// 获取所有分类
export const getAllCategories = () => {
  return request.get('/category/list')
}

// 创建分类
export const createCategory = (data) => {
  return request.post('/category/create', data)
}

// 更新分类
export const updateCategory = (data) => {
  return request.put('/category/update', data)
}

// 删除分类
export const deleteCategory = (id) => {
  return request.delete(`/category/delete/${id}`)
}
