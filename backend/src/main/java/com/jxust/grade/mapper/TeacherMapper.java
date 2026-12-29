package com.jxust.grade.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

public interface TeacherMapper {
    @Select({"<script>SELECT t.id,t.teacher_no AS teacherNo,u.real_name AS realName,t.title,u.phone,u.email,c.name AS collegeName,u.status FROM teacher t JOIN sys_user u ON u.id=t.user_id JOIN college c ON c.id=t.college_id WHERE 1=1 <if test='keyword!=null and keyword!=\"\"'>AND (u.real_name LIKE CONCAT('%',#{keyword},'%') OR t.teacher_no LIKE CONCAT('%',#{keyword},'%'))</if> ORDER BY t.teacher_no LIMIT #{size} OFFSET #{offset}</script>"})
    List<Map<String,Object>> findPage(@Param("keyword") String keyword,@Param("size") int size,@Param("offset") int offset);
    @Select({"<script>SELECT COUNT(*) FROM teacher t JOIN sys_user u ON u.id=t.user_id WHERE 1=1 <if test='keyword!=null and keyword!=\"\"'>AND (u.real_name LIKE CONCAT('%',#{keyword},'%') OR t.teacher_no LIKE CONCAT('%',#{keyword},'%'))</if></script>"})
    long count(String keyword);
    @Select("SELECT t.id,t.teacher_no AS teacherNo,t.college_id AS collegeId,u.real_name AS realName,c.name AS collegeName FROM teacher t JOIN sys_user u ON u.id=t.user_id JOIN college c ON c.id=t.college_id WHERE t.user_id=#{userId}")
    Map<String,Object> findByUserId(Long userId);
}
