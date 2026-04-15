package com.blog.xlog.controller;

import com.blog.xlog.common.PageResult;
import com.blog.xlog.common.Result;
import com.blog.xlog.entity.Article;
import com.blog.xlog.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    @Autowired
    private ArticleService articleService;

    /**
     * 搜索文章
     */
    @GetMapping("/article")
    public Result<PageResult<List<Article>>> searchArticles(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return Result.error("搜索关键词不能为空");
            }
            
            PageResult<List<Article>> result = articleService.getArticleList(
                pageNum, pageSize, null, keyword);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
