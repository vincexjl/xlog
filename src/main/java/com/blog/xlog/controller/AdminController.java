package com.blog.xlog.controller;

import com.blog.xlog.common.PageResult;
import com.blog.xlog.common.Result;
import com.blog.xlog.context.UserContext;
import com.blog.xlog.entity.Article;
import com.blog.xlog.entity.Comment;
import com.blog.xlog.entity.User;
import com.blog.xlog.mapper.CommentMapper;
import com.blog.xlog.mapper.ArticleMapper;
import com.blog.xlog.mapper.UserMapper;
import com.blog.xlog.service.ArticleService;
import com.blog.xlog.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 获取所有文章列表（管理员）
     */
    @GetMapping("/article/list")
    public Result<PageResult<List<Article>>> getAllArticles(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        try {
            // 检查权限
            if (!UserContext.isAdmin()) {
                return Result.error("无权访问");
            }

            PageResult<List<Article>> result = articleService.getMyArticles(pageNum, pageSize, status);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除文章（管理员）
     */
    @DeleteMapping("/article/delete/{id}")
    public Result<Void> deleteArticle(@PathVariable Long id) {
        try {
            if (!UserContext.isAdmin()) {
                return Result.error("无权操作");
            }
            articleService.deleteArticle(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取待审核评论列表
     */
    @GetMapping("/comment/pending")
    public Result<List<Comment>> getPendingComments() {
        try {
            if (!UserContext.isAdmin()) {
                return Result.error("无权访问");
            }
            List<Comment> comments = commentService.getPendingComments();
            return Result.success(comments);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 审核评论
     */
    @PutMapping("/comment/audit/{id}")
    public Result<String> auditComment(@PathVariable Long id, @RequestParam Integer status) {
        try {
            if (!UserContext.isAdmin()) {
                return Result.error("无权操作");
            }
            commentService.auditComment(id, status);
            return Result.success("审核成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有用户列表
     */
    @GetMapping("/user/list")
    public Result<List<User>> getAllUsers() {
        try {
            if (!UserContext.isAdmin()) {
                return Result.error("无权访问");
            }
            List<User> users = userMapper.findAll();
            return Result.success(users);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取统计数据
     */
    @GetMapping("/stats")
    public Result<java.util.Map<String, Object>> getStats() {
        try {
            if (!UserContext.isAdmin()) {
                return Result.error("无权访问");
            }
            
            java.util.Map<String, Object> stats = new java.util.HashMap<>();
            
            // 文章总数
            stats.put("articleCount", articleMapper.countAll());
            
            // 总阅读量
            stats.put("totalViews", articleMapper.sumViewCount());
            
            // 评论总数
            stats.put("commentCount", commentMapper.countAll());
            
            // 用户总数
            stats.put("userCount", userMapper.countAll());
            
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
