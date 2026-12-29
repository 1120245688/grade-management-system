package com.jxust.grade.mapper;

import com.jxust.grade.model.SysUser;
import org.apache.ibatis.annotations.*;
import java.util.Map;

public interface SysUserMapper {
    @Select("SELECT * FROM sys_user WHERE username=#{username}")
    SysUser findByUsername(String username);
    @Select("SELECT * FROM sys_user WHERE id=#{id}")
    SysUser findById(Long id);
    @Update("UPDATE sys_user SET password=#{password},updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);
    @Insert("INSERT INTO sys_user(username,password,real_name,role,status,phone,email) VALUES(#{data.username},#{data.password},#{data.realName},#{data.role},1,#{data.phone},#{data.email})")
    @Options(useGeneratedKeys=true,keyProperty="data.id")
    int insert(@Param("data") Map<String,Object> data);
    @Delete("DELETE FROM sys_user WHERE id=#{id}") int delete(Long id);
}
