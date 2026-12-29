package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.mapper.GradeMapper;
import com.jxust.grade.model.BatchGradeRequest;
import com.jxust.grade.service.AuthService;
import com.jxust.grade.service.GradeService;
import com.jxust.grade.service.LogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grades")
public class GradeController {
    private final GradeService service; private final GradeMapper mapper; private final AuthService auth; private final LogService logs;
    public GradeController(GradeService service,GradeMapper mapper,AuthService auth,LogService logs){this.service=service;this.mapper=mapper;this.auth=auth;this.logs=logs;}
    @GetMapping public Result<Map<String,Object>> list(@RequestParam(required=false) String status,@RequestParam(required=false) Long semesterId,@RequestParam(required=false) String keyword,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="10") int size){
        Map<String,Object> u=auth.current(); Long studentId="STUDENT".equals(u.get("role"))?((Number)u.get("id")).longValue():null; Long teacherId="TEACHER".equals(u.get("role"))?((Number)u.get("id")).longValue():null;
        return Result.ok(service.page(studentId,teacherId,status,semesterId,keyword,page,Math.min(size,100)));
    }
    @GetMapping("/my") public Result<Map<String,Object>> my(@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="20") int size){Long id=((Number)auth.current().get("id")).longValue();return Result.ok(service.page(id,null,"PUBLISHED",null,null,page,Math.min(size,100)));}
    @GetMapping("/class/{classId}") public Result<List<Map<String,Object>>> classGrades(@PathVariable Long classId){Map<String,Object> u=auth.current();if("STUDENT".equals(u.get("role")))throw new com.jxust.grade.common.BusinessException("无权查看班级成绩");Long teacherId="TEACHER".equals(u.get("role"))?((Number)u.get("id")).longValue():null;return Result.ok(service.classGrades(classId,teacherId));}
    @PutMapping("/batch") public Result<Void> save(@Valid @RequestBody BatchGradeRequest request){Long tid=((Number)auth.current().get("id")).longValue();service.saveBatch(request,tid);logs.write(((Number)auth.current().get("userId")).longValue(),"保存成绩","成绩录入","教学班ID="+request.teachingClassId());return Result.ok("成绩草稿已保存",null);}
    @PostMapping("/batch/{classId}/submit") public Result<Void> submit(@PathVariable Long classId){Long tid=((Number)auth.current().get("id")).longValue();service.submit(classId,tid);logs.write(((Number)auth.current().get("userId")).longValue(),"提交审核","成绩录入","教学班ID="+classId);return Result.ok("成绩已提交审核",null);}
    @GetMapping("/audit/classes") public Result<List<Map<String,Object>>> auditClasses(@RequestParam(defaultValue="SUBMITTED") String status){return Result.ok(mapper.auditClasses(status));}
    @PostMapping("/audit/{classId}") public Result<Void> audit(@PathVariable Long classId,@RequestParam boolean approve){service.audit(classId,approve);logs.write(((Number)auth.current().get("userId")).longValue(),approve?"审核通过":"审核退回","成绩审核","教学班ID="+classId);return Result.ok(approve?"审核已通过":"已退回教师修改",null);}
    @PostMapping("/publish/{classId}") public Result<Void> publish(@PathVariable Long classId){service.publish(classId);logs.write(((Number)auth.current().get("userId")).longValue(),"发布成绩","成绩审核","教学班ID="+classId);return Result.ok("成绩已发布",null);}
}
