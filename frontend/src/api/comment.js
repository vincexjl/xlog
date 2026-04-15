import request from '@/utils/request'

// 发表评论
export const addComment = (data) => {
  return request.post('/comment/add', data)
}

// 获取文章评论
export const getArticleComments = (articleId) => {
  return request.get(`/comment/list/${articleId}`)
}

// 删除评论
export const deleteComment = (id) => {
  return request.delete(`/comment/delete/${id}`)
}

// 点赞评论
export const likeComment = (id) => {
  return request.post(`/comment/like/${id}`)
}

// 取消点赞评论
export const unlikeComment = (id) => {
  return request.delete(`/comment/like/${id}`)
}
