package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.mapper.OrganizationMapper;
import com.jxust.grade.service.LogService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MetaController {
    private final OrganizationMapper organization; private final LogService logs;
    public MetaController(OrganizationMapper organization,LogService logs){this.organization=organization;this.logs=logs;}
    @GetMapping("/meta/options") public Result<Map<String,Object>> options(){return Result.ok(Map.of("colleges",organization.colleges(),"majors",organization.majors(),"classes",organization.classes(),"semesters",organization.semesters()));}
    @GetMapping("/logs") public Result<Map<String,Object>> logs(@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="10") int size){return Result.ok(logs.page(page,Math.min(size,100)));}
}
