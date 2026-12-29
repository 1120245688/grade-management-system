package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.model.LoginRequest;
import com.jxust.grade.model.PasswordRequest;
import com.jxust.grade.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth){this.auth=auth;}
    @PostMapping("/login") public Result<Map<String,Object>> login(@Valid @RequestBody LoginRequest request){return Result.ok("登录成功",auth.login(request));}
    @GetMapping("/me") public Result<Map<String,Object>> me(){return Result.ok(auth.me());}
    @PutMapping("/password") public Result<Void> password(@Valid @RequestBody PasswordRequest request){auth.changePassword(request.oldPassword(),request.newPassword());return Result.ok("密码修改成功",null);}
}
