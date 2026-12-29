package com.jxust.grade.mapper;

import org.apache.ibatis.annotations.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface GradeMapper {
    String FIELDS = "g.id,g.usual_score AS usualScore,g.midterm_score AS midtermScore,g.final_score AS finalScore,g.total_score AS totalScore,g.status,g.remark,g.updated_at AS updatedAt,s.student_no AS studentNo,u.real_name AS studentName,s.id AS studentId,cg.name AS className,c.name AS courseName,c.credit,tc.id AS teachingClassId,tc.class_code AS classCode,se.name AS semesterName";
    String JOINS = " FROM grade_record g JOIN student s ON s.id=g.student_id JOIN sys_user u ON u.id=s.user_id JOIN class_group cg ON cg.id=s.class_id JOIN teaching_class tc ON tc.id=g.teaching_class_id JOIN course c ON c.id=tc.course_id JOIN semester se ON se.id=tc.semester_id";
    @Select("SELECT "+FIELDS+JOINS+" WHERE g.teaching_class_id=#{classId} ORDER BY s.student_no")
    List<Map<String,Object>> findClassGrades(Long classId);
    @Select({"<script>SELECT ",FIELDS,JOINS," WHERE 1=1 <if test='studentId!=null'>AND s.id=#{studentId}</if> <if test='teacherId!=null'>AND tc.teacher_id=#{teacherId}</if> <if test='status!=null and status!=\"\"'>AND g.status=#{status}</if> <if test='semesterId!=null'>AND tc.semester_id=#{semesterId}</if> <if test='keyword!=null and keyword!=\"\"'>AND (u.real_name LIKE CONCAT('%',#{keyword},'%') OR s.student_no LIKE CONCAT('%',#{keyword},'%') OR c.name LIKE CONCAT('%',#{keyword},'%'))</if> ORDER BY g.id DESC LIMIT #{size} OFFSET #{offset}</script>"})
    List<Map<String,Object>> findPage(@Param("studentId") Long studentId,@Param("teacherId") Long teacherId,@Param("status") String status,@Param("semesterId") Long semesterId,@Param("keyword") String keyword,@Param("size") int size,@Param("offset") int offset);
    @Select({"<script>SELECT COUNT(*) FROM grade_record g JOIN student s ON s.id=g.student_id JOIN sys_user u ON u.id=s.user_id JOIN teaching_class tc ON tc.id=g.teaching_class_id JOIN course c ON c.id=tc.course_id WHERE 1=1 <if test='studentId!=null'>AND s.id=#{studentId}</if> <if test='teacherId!=null'>AND tc.teacher_id=#{teacherId}</if> <if test='status!=null and status!=\"\"'>AND g.status=#{status}</if> <if test='semesterId!=null'>AND tc.semester_id=#{semesterId}</if> <if test='keyword!=null and keyword!=\"\"'>AND (u.real_name LIKE CONCAT('%',#{keyword},'%') OR s.student_no LIKE CONCAT('%',#{keyword},'%') OR c.name LIKE CONCAT('%',#{keyword},'%'))</if></script>"})
    long count(@Param("studentId") Long studentId,@Param("teacherId") Long teacherId,@Param("status") String status,@Param("semesterId") Long semesterId,@Param("keyword") String keyword);
    @Update("UPDATE grade_record SET usual_score=#{usualScore},midterm_score=#{midtermScore},final_score=#{finalScore},total_score=#{totalScore},remark=#{remark},updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int update(@Param("id") Long id,@Param("usualScore") BigDecimal usualScore,@Param("midtermScore") BigDecimal midtermScore,@Param("finalScore") BigDecimal finalScore,@Param("totalScore") BigDecimal totalScore,@Param("remark") String remark);
    @Update("UPDATE grade_record SET status=#{status},updated_at=CURRENT_TIMESTAMP WHERE teaching_class_id=#{classId}")
    int updateStatusByClass(@Param("classId") Long classId,@Param("status") String status);
    @Select("SELECT DISTINCT status FROM grade_record WHERE teaching_class_id=#{classId}") List<String> statuses(Long classId);
    @Select("SELECT COUNT(*) FROM grade_record WHERE teaching_class_id=#{classId} AND (usual_score IS NULL OR midterm_score IS NULL OR final_score IS NULL)") long incomplete(Long classId);
    @Select({"<script>SELECT tc.id,tc.class_code AS classCode,c.name AS courseName,cg.name AS className,u.real_name AS teacherName,COUNT(g.id) AS studentCount,MAX(g.updated_at) AS submittedAt,MAX(g.status) AS status FROM teaching_class tc JOIN course c ON c.id=tc.course_id JOIN class_group cg ON cg.id=tc.class_id JOIN teacher t ON t.id=tc.teacher_id JOIN sys_user u ON u.id=t.user_id JOIN grade_record g ON g.teaching_class_id=tc.id WHERE g.status=#{status} GROUP BY tc.id,tc.class_code,c.name,cg.name,u.real_name ORDER BY submittedAt DESC</script>"})
    List<Map<String,Object>> auditClasses(String status);
    @Select("SELECT COALESCE(AVG(total_score),0) FROM grade_record WHERE student_id=#{studentId} AND status='PUBLISHED'") BigDecimal studentAverage(Long studentId);
    @Select("SELECT COALESCE(SUM(c.credit),0) FROM grade_record g JOIN teaching_class tc ON tc.id=g.teaching_class_id JOIN course c ON c.id=tc.course_id WHERE g.student_id=#{studentId} AND g.status='PUBLISHED' AND g.total_score>=60") BigDecimal earnedCredits(Long studentId);
}
