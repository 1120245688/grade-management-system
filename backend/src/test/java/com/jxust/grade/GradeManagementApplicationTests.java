package com.jxust.grade;

import com.jxust.grade.mapper.GradeMapper;
import com.jxust.grade.mapper.StatsMapper;
import com.jxust.grade.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class GradeManagementApplicationTests {
    @Autowired StatsMapper statsMapper;
    @Autowired SysUserMapper userMapper;
    @Autowired GradeMapper gradeMapper;
    @Test void contextAndTestDataLoad() {
        assertNotNull(userMapper.findByUsername("admin"));
        assertEquals(960, ((Number)statsMapper.overview().get("studentCount")).longValue());
        assertEquals(6840, ((Number)statsMapper.overview().get("gradeCount")).longValue());
    }
    @Test void coreWorkflowDataExists() {
        assertEquals("DRAFT", gradeMapper.statuses(1L).get(0));
        assertEquals("SUBMITTED", gradeMapper.statuses(2L).get(0));
        assertEquals("APPROVED", gradeMapper.statuses(3L).get(0));
        assertEquals(0, gradeMapper.incomplete(1L));
    }
}
