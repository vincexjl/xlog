import request from '@/utils/request'

// 发布文章
export const publishArticle = (data) => {
  return request.post('/article/publish', data)
}

// 保存草稿
export const saveDraft = (data) => {
  return request.post('/article/draft', data)
}

// 更新文章
export const updateArticle = (data) => {
  return request.put('/article/update', data)
}

// 删除文章
export const deleteArticle = (id) => {
  return request.delete(`/article/delete/${id}`)
}

// 获取文章详情
export const getArticleDetail = (id) => {
  return request.get(`/article/detail/${id}`)
}

// 获取文章列表
export const getArticleList = (params) => {
  return request.get('/article/list', { params })
}

// 获取热门文章
export const getHotArticles = (limit = 10) => {
  return request.get('/article/hot', { params: { limit } })
}

// 点赞文章
export const likeArticle = (id) => {
  return request.post(`/article/like/${id}`)
}

// 取消点赞
export const unlikeArticle = (id) => {
  return request.delete(`/article/like/${id}`)
}

// 获取我的文章
export const getMyArticles = (params) => {
  return request.get('/article/my', { params })
}
