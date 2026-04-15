package com.blog.xlog.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Article {
    private Long id;
    private String title;
    private String summary;
    private String content;
    private String coverImage;
    private Long authorId;
    private Long categoryId;
    private Integer status; // 0-草稿，1-已发布，2-已删除
    private Long viewCount;
    private Long likeCount;
    private Long commentCount;
    private Integer isTop; // 0-否，1-是
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 非数据库字段
    private String authorName;
    private String categoryName;
}
