package com.example.auth_data_01.generator.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.auth_data_01.generator.domain.SysTenant;
import com.example.auth_data_01.generator.service.SysTenantService;
import com.example.auth_data_01.generator.mapper.SysTenantMapper;
import org.springframework.stereotype.Service;

/**
* @author lhh
* @description 针对表【sys_tenant(租户信息表)】的数据库操作Service实现
* @createDate 2026-05-14 14:10:35
*/
@Service
public class SysTenantServiceImpl extends ServiceImpl<SysTenantMapper, SysTenant>
    implements SysTenantService{

}




