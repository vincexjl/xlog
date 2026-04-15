package com.blog.xlog.service;

import com.blog.xlog.entity.Tag;
import com.blog.xlog.mapper.TagMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class TagService {

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String TAG_CACHE_KEY = "tag:all";

    /**
     * 获取所有标签
     */
    public List<Tag> getAllTags() {
        // 从缓存获取
        List<Tag> tags = (List<Tag>) redisTemplate.opsForValue().get(TAG_CACHE_KEY);
        
        if (tags == null) {
            tags = tagMapper.findAll();
            // 存入缓存，1小时过期
            redisTemplate.opsForValue().set(TAG_CACHE_KEY, tags, 1, TimeUnit.HOURS);
        }

        return tags;
    }

    /**
     * 创建标签
     */
    @Transactional
    public Long createTag(Tag tag) {
        // 检查标签名是否已存在
        Tag existTag = tagMapper.findByName(tag.getName());
        if (existTag != null) {
            throw new RuntimeException("标签已存在");
        }

        tagMapper.insert(tag);
        
        // 清除缓存
        redisTemplate.delete(TAG_CACHE_KEY);
        
        return tag.getId();
    }

    /**
     * 更新标签
     */
    @Transactional
    public void updateTag(Tag tag) {
        tagMapper.update(tag);
        
        // 清除缓存
        redisTemplate.delete(TAG_CACHE_KEY);
    }

    /**
     * 删除标签
     */
    @Transactional
    public void deleteTag(Long id) {
        // 检查是否有文章使用该标签
        int articleCount = tagMapper.countArticles(id);
        if (articleCount > 0) {
            throw new RuntimeException("该标签被文章使用，无法删除");
        }

        tagMapper.delete(id);
        
        // 清除缓存
        redisTemplate.delete(TAG_CACHE_KEY);
    }
}
