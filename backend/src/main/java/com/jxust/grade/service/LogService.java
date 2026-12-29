package com.jxust.grade.service;

import com.jxust.grade.mapper.OperationLogMapper;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class LogService {
    private final OperationLogMapper logs;
    public LogService(OperationLogMapper logs){this.logs=logs;}
    public void write(Long userId,String action,String target,String detail){logs.insert(userId,action,target,detail,"127.0.0.1");}
    public Map<String,Object> page(int page,int size){return Map.of("records",logs.findPage(size,(page-1)*size),"total",logs.count(),"page",page,"size",size);}
}
