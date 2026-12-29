package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.service.BasicDataService;
import com.jxust.grade.service.LogService;
import com.jxust.grade.service.AuthService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final BasicDataService service; private final LogService logs; private final AuthService auth;
    public StudentController(BasicDataService service,LogService logs,AuthService auth){this.service=service;this.logs=logs;this.auth=auth;}
    @GetMapping public Result<Map<String,Object>> list(@RequestParam(required=false) String keyword,@RequestParam(required=false) Long classId,@RequestParam(required=false) Integer status,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="10") int size){return Result.ok(service.studentPage(keyword,classId,status,page,Math.min(size,100)));}
    @PostMapping public Result<Void> create(@RequestBody Map<String,Object> data){service.createStudent(data);logs.write(((Number)auth.current().get("userId")).longValue(),"新增学生","学生管理",String.valueOf(data.get("realName")));return Result.ok("学生新增成功",null);}
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id,@RequestBody Map<String,Object> data){data.put("id",id);service.updateStudent(data);logs.write(((Number)auth.current().get("userId")).longValue(),"修改学生","学生管理",String.valueOf(data.get("realName")));return Result.ok("学生信息已保存",null);}
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id){service.deleteStudent(id);logs.write(((Number)auth.current().get("userId")).longValue(),"删除学生","学生管理","学生ID="+id);return Result.ok("学生已删除",null);}
}
