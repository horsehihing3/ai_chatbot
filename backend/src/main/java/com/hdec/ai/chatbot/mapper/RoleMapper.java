package com.hdec.ai.chatbot.mapper;

import com.hdec.ai.chatbot.model.Role;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoleMapper {

    @Select("SELECT * FROM roles ORDER BY id")
    List<Role> findAll();

    @Select("SELECT * FROM roles WHERE role_code = #{roleCode}")
    Role findByRoleCode(@Param("roleCode") String roleCode);

    @Select("SELECT * FROM roles WHERE id = #{id}")
    Role findById(@Param("id") Long id);

    @Insert("INSERT INTO roles (role_code, role_name, description) VALUES (#{roleCode}, #{roleName}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Role role);

    @Update("UPDATE roles SET role_name = #{roleName}, description = #{description} WHERE role_code = #{roleCode}")
    void update(Role role);

    @Delete("DELETE FROM roles WHERE role_code = #{roleCode}")
    void deleteByRoleCode(@Param("roleCode") String roleCode);
}
