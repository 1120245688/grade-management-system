package com.jxust.grade.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

public interface CourseMapper {
    @Select({"<script>SELECT c.id,c.course_no AS courseNo,c.name,c.credit,c.hours,c.course_type AS courseType,c.college_id AS collegeId,co.name AS collegeName,(SELECT COUNT(*) FROM teaching_class tc WHERE tc.course_id=c.id) AS classCount FROM course c JOIN college co ON co.id=c.college_id WHERE 1=1 <if test='keyword!=null and keyword!=\"\"'>AND (c.name LIKE CONCAT('%',#{keyword},'%') OR c.course_no LIKE CONCAT('%',#{keyword},'%'))</if> <if test='courseType!=null and courseType!=\"\"'>AND c.course_type=#{courseType}</if> ORDER BY c.course_no LIMIT #{size} OFFSET #{offset}</script>"})
    List<Map<String,Object>> findPage(@Param("keyword") String keyword,@Param("courseType") String courseType,@Param("size") int size,@Param("offset") int offset);
    @Select({"<script>SELECT COUNT(*) FROM course c WHERE 1=1 <if test='keyword!=null and keyword!=\"\"'>AND (c.name LIKE CONCAT('%',#{keyword},'%') OR c.course_no LIKE CONCAT('%',#{keyword},'%'))</if> <if test='courseType!=null and courseType!=\"\"'>AND c.course_type=#{courseType}</if></script>"})
    long count(@Param("keyword") String keyword,@Param("courseType") String courseType);
    @Insert("INSERT INTO course(course_no,name,credit,hours,course_type,college_id) VALUES(#{data.courseNo},#{data.name},#{data.credit},#{data.hours},#{data.courseType},#{data.collegeId})")
    int insert(@Param("data") Map<String,Object> data);
    @Update("UPDATE course SET name=#{data.name},credit=#{data.credit},hours=#{data.hours},course_type=#{data.courseType},college_id=#{data.collegeId} WHERE id=#{data.id}")
    int update(@Param("data") Map<String,Object> data);
    @Delete("DELETE FROM course WHERE id=#{id}") int delete(Long id);
    @Select("SELECT COUNT(*) FROM teaching_class WHERE course_id=#{id}") long usage(Long id);
}
