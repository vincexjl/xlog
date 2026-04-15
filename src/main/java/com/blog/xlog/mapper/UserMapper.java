package com.blog.xlog.mapper;

import com.blog.xlog.entity.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {
    
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    @Select("SELECT * FROM user WHERE email = #{email}")
    User findByEmail(@Param("email") String email);

    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(@Param("id") Long id);

    @Insert("INSERT INTO user(username, password, email, nickname, role, status) " +
            "VALUES(#{username}, #{password}, #{email}, #{nickname}, #{role}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE user SET nickname=#{nickname}, email=#{email}, avatar=#{avatar} WHERE id=#{id}")
    int update(User user);

    @Update("UPDATE user SET status=#{status} WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Select("SELECT * FROM user")
    java.util.List<User> findAll();

    @Select("SELECT COUNT(*) FROM user")
    Long countAll();
}
