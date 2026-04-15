package com.blog.xlog.controller;

import com.blog.xlog.common.Result;
import com.blog.xlog.entity.Tag;
import com.blog.xlog.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tag")
public class TagController {

    @Autowired
    private TagService tagService;

    /**
     * 获取所有标签
     */
    @GetMapping("/list")
    public Result<List<Tag>> getAllTags() {
        try {
            List<Tag> tags = tagService.getAllTags();
            return Result.success(tags);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建标签
     */
    @PostMapping("/create")
    public Result<Long> createTag(@RequestBody Tag tag) {
        try {
            Long id = tagService.createTag(tag);
            return Result.success("创建成功", id);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新标签
     */
    @PutMapping("/update")
    public Result<Void> updateTag(@RequestBody Tag tag) {
        try {
            tagService.updateTag(tag);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除标签
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteTag(@PathVariable Long id) {
        try {
            tagService.deleteTag(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
