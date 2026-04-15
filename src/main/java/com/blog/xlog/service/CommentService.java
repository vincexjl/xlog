package com.blog.xlog.service;

import com.blog.xlog.context.UserContext;
import com.blog.xlog.entity.Comment;
import com.blog.xlog.mapper.ArticleMapper;
import com.blog.xlog.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String COMMENT_RATE_LIMIT_KEY = "comment:rate_limit:";
    private static final int RATE_LIMIT_SECONDS = 60; // 1分钟
    private static final int MAX_COMMENTS_PER_MINUTE = 5; // 最多5条评论/分钟

    /**
     * 发表评论
     */
    @Transactional
    public Long addComment(Comment comment) {
        Long userId = UserContext.getCurrentUserId();

        // Redis限流检查
        String rateLimitKey = COMMENT_RATE_LIMIT_KEY + userId;
        Long count = redisTemplate.opsForValue().increment(rateLimitKey);
        if (count == 1) {
            redisTemplate.expire(rateLimitKey, RATE_LIMIT_SECONDS, TimeUnit.SECONDS);
        }
        if (count > MAX_COMMENTS_PER_MINUTE) {
            throw new RuntimeException("评论过于频繁，请稍后再试");
        }

        comment.setUserId(userId);
        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }
        comment.setStatus(1); // 默认通过审核
        comment.setLikeCount(0L);

        commentMapper.insert(comment);

        // 更新文章评论数
        articleMapper.incrementCommentCount(comment.getArticleId());

        return comment.getId();
    }

    /**
     * 获取文章评论列表（树结构）
     */
    public List<Comment> getArticleComments(Long articleId) {
        // 获取所有顶级评论
        List<Comment> comments = commentMapper.findByArticleId(articleId, 1);
        
        // 过滤出顶级评论（parentId=0）
        List<Comment> rootComments = comments.stream()
                .filter(c -> c.getParentId() == 0)
                .collect(Collectors.toList());

        // 为每个顶级评论添加回复
        for (Comment root : rootComments) {
            List<Comment> replies = comments.stream()
                    .filter(c -> c.getParentId().equals(root.getId()))
                    .collect(Collectors.toList());
            
            if (!replies.isEmpty()) {
                // 设置回复用户名称
                for (Comment reply : replies) {
                    if (reply.getReplyUserId() != null) {
                        // 查找回复的用户名
                        Comment parentComment = comments.stream()
                                .filter(c -> c.getId().equals(reply.getParentId()))
                                .findFirst()
                                .orElse(null);
                        if (parentComment != null) {
                            reply.setReplyUserName(parentComment.getUserName());
                        }
                    }
                }
            }
        }

        return rootComments;
    }

    /**
     * 删除评论
     */
    @Transactional
    public void deleteComment(Long id) {
        Comment comment = commentMapper.findById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        // 验证权限
        if (!comment.getUserId().equals(UserContext.getCurrentUserId()) && !UserContext.isAdmin()) {
            throw new RuntimeException("无权删除此评论");
        }

        commentMapper.delete(id);
        
        // 更新文章评论数
        articleMapper.decrementCommentCount(comment.getArticleId());
    }

    /**
     * 点赞评论
     */
    @Transactional
    public void likeComment(Long commentId) {
        Long userId = UserContext.getCurrentUserId();
        String likeKey = "comment:like:" + commentId;

        // 检查是否已点赞
        Boolean isLiked = redisTemplate.opsForSet().isMember(likeKey, userId);
        if (Boolean.TRUE.equals(isLiked)) {
            throw new RuntimeException("已经点赞过");
        }

        // 记录点赞
        redisTemplate.opsForSet().add(likeKey, userId);
        commentMapper.incrementLikeCount(commentId);
    }

    /**
     * 取消点赞评论
     */
    @Transactional
    public void unlikeComment(Long commentId) {
        Long userId = UserContext.getCurrentUserId();
        String likeKey = "comment:like:" + commentId;

        redisTemplate.opsForSet().remove(likeKey, userId);
        commentMapper.decrementLikeCount(commentId);
    }

    /**
     * 获取待审核评论列表
     */
    public List<Comment> getPendingComments() {
        return commentMapper.findPendingComments();
    }

    /**
     * 审核评论
     */
    @Transactional
    public void auditComment(Long id, Integer status) {
        commentMapper.updateStatus(id, status);
    }
}
