package com.jxust.grade.service;

import com.jxust.grade.mapper.StatsMapper;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class StatsService {
    private final StatsMapper stats;
    public StatsService(StatsMapper stats){this.stats=stats;}
    public Map<String,Object> overview(){
        Map<String,Object> data=new HashMap<>(stats.overview()); data.putAll(stats.scoreSummary());
        data.put("distribution",stats.distribution()); data.put("trend",stats.semesterTrend()); return data;
    }
    public Map<String,Object> analysis(){
        return Map.of("summary",stats.scoreSummary(),"distribution",stats.distribution(),"courses",stats.courseAverages(),"failRanking",stats.failRanking(),"trend",stats.semesterTrend());
    }
}
