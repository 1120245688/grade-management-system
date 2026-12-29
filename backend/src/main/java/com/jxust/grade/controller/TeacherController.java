package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.service.BasicDataService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {
    private final BasicDataService service;
    public TeacherController(BasicDataService service){this.service=service;}
    @GetMapping public Result<Map<String,Object>> list(@RequestParam(required=false) String keyword,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="10") int size){return Result.ok(service.teacherPage(keyword,page,Math.min(size,100)));}
}
