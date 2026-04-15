package com.blog.xlog.mapper;

import com.blog.xlog.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleMapper {
    
    int insert(Article article);

    int update(Article article);

    int delete(@Param("id") Long id);

    Article findById(@Param("id") Long id);

    List<Article> findList(@Param("status") Integer status,
                          @Param("categoryId") Long categoryId,
                          @Param("authorId") Long authorId,
                          @Param("keyword") String keyword);

    List<Article> findHotArticles(@Param("limit") Integer limit);

    void incrementViewCount(@Param("id") Long id);

    void incrementLikeCount(@Param("id") Long id);

    void decrementLikeCount(@Param("id") Long id);

    void incrementCommentCount(@Param("id") Long id);

    void decrementCommentCount(@Param("id") Long id);

    List<Long> findTagIdsByArticleId(@Param("articleId") Long articleId);

    /** 统计文章总数 */
    Long countAll();

    /** 统计总阅读量 */
    Long sumViewCount();
}
