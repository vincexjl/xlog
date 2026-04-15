package com.blog.xlog.service;

import com.blog.xlog.mapper.ArticleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class StatisticsService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String ARTICLE_VIEW_KEY = "article:view:";

    /**
     * 定时同步阅读量到数据库（每5分钟执行一次）
     */
    @Scheduled(fixedRate = 300000)
    public void syncViewCountToDatabase() {
        Set<Object> articleIds = redisTemplate.opsForZSet().range(ARTICLE_VIEW_KEY, 0, -1);
        
        if (articleIds != null && !articleIds.isEmpty()) {
            for (Object articleIdObj : articleIds) {
                String articleId = articleIdObj.toString();
                Double score = redisTemplate.opsForZSet().score(ARTICLE_VIEW_KEY, articleId);
                
                if (score != null && score > 0) {
                    // 更新数据库
                    for (int i = 0; i < score.intValue(); i++) {
                        articleMapper.incrementViewCount(Long.parseLong(articleId));
                    }
                    
                    // 清除Redis中的计数
                    redisTemplate.opsForZSet().remove(ARTICLE_VIEW_KEY, articleId);
                }
            }
        }
    }

    /**
     * 获取文章阅读量（从Redis）
     */
    public Long getArticleViewCount(Long articleId) {
        Double score = redisTemplate.opsForZSet().score(ARTICLE_VIEW_KEY, String.valueOf(articleId));
        return score != null ? score.longValue() : 0L;
    }

    /**
     * 获取热门文章排行（基于Redis）
     */
    public Set<Object> getHotArticles(Integer limit) {
        return redisTemplate.opsForZSet().reverseRange(ARTICLE_VIEW_KEY, 0, limit - 1);
    }
}
