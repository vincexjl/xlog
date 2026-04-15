package com.blog.xlog.controller;

import com.blog.xlog.common.Result;
import com.blog.xlog.entity.Comment;
import com.blog.xlog.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 发表评论
     */
    @PostMapping("/add")
    public Result<Long> addComment(@RequestBody Comment comment) {
        try {
            Long id = commentService.addComment(comment);
            return Result.success("评论成功", id);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取文章评论列表
     */
    @GetMapping("/list/{articleId}")
    public Result<List<Comment>> getArticleComments(@PathVariable Long articleId) {
        try {
            List<Comment> comments = commentService.getArticleComments(articleId);
            return Result.success(comments);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        try {
            commentService.deleteComment(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 点赞评论
     */
    @PostMapping("/like/{id}")
    public Result<Void> likeComment(@PathVariable Long id) {
        try {
            commentService.likeComment(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消点赞评论
     */
    @DeleteMapping("/like/{id}")
    public Result<Void> unlikeComment(@PathVariable Long id) {
        try {
            commentService.unlikeComment(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取待审核评论列表（管理员）
     */
    @GetMapping("/pending")
    public Result<List<Comment>> getPendingComments() {
        try {
            List<Comment> comments = commentService.getPendingComments();
            return Result.success(comments);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 审核评论（管理员）
     */
    @PutMapping("/audit/{id}")
    public Result<Void> auditComment(@PathVariable Long id, @RequestParam Integer status) {
        try {
            commentService.auditComment(id, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
