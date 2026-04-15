package com.blog.xlog.service;

import com.blog.xlog.common.PageResult;
import com.blog.xlog.context.UserContext;
import com.blog.xlog.entity.Article;
import com.blog.xlog.mapper.ArticleMapper;
import com.blog.xlog.mapper.ArticleTagMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 文章服务层
 * 负责文章相关的业务逻辑处理，包括文章发布、编辑、删除、查询、点赞、阅读量统计等功能
 * 使用Redis缓存提升性能，并实现阅读量的异步统计
 * 
 * @author XLog
 * @since 1.0.0
 */
@Slf4j
@Service
public class ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private ArticleTagMapper articleTagMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /** Redis键前缀 - 文章阅读量统计（ZSet结构） */
    private static final String ARTICLE_VIEW_KEY = "article:view:";
    /** Redis键前缀 - 文章点赞用户（Set结构） */
    private static final String ARTICLE_LIKE_KEY = "article:like:";
    /** Redis键 - 热门文章缓存 */
    private static final String ARTICLE_HOT_KEY = "article:hot";

    /**
     * 发布文章
     */
    @Transactional
    public Long publishArticle(Article article, List<Long> tagIds) {
        Long userId = UserContext.getCurrentUserId();
        article.setAuthorId(userId);
        article.setStatus(1); // 已发布
        article.setPublishTime(LocalDateTime.now());
        article.setViewCount(0L);
        article.setLikeCount(0L);
        article.setCommentCount(0L);
        article.setIsTop(0);

        articleMapper.insert(article);

        // 保存标签关联
        if (tagIds != null && !tagIds.isEmpty()) {
            for (Long tagId : tagIds) {
                articleTagMapper.insert(article.getId(), tagId);
            }
        }

        return article.getId();
    }

    /**
     * 保存草稿
     */
    @Transactional
    public Long saveDraft(Article article, List<Long> tagIds) {
        Long userId = UserContext.getCurrentUserId();
        article.setAuthorId(userId);
        article.setStatus(0); // 草稿

        articleMapper.insert(article);

        // 保存标签关联
        if (tagIds != null && !tagIds.isEmpty()) {
            for (Long tagId : tagIds) {
                articleTagMapper.insert(article.getId(), tagId);
            }
        }

        return article.getId();
    }

    /**
     * 更新文章
     */
    @Transactional
    public void updateArticle(Article article, List<Long> tagIds) {
        // 验证权限
        Article existArticle = articleMapper.findById(article.getId());
        if (existArticle == null || !existArticle.getAuthorId().equals(UserContext.getCurrentUserId())) {
            throw new RuntimeException("无权修改此文章");
        }

        articleMapper.update(article);

        // 更新标签关联
        articleTagMapper.deleteByArticleId(article.getId());
        if (tagIds != null && !tagIds.isEmpty()) {
            for (Long tagId : tagIds) {
                articleTagMapper.insert(article.getId(), tagId);
            }
        }

        // 清除缓存
        redisTemplate.delete("article:" + article.getId());
    }

    /**
     * 删除文章
     */
    @Transactional
    public void deleteArticle(Long id) {
        Article article = articleMapper.findById(id);
        if (article == null || (!article.getAuthorId().equals(UserContext.getCurrentUserId()) && !UserContext.isAdmin())) {
            throw new RuntimeException("无权删除此文章");
        }

        articleMapper.delete(id);
        articleTagMapper.deleteByArticleId(id);
        
        // 清除缓存
        redisTemplate.delete("article:" + id);
    }

    /**
     * 获取文章详情
     */
    public Article getArticleDetail(Long id) {
        // 先从缓存获取
        String cacheKey = "article:" + id;
        Article article = (Article) redisTemplate.opsForValue().get(cacheKey);
        
        if (article == null) {
            article = articleMapper.findById(id);
            if (article != null && article.getStatus() == 1) {
                // 存入缓存，30分钟过期
                redisTemplate.opsForValue().set(cacheKey, article, 30, TimeUnit.MINUTES);
            }
        }

        if (article != null && article.getStatus() == 1) {
            // 增加阅读量（使用Redis）
            redisTemplate.opsForZSet().incrementScore(ARTICLE_VIEW_KEY, String.valueOf(id), 1);
        }

        return article;
    }

    /**
     * 获取文章列表
     */
    public PageResult<List<Article>> getArticleList(Integer pageNum, Integer pageSize, 
                                                     Long categoryId, String keyword) {
        int offset = (pageNum - 1) * pageSize;
        
        List<Article> list = articleMapper.findList(1, categoryId, null, keyword);
        
        // 分页处理
        int total = list.size();
        int fromIndex = Math.min(offset, total);
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<Article> pageList = list.subList(fromIndex, toIndex);

        return new PageResult<>((long) total, pageNum, pageSize, pageList);
    }

    /**
     * 获取热门文章
     */
    public List<Article> getHotArticles(Integer limit) {
        // 从Redis获取热门阅读的文章ID
        Set<Object> hotArticleIds = redisTemplate.opsForZSet()
                .reverseRange(ARTICLE_VIEW_KEY, 0, limit - 1);

        if (hotArticleIds != null && !hotArticleIds.isEmpty()) {
            // TODO: 根据ID列表查询文章
        }

        // 降级：从数据库查询
        return articleMapper.findHotArticles(limit);
    }

    /**
     * 点赞文章
     */
    @Transactional
    public void likeArticle(Long articleId) {
        Long userId = UserContext.getCurrentUserId();
        String likeKey = ARTICLE_LIKE_KEY + articleId;

        // 检查是否已点赞
        Boolean isLiked = redisTemplate.opsForSet().isMember(likeKey, userId);
        if (Boolean.TRUE.equals(isLiked)) {
            throw new RuntimeException("已经点赞过");
        }

        // 记录点赞
        redisTemplate.opsForSet().add(likeKey, userId);
        articleMapper.incrementLikeCount(articleId);
    }

    /**
     * 取消点赞
     */
    @Transactional
    public void unlikeArticle(Long articleId) {
        Long userId = UserContext.getCurrentUserId();
        String likeKey = ARTICLE_LIKE_KEY + articleId;

        redisTemplate.opsForSet().remove(likeKey, userId);
        articleMapper.decrementLikeCount(articleId);
    }

    /**
     * 获取我的文章列表
     */
    public PageResult<List<Article>> getMyArticles(Integer pageNum, Integer pageSize, Integer status) {
        Long userId = UserContext.getCurrentUserId();
        int offset = (pageNum - 1) * pageSize;
        
        List<Article> list = articleMapper.findList(status, null, userId, null);
        
        int total = list.size();
        int fromIndex = Math.min(offset, total);
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<Article> pageList = list.subList(fromIndex, toIndex);

        return new PageResult<>((long) total, pageNum, pageSize, pageList);
    }
}
