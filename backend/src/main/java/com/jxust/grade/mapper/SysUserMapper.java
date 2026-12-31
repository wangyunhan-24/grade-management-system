package com.jxust.grade.mapper;

import com.jxust.grade.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 账号持久层
 */
@Mapper
public interface SysUserMapper {

    @Select("SELECT id, username, password, real_name, role, ref_id, status, create_time "
            + "FROM sys_user WHERE username = #{username}")
    SysUser findByUsername(@Param("username") String username);

    @Select("SELECT id, username, password, real_name, role, ref_id, status, create_time "
            + "FROM sys_user WHERE id = #{id}")
    SysUser findById(@Param("id") Long id);

    @Update("UPDATE sys_user SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);
}
