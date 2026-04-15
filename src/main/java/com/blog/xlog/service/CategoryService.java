package com.blog.xlog.service;

import com.blog.xlog.entity.Category;
import com.blog.xlog.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CATEGORY_CACHE_KEY = "category:all";

    /**
     * 获取所有分类（树结构）
     */
    public List<Category> getCategoryTree() {
        // 从缓存获取
        List<Category> categories = (List<Category>) redisTemplate.opsForValue().get(CATEGORY_CACHE_KEY);
        
        if (categories == null) {
            categories = categoryMapper.findAll();
            // 存入缓存，1小时过期
            redisTemplate.opsForValue().set(CATEGORY_CACHE_KEY, categories, 1, TimeUnit.HOURS);
        }

        // 构建树结构
        return buildTree(categories);
    }

    /**
     * 构建分类树
     */
    private List<Category> buildTree(List<Category> categories) {
        // 找出所有顶级分类（parentId=0）
        List<Category> rootCategories = categories.stream()
                .filter(c -> c.getParentId() == 0)
                .collect(Collectors.toList());

        // 为每个顶级分类设置子分类
        for (Category root : rootCategories) {
            List<Category> children = categories.stream()
                    .filter(c -> c.getParentId().equals(root.getId()))
                    .collect(Collectors.toList());
            root.setChildren(children.isEmpty() ? null : children);
        }

        return rootCategories;
    }

    /**
     * 创建分类
     */
    @Transactional
    public Long createCategory(Category category) {
        if (category.getSort() == null) {
            category.setSort(0);
        }
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        
        categoryMapper.insert(category);
        
        // 清除缓存
        redisTemplate.delete(CATEGORY_CACHE_KEY);
        
        return category.getId();
    }

    /**
     * 更新分类
     */
    @Transactional
    public void updateCategory(Category category) {
        categoryMapper.update(category);
        
        // 清除缓存
        redisTemplate.delete(CATEGORY_CACHE_KEY);
    }

    /**
     * 删除分类
     */
    @Transactional
    public void deleteCategory(Long id) {
        // 检查是否有文章使用该分类
        int articleCount = categoryMapper.countArticles(id);
        if (articleCount > 0) {
            throw new RuntimeException("该分类下存在文章，无法删除");
        }

        categoryMapper.delete(id);
        
        // 清除缓存
        redisTemplate.delete(CATEGORY_CACHE_KEY);
    }

    /**
     * 获取所有分类列表（平铺）
     */
    public List<Category> getAllCategories() {
        return categoryMapper.findAll();
    }
}
