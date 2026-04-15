package com.blog.xlog.mapper;

import com.blog.xlog.entity.Category;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CategoryMapper {
    
    @Select("SELECT * FROM category ORDER BY sort ASC, id ASC")
    List<Category> findAll();

    @Select("SELECT * FROM category WHERE id = #{id}")
    Category findById(@Param("id") Long id);

    @Insert("INSERT INTO category(name, parent_id, sort, description) " +
            "VALUES(#{name}, #{parentId}, #{sort}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Category category);

    @Update("UPDATE category SET name=#{name}, parent_id=#{parentId}, sort=#{sort}, description=#{description} WHERE id=#{id}")
    int update(Category category);

    @Delete("DELETE FROM category WHERE id = #{id}")
    int delete(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM article WHERE category_id = #{id}")
    int countArticles(@Param("id") Long id);
}
