package com.blog.xlog.mapper;

import com.blog.xlog.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {
    
    int insert(Comment comment);

    int update(Comment comment);

    int delete(@Param("id") Long id);

    Comment findById(@Param("id") Long id);

    List<Comment> findByArticleId(@Param("articleId") Long articleId, @Param("status") Integer status);

    List<Comment> findReplies(@Param("parentId") Long parentId);

    void incrementLikeCount(@Param("id") Long id);

    void decrementLikeCount(@Param("id") Long id);

    List<Comment> findPendingComments();

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 统计评论总数 */
    Long countAll();
}
