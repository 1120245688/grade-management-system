package com.jxust.grade.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

public interface StudentMapper {
    String COLUMNS = "s.id,s.user_id AS userId,u.username,u.real_name AS realName,u.status,u.phone,u.email,s.student_no AS studentNo,s.gender,s.class_id AS classId,s.admission_year AS admissionYear,c.name AS className,m.name AS majorName,co.name AS collegeName";
    @Select({"<script>SELECT ",COLUMNS," FROM student s JOIN sys_user u ON u.id=s.user_id JOIN class_group c ON c.id=s.class_id JOIN major m ON m.id=c.major_id JOIN college co ON co.id=m.college_id WHERE 1=1 <if test='keyword!=null and keyword!=\"\"'>AND (u.real_name LIKE CONCAT('%',#{keyword},'%') OR s.student_no LIKE CONCAT('%',#{keyword},'%'))</if> <if test='classId!=null'>AND s.class_id=#{classId}</if> <if test='status!=null'>AND u.status=#{status}</if> ORDER BY s.student_no LIMIT #{size} OFFSET #{offset}</script>"})
    List<Map<String,Object>> findPage(@Param("keyword") String keyword,@Param("classId") Long classId,@Param("status") Integer status,@Param("size") int size,@Param("offset") int offset);
    @Select({"<script>SELECT COUNT(*) FROM student s JOIN sys_user u ON u.id=s.user_id WHERE 1=1 <if test='keyword!=null and keyword!=\"\"'>AND (u.real_name LIKE CONCAT('%',#{keyword},'%') OR s.student_no LIKE CONCAT('%',#{keyword},'%'))</if> <if test='classId!=null'>AND s.class_id=#{classId}</if> <if test='status!=null'>AND u.status=#{status}</if></script>"})
    long count(@Param("keyword") String keyword,@Param("classId") Long classId,@Param("status") Integer status);
    @Select("SELECT s.id,s.user_id AS userId,s.student_no AS studentNo,s.class_id AS classId,u.real_name AS realName,c.name AS className FROM student s JOIN sys_user u ON u.id=s.user_id JOIN class_group c ON c.id=s.class_id WHERE u.id=#{userId}")
    Map<String,Object> findByUserId(Long userId);
    @Insert("INSERT INTO student(user_id,student_no,gender,class_id,admission_year) VALUES(#{data.userId},#{data.studentNo},#{data.gender},#{data.classId},#{data.admissionYear})")
    int insert(@Param("data") Map<String,Object> data);
    @Update("UPDATE student SET gender=#{data.gender},class_id=#{data.classId} WHERE id=#{data.id}")
    int update(@Param("data") Map<String,Object> data);
    @Update("UPDATE sys_user SET real_name=#{data.realName},phone=#{data.phone},status=#{data.status} WHERE id=(SELECT user_id FROM student WHERE id=#{data.id})")
    int updateUser(@Param("data") Map<String,Object> data);
    @Select("SELECT user_id FROM student WHERE id=#{id}") Long findUserId(Long id);
}
