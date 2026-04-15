package com.blog.xlog.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Comment {
    private Long id;
    private Long articleId;
    private Long userId;
    private Long parentId;
    private Long replyUserId;
    private String content;
    private Integer status; // 0-待审核，1-已通过，2-已拒绝
    private Long likeCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 非数据库字段
    private String userName;
    private String userAvatar;
    private String replyUserName;
}
