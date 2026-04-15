package com.blog.xlog.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ArticleTag {
    private Long id;
    private Long articleId;
    private Long tagId;
    private LocalDateTime createTime;
}
