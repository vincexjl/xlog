package com.blog.xlog.mapper;

import com.blog.xlog.entity.Tag;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface TagMapper {
    
    @Select("SELECT * FROM tag ORDER BY create_time DESC")
    List<Tag> findAll();

    @Select("SELECT * FROM tag WHERE id = #{id}")
    Tag findById(@Param("id") Long id);

    @Select("SELECT * FROM tag WHERE name = #{name}")
    Tag findByName(@Param("name") String name);

    @Insert("INSERT INTO tag(name) VALUES(#{name})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Tag tag);

    @Update("UPDATE tag SET name=#{name} WHERE id=#{id}")
    int update(Tag tag);

    @Delete("DELETE FROM tag WHERE id = #{id}")
    int delete(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM article_tag WHERE tag_id = #{id}")
    int countArticles(@Param("id") Long id);
}
