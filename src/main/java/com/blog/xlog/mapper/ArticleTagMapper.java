package com.blog.xlog.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ArticleTagMapper {
    
    @Insert("INSERT INTO article_tag(article_id, tag_id) VALUES(#{articleId}, #{tagId})")
    int insert(@Param("articleId") Long articleId, @Param("tagId") Long tagId);

    @Delete("DELETE FROM article_tag WHERE article_id = #{articleId}")
    int deleteByArticleId(@Param("articleId") Long articleId);

    @Select("SELECT tag_id FROM article_tag WHERE article_id = #{articleId}")
    List<Long> findTagIdsByArticleId(@Param("articleId") Long articleId);

    @Select("SELECT t.* FROM tag t INNER JOIN article_tag at ON t.id = at.tag_id WHERE at.article_id = #{articleId}")
    List<Object> findTagsByArticleId(@Param("articleId") Long articleId);
}
