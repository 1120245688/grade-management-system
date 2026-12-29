package com.jxust.grade.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

public interface TeachingClassMapper {
    @Select({"<script>SELECT tc.id,tc.class_code AS classCode,tc.capacity,c.name AS courseName,c.course_no AS courseNo,c.credit,u.real_name AS teacherName,t.id AS teacherId,cg.name AS className,s.name AS semesterName,tc.course_id AS courseId,tc.class_id AS classId,tc.semester_id AS semesterId,(SELECT COUNT(*) FROM grade_record g WHERE g.teaching_class_id=tc.id) AS studentCount,(SELECT g.status FROM grade_record g WHERE g.teaching_class_id=tc.id LIMIT 1) AS gradeStatus FROM teaching_class tc JOIN course c ON c.id=tc.course_id JOIN teacher t ON t.id=tc.teacher_id JOIN sys_user u ON u.id=t.user_id JOIN class_group cg ON cg.id=tc.class_id JOIN semester s ON s.id=tc.semester_id WHERE 1=1 <if test='teacherId!=null'>AND tc.teacher_id=#{teacherId}</if> <if test='semesterId!=null'>AND tc.semester_id=#{semesterId}</if> <if test='keyword!=null and keyword!=\"\"'>AND (c.name LIKE CONCAT('%',#{keyword},'%') OR cg.name LIKE CONCAT('%',#{keyword},'%'))</if> ORDER BY tc.id LIMIT #{size} OFFSET #{offset}</script>"})
    List<Map<String,Object>> findPage(@Param("teacherId") Long teacherId,@Param("semesterId") Long semesterId,@Param("keyword") String keyword,@Param("size") int size,@Param("offset") int offset);
    @Select({"<script>SELECT COUNT(*) FROM teaching_class tc JOIN course c ON c.id=tc.course_id JOIN class_group cg ON cg.id=tc.class_id WHERE 1=1 <if test='teacherId!=null'>AND tc.teacher_id=#{teacherId}</if> <if test='semesterId!=null'>AND tc.semester_id=#{semesterId}</if> <if test='keyword!=null and keyword!=\"\"'>AND (c.name LIKE CONCAT('%',#{keyword},'%') OR cg.name LIKE CONCAT('%',#{keyword},'%'))</if></script>"})
    long count(@Param("teacherId") Long teacherId,@Param("semesterId") Long semesterId,@Param("keyword") String keyword);
    @Select("SELECT tc.id,tc.class_code AS classCode,c.name AS courseName,cg.name AS className,tc.teacher_id AS teacherId,tc.semester_id AS semesterId FROM teaching_class tc JOIN course c ON c.id=tc.course_id JOIN class_group cg ON cg.id=tc.class_id WHERE tc.id=#{id}")
    Map<String,Object> findById(Long id);
    @Insert("INSERT INTO teaching_class(class_code,course_id,teacher_id,class_id,semester_id,capacity) VALUES(#{data.classCode},#{data.courseId},#{data.teacherId},#{data.classId},#{data.semesterId},#{data.capacity})")
    int insert(@Param("data") Map<String,Object> data);
    @Select("SELECT id,teacher_no AS teacherNo FROM teacher ORDER BY id") List<Map<String,Object>> teacherOptions();
    @Select("SELECT id,name,course_no AS courseNo FROM course ORDER BY course_no") List<Map<String,Object>> courseOptions();
}
