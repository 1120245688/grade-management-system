package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.mapper.TeachingClassMapper;
import com.jxust.grade.service.AuthService;
import com.jxust.grade.service.BasicDataService;
import com.jxust.grade.service.LogService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/classes")
public class TeachingClassController {
    private final BasicDataService service; private final AuthService auth; private final TeachingClassMapper mapper; private final LogService logs;
    public TeachingClassController(BasicDataService service,AuthService auth,TeachingClassMapper mapper,LogService logs){this.service=service;this.auth=auth;this.mapper=mapper;this.logs=logs;}
    @GetMapping public Result<Map<String,Object>> list(@RequestParam(required=false) Long semesterId,@RequestParam(required=false) String keyword,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="10") int size){
        Map<String,Object> user=auth.current(); Long teacherId="TEACHER".equals(user.get("role"))?((Number)user.get("id")).longValue():null;
        return Result.ok(service.classPage(teacherId,semesterId,keyword,page,Math.min(size,100)));
    }
    @PostMapping public Result<Void> create(@RequestBody Map<String,Object> data){service.createClass(data);logs.write(((Number)auth.current().get("userId")).longValue(),"新增教学班","教学班管理",String.valueOf(data.get("classCode")));return Result.ok("教学班创建成功",null);}
    @GetMapping("/options") public Result<Map<String,Object>> options(){return Result.ok(Map.of("teachers",mapper.teacherOptions(),"courses",mapper.courseOptions()));}
}
