package com.blog.xlog.controller;

import com.blog.xlog.common.PageResult;
import com.blog.xlog.common.Result;
import com.blog.xlog.entity.Article;
import com.blog.xlog.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    /**
     * 发布文章
     */
    @PostMapping("/publish")
    public Result<Long> publishArticle(@RequestBody Map<String, Object> params) {
        try {
            Article article = new Article();
            article.setTitle((String) params.get("title"));
            article.setSummary((String) params.get("summary"));
            article.setContent((String) params.get("content"));
            article.setCoverImage((String) params.get("coverImage"));
            article.setCategoryId(params.get("categoryId") != null ? 
                Long.valueOf(params.get("categoryId").toString()) : null);

            @SuppressWarnings("unchecked")
            List<Object> tagIdsRaw = (List<Object>) params.get("tagIds");
            List<Long> tagIds = null;
            if (tagIdsRaw != null) {
                tagIds = new java.util.ArrayList<>();
                for (Object obj : tagIdsRaw) {
                    tagIds.add(Long.valueOf(obj.toString()));
                }
            }

            Long articleId = articleService.publishArticle(article, tagIds);
            return Result.success("发布成功", articleId);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存草稿
     */
    @PostMapping("/draft")
    public Result<Long> saveDraft(@RequestBody Map<String, Object> params) {
        try {
            Article article = new Article();
            article.setTitle((String) params.get("title"));
            article.setSummary((String) params.get("summary"));
            article.setContent((String) params.get("content"));
            article.setCoverImage((String) params.get("coverImage"));
            article.setCategoryId(params.get("categoryId") != null ? 
                Long.valueOf(params.get("categoryId").toString()) : null);

            @SuppressWarnings("unchecked")
            List<Object> tagIdsRaw = (List<Object>) params.get("tagIds");
            List<Long> tagIds = null;
            if (tagIdsRaw != null) {
                tagIds = new java.util.ArrayList<>();
                for (Object obj : tagIdsRaw) {
                    tagIds.add(Long.valueOf(obj.toString()));
                }
            }

            Long articleId = articleService.saveDraft(article, tagIds);
            return Result.success("保存成功", articleId);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新文章
     */
    @PutMapping("/update")
    public Result<Void> updateArticle(@RequestBody Map<String, Object> params) {
        try {
            Article article = new Article();
            article.setId(Long.valueOf(params.get("id").toString()));
            article.setTitle((String) params.get("title"));
            article.setSummary((String) params.get("summary"));
            article.setContent((String) params.get("content"));
            article.setCoverImage((String) params.get("coverImage"));
            article.setCategoryId(params.get("categoryId") != null ? 
                Long.valueOf(params.get("categoryId").toString()) : null);
            article.setStatus(params.get("status") != null ? 
                Integer.valueOf(params.get("status").toString()) : null);

            @SuppressWarnings("unchecked")
            List<Object> tagIdsRaw = (List<Object>) params.get("tagIds");
            List<Long> tagIds = null;
            if (tagIdsRaw != null) {
                tagIds = new java.util.ArrayList<>();
                for (Object obj : tagIdsRaw) {
                    tagIds.add(Long.valueOf(obj.toString()));
                }
            }

            articleService.updateArticle(article, tagIds);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除文章
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteArticle(@PathVariable Long id) {
        try {
            articleService.deleteArticle(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取文章详情
     */
    @GetMapping("/detail/{id}")
    public Result<Article> getArticleDetail(@PathVariable Long id) {
        try {
            Article article = articleService.getArticleDetail(id);
            if (article == null) {
                return Result.error("文章不存在");
            }
            return Result.success(article);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取文章列表
     */
    @GetMapping("/list")
    public Result<PageResult<List<Article>>> getArticleList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        try {
            PageResult<List<Article>> result = articleService.getArticleList(pageNum, pageSize, categoryId, keyword);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取热门文章
     */
    @GetMapping("/hot")
    public Result<List<Article>> getHotArticles(@RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Article> articles = articleService.getHotArticles(limit);
            return Result.success(articles);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 点赞文章
     */
    @PostMapping("/like/{id}")
    public Result<Void> likeArticle(@PathVariable Long id) {
        try {
            articleService.likeArticle(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消点赞
     */
    @DeleteMapping("/like/{id}")
    public Result<Void> unlikeArticle(@PathVariable Long id) {
        try {
            articleService.unlikeArticle(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取我的文章列表
     */
    @GetMapping("/my")
    public Result<PageResult<List<Article>>> getMyArticles(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        try {
            PageResult<List<Article>> result = articleService.getMyArticles(pageNum, pageSize, status);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
