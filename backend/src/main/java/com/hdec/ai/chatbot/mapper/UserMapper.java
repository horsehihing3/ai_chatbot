package com.hdec.ai.chatbot.mapper;

import com.hdec.ai.chatbot.model.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM users WHERE user_id = #{userId}")
    User findByUserId(@Param("userId") String userId);

    @Select("SELECT * FROM users ORDER BY created_at DESC")
    List<User> findAll();

    @Insert("INSERT INTO users (user_id, password, name, email, role_code, complex_id) VALUES (#{userId}, #{password}, #{name}, #{email}, #{roleCode}, #{complexId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);

    @Select("SELECT COUNT(*) FROM users WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") String userId);

    @Update("UPDATE users SET role_code = #{roleCode}, complex_id = #{complexId} WHERE user_id = #{userId}")
    void updateRole(User user);

    @Update("UPDATE users SET name = #{name}, email = #{email} WHERE user_id = #{userId}")
    void updateUserInfo(User user);

    @Update("UPDATE users SET password = #{password} WHERE user_id = #{userId}")
    void updatePassword(User user);

    @Select("SELECT * FROM users WHERE complex_id = #{complexId}")
    List<User> findByComplexId(@Param("complexId") Long complexId);
}
