package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.mapper.GradeMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import com.jxust.grade.model.BatchGradeRequest;
import com.jxust.grade.model.GradeInput;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Service
public class GradeService {
    private final GradeMapper grades; private final TeachingClassMapper classes;
    public GradeService(GradeMapper grades,TeachingClassMapper classes){this.grades=grades;this.classes=classes;}
    public Map<String,Object> page(Long studentId,Long teacherId,String status,Long semesterId,String keyword,int page,int size){
        return Map.of("records",grades.findPage(studentId,teacherId,status,semesterId,keyword,size,(page-1)*size),"total",grades.count(studentId,teacherId,status,semesterId,keyword),"page",page,"size",size);
    }
    public List<Map<String,Object>> classGrades(Long classId,Long teacherId){if(teacherId!=null)requireTeacher(classId,teacherId);return grades.findClassGrades(classId);}
    @Transactional
    public void saveBatch(BatchGradeRequest request,Long teacherId){
        requireTeacher(request.teachingClassId(),teacherId); requireEditable(request.teachingClassId());
        for(GradeInput g:request.grades()){
            BigDecimal total=g.usualScore().multiply(new BigDecimal("0.20")).add(g.midtermScore().multiply(new BigDecimal("0.20"))).add(g.finalScore().multiply(new BigDecimal("0.60"))).setScale(1,RoundingMode.HALF_UP);
            grades.update(g.id(),g.usualScore(),g.midtermScore(),g.finalScore(),total,g.remark());
        }
    }
    @Transactional
    public void submit(Long classId,Long teacherId){
        requireTeacher(classId,teacherId); requireEditable(classId);
        if(grades.incomplete(classId)>0) throw new BusinessException("仍有学生成绩未填写完整，不能提交");
        grades.updateStatusByClass(classId,"SUBMITTED");
    }
    @Transactional
    public void audit(Long classId,boolean approve){
        if(!grades.statuses(classId).equals(List.of("SUBMITTED"))) throw new BusinessException("仅待审核状态的成绩可以执行审核");
        grades.updateStatusByClass(classId,approve?"APPROVED":"REJECTED");
    }
    @Transactional
    public void publish(Long classId){
        if(!grades.statuses(classId).equals(List.of("APPROVED"))) throw new BusinessException("请先审核通过，再发布成绩");
        grades.updateStatusByClass(classId,"PUBLISHED");
    }
    private void requireTeacher(Long classId,Long teacherId){
        Map<String,Object> tc=classes.findById(classId); if(tc==null) throw new BusinessException("教学班不存在");
        Long owner=((Number)tc.get("teacherId")).longValue(); if(!owner.equals(teacherId)) throw new BusinessException("不能操作其他教师的教学班");
    }
    private void requireEditable(Long classId){
        List<String> states=grades.statuses(classId);
        if(states.isEmpty() || !(states.equals(List.of("DRAFT"))||states.equals(List.of("REJECTED")))) throw new BusinessException("当前状态不可修改，请使用草稿或审核退回的教学班");
    }
}
