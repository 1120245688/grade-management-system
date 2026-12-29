package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.mapper.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BasicDataService {
    private final StudentMapper students; private final TeacherMapper teachers; private final CourseMapper courses;
    private final TeachingClassMapper classes; private final SysUserMapper users; private final PasswordEncoder encoder;
    public BasicDataService(StudentMapper students,TeacherMapper teachers,CourseMapper courses,TeachingClassMapper classes,SysUserMapper users,PasswordEncoder encoder) {
        this.students=students; this.teachers=teachers; this.courses=courses; this.classes=classes; this.users=users; this.encoder=encoder;
    }
    public Map<String,Object> studentPage(String keyword,Long classId,Integer status,int page,int size) {
        return page(students.findPage(keyword,classId,status,size,(page-1)*size),students.count(keyword,classId,status),page,size);
    }
    public Map<String,Object> teacherPage(String keyword,int page,int size) { return page(teachers.findPage(keyword,size,(page-1)*size),teachers.count(keyword),page,size); }
    public Map<String,Object> coursePage(String keyword,String type,int page,int size) { return page(courses.findPage(keyword,type,size,(page-1)*size),courses.count(keyword,type),page,size); }
    public Map<String,Object> classPage(Long teacherId,Long semesterId,String keyword,int page,int size) { return page(classes.findPage(teacherId,semesterId,keyword,size,(page-1)*size),classes.count(teacherId,semesterId,keyword),page,size); }
    @Transactional
    public void createStudent(Map<String,Object> data) {
        if(users.findByUsername((String)data.get("studentNo"))!=null) throw new BusinessException("学号已存在");
        Map<String,Object> user=new HashMap<>(); user.put("username",data.get("studentNo")); user.put("password",encoder.encode("123456"));
        user.put("realName",data.get("realName")); user.put("role","STUDENT"); user.put("phone",data.get("phone")); user.put("email","");
        users.insert(user); data.put("userId",user.get("id")); students.insert(data);
    }
    @Transactional
    public void updateStudent(Map<String,Object> data) { students.update(data); students.updateUser(data); }
    @Transactional
    public void deleteStudent(Long id) { Long userId=students.findUserId(id); if(userId==null) throw new BusinessException("学生不存在"); users.delete(userId); }
    public void saveCourse(Map<String,Object> data) { if(data.get("id")==null) courses.insert(data); else courses.update(data); }
    public void deleteCourse(Long id) { if(courses.usage(id)>0) throw new BusinessException("该课程已有教学班，不能删除"); courses.delete(id); }
    public void createClass(Map<String,Object> data) { classes.insert(data); }
    private Map<String,Object> page(List<Map<String,Object>> records,long total,int page,int size) {
        Map<String,Object> result=new HashMap<>(); result.put("records",records); result.put("total",total); result.put("page",page); result.put("size",size); return result;
    }
}
