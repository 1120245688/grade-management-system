package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.mapper.GradeMapper;
import com.jxust.grade.service.AuthService;
import com.jxust.grade.service.BasicDataService;
import com.jxust.grade.service.GradeService;
import com.jxust.grade.service.StatsService;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class StatsController {
    private final StatsService stats; private final AuthService auth; private final BasicDataService basics; private final GradeService grades; private final GradeMapper gradeMapper;
    public StatsController(StatsService stats,AuthService auth,BasicDataService basics,GradeService grades,GradeMapper gradeMapper){this.stats=stats;this.auth=auth;this.basics=basics;this.grades=grades;this.gradeMapper=gradeMapper;}
    @GetMapping("/dashboard") public Result<Map<String,Object>> dashboard(){
        Map<String,Object> u=auth.current(); String role=(String)u.get("role"); Map<String,Object> data=new HashMap<>(); data.put("user",u);
        if("ADMIN".equals(role)){data.putAll(stats.overview());data.put("pendingClasses",gradeMapper.auditClasses("SUBMITTED"));}
        else if("TEACHER".equals(role)){Long tid=((Number)u.get("id")).longValue();data.put("classes",basics.classPage(tid,null,null,1,6));data.put("recentGrades",grades.page(null,tid,null,null,null,1,6));}
        else{Long sid=((Number)u.get("id")).longValue();data.put("grades",grades.page(sid,null,"PUBLISHED",null,null,1,8));data.put("averageScore",gradeMapper.studentAverage(sid));data.put("earnedCredits",gradeMapper.earnedCredits(sid));}
        return Result.ok(data);
    }
    @GetMapping("/stats") public Result<Map<String,Object>> analysis(){return Result.ok(stats.analysis());}
    @GetMapping("/health") public Result<Map<String,Object>> health(){return Result.ok(Map.of("status","UP","application","大学成绩管理系统"));}
}
