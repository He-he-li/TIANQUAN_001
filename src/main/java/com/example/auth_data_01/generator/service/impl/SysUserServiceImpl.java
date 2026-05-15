package com.example.auth_data_01.generator.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.auth_data_01.generator.domain.SysUser;
import com.example.auth_data_01.generator.service.SysUserService;
import com.example.auth_data_01.generator.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

/**
* @author lhh
* @description 针对表【sys_user(系统用户表)】的数据库操作Service实现
* @createDate 2026-05-14 14:10:35
*/
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser>
    implements SysUserService{

}




