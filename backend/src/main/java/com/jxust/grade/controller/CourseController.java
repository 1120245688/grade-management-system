package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.service.AuthService;
import com.jxust.grade.service.BasicDataService;
import com.jxust.grade.service.LogService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final BasicDataService service; private final LogService logs; private final AuthService auth;
    public CourseController(BasicDataService service,LogService logs,AuthService auth){this.service=service;this.logs=logs;this.auth=auth;}
    @GetMapping public Result<Map<String,Object>> list(@RequestParam(required=false) String keyword,@RequestParam(required=false) String courseType,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="10") int size){return Result.ok(service.coursePage(keyword,courseType,page,Math.min(size,100)));}
    @PostMapping public Result<Void> create(@RequestBody Map<String,Object> data){service.saveCourse(data);logs.write(((Number)auth.current().get("userId")).longValue(),"新增课程","课程管理",String.valueOf(data.get("name")));return Result.ok("课程新增成功",null);}
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id,@RequestBody Map<String,Object> data){data.put("id",id);service.saveCourse(data);logs.write(((Number)auth.current().get("userId")).longValue(),"修改课程","课程管理",String.valueOf(data.get("name")));return Result.ok("课程信息已保存",null);}
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id){service.deleteCourse(id);logs.write(((Number)auth.current().get("userId")).longValue(),"删除课程","课程管理","课程ID="+id);return Result.ok("课程已删除",null);}
}
