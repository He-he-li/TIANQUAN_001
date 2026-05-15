package com.example.auth_data_01.generator.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.auth_data_01.generator.domain.SysOperLog;
import com.example.auth_data_01.generator.service.SysOperLogService;
import com.example.auth_data_01.generator.mapper.SysOperLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SysOperLogServiceImpl extends ServiceImpl<SysOperLogMapper, SysOperLog>
    implements SysOperLogService{

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean save(SysOperLog entity) {
        int result = baseMapper.insert(entity);
        return result > 0;
    }

}




