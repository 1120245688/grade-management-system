package com.jxust.grade.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

public interface OperationLogMapper {
    @Insert("INSERT INTO operation_log(user_id,action,target,detail,ip) VALUES(#{userId},#{action},#{target},#{detail},#{ip})")
    int insert(@Param("userId") Long userId,@Param("action") String action,@Param("target") String target,@Param("detail") String detail,@Param("ip") String ip);
    @Select("SELECT l.id,l.action,l.target,l.detail,l.ip,l.created_at AS createdAt,u.real_name AS operatorName,u.username FROM operation_log l LEFT JOIN sys_user u ON u.id=l.user_id ORDER BY l.id DESC LIMIT #{size} OFFSET #{offset}")
    List<Map<String,Object>> findPage(@Param("size") int size,@Param("offset") int offset);
    @Select("SELECT COUNT(*) FROM operation_log") long count();
}
