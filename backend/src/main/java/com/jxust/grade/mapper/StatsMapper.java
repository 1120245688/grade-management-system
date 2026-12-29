package com.jxust.grade.mapper;

import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

public interface StatsMapper {
    @Select("SELECT (SELECT COUNT(*) FROM student) AS studentCount,(SELECT COUNT(*) FROM teacher) AS teacherCount,(SELECT COUNT(*) FROM course) AS courseCount,(SELECT COUNT(*) FROM teaching_class) AS classCount,(SELECT COUNT(*) FROM grade_record) AS gradeCount,(SELECT COUNT(*) FROM grade_record WHERE status='SUBMITTED') AS pendingCount")
    Map<String,Object> overview();
    @Select("SELECT COALESCE(ROUND(AVG(total_score),1),0) AS averageScore,COALESCE(ROUND(100.0*SUM(CASE WHEN total_score>=60 THEN 1 ELSE 0 END)/COUNT(*),1),0) AS passRate,COALESCE(ROUND(100.0*SUM(CASE WHEN total_score>=90 THEN 1 ELSE 0 END)/COUNT(*),1),0) AS excellentRate FROM grade_record")
    Map<String,Object> scoreSummary();
    @Select("SELECT CASE WHEN total_score>=90 THEN '优秀' WHEN total_score>=80 THEN '良好' WHEN total_score>=70 THEN '中等' WHEN total_score>=60 THEN '及格' ELSE '不及格' END AS name,COUNT(*) AS `value` FROM grade_record GROUP BY name ORDER BY MIN(total_score) DESC")
    List<Map<String,Object>> distribution();
    @Select("SELECT c.name AS courseName,ROUND(AVG(g.total_score),1) AS averageScore,ROUND(100.0*SUM(CASE WHEN g.total_score>=60 THEN 1 ELSE 0 END)/COUNT(*),1) AS passRate FROM grade_record g JOIN teaching_class tc ON tc.id=g.teaching_class_id JOIN course c ON c.id=tc.course_id GROUP BY c.id,c.name ORDER BY averageScore DESC LIMIT 12")
    List<Map<String,Object>> courseAverages();
    @Select("SELECT c.name AS name,COUNT(*) AS `value` FROM grade_record g JOIN teaching_class tc ON tc.id=g.teaching_class_id JOIN course c ON c.id=tc.course_id WHERE g.total_score<60 GROUP BY c.id,c.name ORDER BY `value` DESC LIMIT 8")
    List<Map<String,Object>> failRanking();
    @Select("SELECT se.name AS semesterName,ROUND(AVG(g.total_score),1) AS averageScore,ROUND(100.0*SUM(CASE WHEN g.total_score>=60 THEN 1 ELSE 0 END)/COUNT(*),1) AS passRate FROM grade_record g JOIN teaching_class tc ON tc.id=g.teaching_class_id JOIN semester se ON se.id=tc.semester_id GROUP BY se.id,se.name ORDER BY se.id")
    List<Map<String,Object>> semesterTrend();
}
