package com.example.auth_data_01.controller;

import com.example.auth_data_01.annotation.PreAuthorize;
import com.example.auth_data_01.annotation.RequireAdminType;
import com.example.auth_data_01.common.PageResult;
import com.example.auth_data_01.common.Result;
import com.example.auth_data_01.config.TenantContext;
import com.example.auth_data_01.constant.PermissionConstant;
import com.example.auth_data_01.dto.UserAddRequest;
import com.example.auth_data_01.generator.domain.SysOperLog;
import com.example.auth_data_01.generator.domain.SysTenant;
import com.example.auth_data_01.generator.domain.SysUser;
import com.example.auth_data_01.generator.domain.SysUserRole;
import com.example.auth_data_01.generator.service.SysOperLogService;
import com.example.auth_data_01.generator.service.SysTenantService;
import com.example.auth_data_01.generator.service.SysUserRoleService;
import com.example.auth_data_01.generator.service.SysUserService;
import com.example.auth_data_01.util.RedisCache;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final SysUserService userService;
    private final PasswordEncoder passwordEncoder;
    private final SysUserRoleService userRoleService;
    private final SysTenantService tenantService;
    private final SysOperLogService operLogService;
    private final RedisCache redisCache;

    @GetMapping("/list")
    @PreAuthorize(PermissionConstant.User.LIST)
    public Result<PageResult<SysUser>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (orgId != null) {
            wrapper.eq(SysUser::getOrgId, orgId);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> page = new Page<>(pageNum, pageSize);
        Page<SysUser> result = userService.page(page, wrapper);

        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @PostMapping("/add")
    @PreAuthorize(PermissionConstant.User.ADD)
    @RequireAdminType({1, 0})
    public Result<Void> add(@RequestBody UserAddRequest request) {
        Long tenantId = TenantContext.getTenantId();

        SysTenant tenant = tenantService.getById(tenantId);
        if (tenant != null && tenant.getAccountCount() > 0) {
            LambdaQueryWrapper<SysUser> countWrapper = new LambdaQueryWrapper<>();
            countWrapper.eq(SysUser::getTenantId, tenantId);
            long userCount = userService.count(countWrapper);

            if (userCount >= tenant.getAccountCount()) {
                return Result.error("租户用户数已达上限（" + tenant.getAccountCount() + "）");
            }
        }

        SysUser user = new SysUser();
        user.setTenantId(tenantId);
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setOrgId(request.getOrgId());
        user.setStatus(request.getStatus());
        userService.save(user);

        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            for (Long roleId : request.getRoleIds()) {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(user.getUserId());
                ur.setRoleId(roleId);
                ur.setTenantId(tenantId);
                userRoleService.save(ur);
            }
        }
        
        saveOperLog("新增用户", "新增");
        return Result.success();
    }

    @PostMapping("/edit")
    @PreAuthorize(PermissionConstant.User.EDIT)
    @RequireAdminType(1)
    public Result<Void> edit(@RequestBody UserAddRequest request) {
        Long tenantId = TenantContext.getTenantId();

        SysUser user = new SysUser();
        user.setUserId(request.getUserId());
        user.setUsername(request.getUsername());
        user.setOrgId(request.getOrgId());
        user.setStatus(request.getStatus());
        userService.updateById(user);

        if (request.getRoleIds() != null) {
            LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUserRole::getUserId, request.getUserId());
            userRoleService.remove(wrapper);

            for (Long roleId : request.getRoleIds()) {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(request.getUserId());
                ur.setRoleId(roleId);
                ur.setTenantId(tenantId);
                userRoleService.save(ur);
            }

            redisCache.delete("user:permissions:" + request.getUserId());
        }

        saveOperLog("编辑用户", "修改");
        return Result.success();
    }

    @PostMapping("/resetPwd")
    @PreAuthorize(PermissionConstant.User.EDIT)
    @RequireAdminType(1)
    public Result<Void> resetPwd(@RequestParam Long userId, @RequestParam String password) {
        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setPassword(passwordEncoder.encode(password));
        userService.updateById(user);
        saveOperLog("重置密码", "修改");
        return Result.success();
    }

    @PostMapping("/remove")
    @PreAuthorize(PermissionConstant.User.REMOVE)
    @RequireAdminType(1)
    public Result<Void> remove(@RequestParam Long userId) {
        LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserRole::getUserId, userId);
        userRoleService.remove(wrapper);

        userService.removeById(userId);
        saveOperLog("删除用户", "删除");
        return Result.success();
    }
    
    private void saveOperLog(String operContent, String operType) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = null;
            String username = null;
            Long tenantId = TenantContext.getTenantId();
            
            if (principal instanceof Long) {
                userId = (Long) principal;
                SysUser user = userService.getById(userId);
                if (user != null) {
                    username = user.getUsername();
                }
            }
            
            SysOperLog operLog = new SysOperLog();
            operLog.setOperType(operType);
            operLog.setOperContent(operContent);
            operLog.setUserId(userId);
            operLog.setUsername(username);
            operLog.setTenantId(tenantId);
            operLog.setTraceId(UUID.randomUUID().toString());
            operLog.setOperTime(new Date());
            
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                operLog.setIpaddr(request.getRemoteAddr());
            }
            
            operLogService.save(operLog);
        } catch (Exception e) {
            // 日志保存失败不影响主业务
        }
    }
}