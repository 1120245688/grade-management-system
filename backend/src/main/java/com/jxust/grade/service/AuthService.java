package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.mapper.OperationLogMapper;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.SysUserMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.model.LoginRequest;
import com.jxust.grade.model.SysUser;
import com.jxust.grade.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {
    private final SysUserMapper users; private final StudentMapper students; private final TeacherMapper teachers;
    private final PasswordEncoder encoder; private final JwtService jwt; private final OperationLogMapper logs;
    public AuthService(SysUserMapper users,StudentMapper students,TeacherMapper teachers,PasswordEncoder encoder,JwtService jwt,OperationLogMapper logs) {
        this.users=users; this.students=students; this.teachers=teachers; this.encoder=encoder; this.jwt=jwt; this.logs=logs;
    }
    public Map<String,Object> login(LoginRequest request) {
        SysUser user=users.findByUsername(request.username());
        if(user==null || !encoder.matches(request.password(),user.getPassword())) throw new BusinessException("账号或密码错误");
        if(user.getStatus()==null || user.getStatus()!=1) throw new BusinessException("该账号已停用，请联系管理员");
        Map<String,Object> result=new HashMap<>(); result.put("token",jwt.createToken(user)); result.put("user",userInfo(user));
        logs.insert(user.getId(),"登录系统","认证中心","账号登录成功","127.0.0.1"); return result;
    }
    public Map<String,Object> me() { return userInfo(currentEntity()); }
    public void changePassword(String oldPassword,String newPassword) {
        SysUser user=currentEntity();
        if(!encoder.matches(oldPassword,user.getPassword())) throw new BusinessException("原密码不正确");
        users.updatePassword(user.getId(),encoder.encode(newPassword));
        logs.insert(user.getId(),"修改密码","个人中心","更新本人登录密码","127.0.0.1");
    }
    public SysUser currentEntity() {
        Claims claims=(Claims)SecurityContextHolder.getContext().getAuthentication().getDetails();
        SysUser user=users.findById(((Number)claims.get("uid")).longValue());
        if(user==null) throw new BusinessException("用户不存在"); return user;
    }
    public Map<String,Object> current() { return userInfo(currentEntity()); }
    private Map<String,Object> userInfo(SysUser user) {
        Map<String,Object> map=new HashMap<>(); map.put("id",user.getId()); map.put("userId",user.getId()); map.put("username",user.getUsername());
        map.put("realName",user.getRealName()); map.put("role",user.getRole()); map.put("phone",user.getPhone()); map.put("email",user.getEmail());
        if("TEACHER".equals(user.getRole())) { Map<String,Object> p=teachers.findByUserId(user.getId()); if(p!=null) map.putAll(p); }
        if("STUDENT".equals(user.getRole())) { Map<String,Object> p=students.findByUserId(user.getId()); if(p!=null) map.putAll(p); }
        return map;
    }
}
