package com.jxust.grade.mapper;

import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

public interface OrganizationMapper {
    @Select("SELECT id,code,name FROM college ORDER BY id") List<Map<String,Object>> colleges();
    @Select("SELECT m.id,m.code,m.name,m.college_id AS collegeId,c.name AS collegeName FROM major m JOIN college c ON c.id=m.college_id ORDER BY m.id") List<Map<String,Object>> majors();
    @Select("SELECT c.id,c.code,c.name,c.grade_year AS gradeYear,c.major_id AS majorId,m.name AS majorName FROM class_group c JOIN major m ON m.id=c.major_id ORDER BY c.code") List<Map<String,Object>> classes();
    @Select("SELECT id,name,start_date AS startDate,end_date AS endDate,is_current AS isCurrent FROM semester ORDER BY id DESC") List<Map<String,Object>> semesters();
}
