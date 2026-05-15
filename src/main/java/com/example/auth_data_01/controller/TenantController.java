package com.example.auth_data_01.controller;

import cn.hutool.core.util.IdUtil;
import com.example.auth_data_01.annotation.PreAuthorize;
import com.example.auth_data_01.annotation.RequireAdminType;
import com.example.auth_data_01.common.PageResult;
import com.example.auth_data_01.common.Result;
import com.example.auth_data_01.config.TenantContext;
import com.example.auth_data_01.constant.PermissionConstant;
import com.example.auth_data_01.generator.domain.*;
import com.example.auth_data_01.generator.service.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping("/api/tenant")
@RequiredArgsConstructor
public class TenantController {

    private final SysTenantService tenantService;
    private final SysUserService userService;
    private final SysRoleService roleService;
    private final SysOrgService orgService;
    private final SysPermissionService permissionService;
    private final SysUserRoleService userRoleService;
    private final SysOperLogService operLogService;

    @GetMapping("/list")
    @PreAuthorize(PermissionConstant.Tenant.LIST)
    public Result<PageResult<SysTenant>> list(
            @RequestParam(required = false) String tenantName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Integer adminType = getCurrentAdminType();

        try {
            if (adminType != null && adminType == 0) {
                TenantContext.setIgnoreTenant(true);
            }

            LambdaQueryWrapper<SysTenant> wrapper = new LambdaQueryWrapper<>();
            
            if (adminType == null || adminType != 0) {
                wrapper.gt(SysTenant::getTenantId, 0L);
            }
            
            if (tenantName != null && !tenantName.isEmpty()) {
                wrapper.like(SysTenant::getTenantName, tenantName);
            }
            if (status != null) {
                wrapper.eq(SysTenant::getStatus, status);
            }
            wrapper.orderByDesc(SysTenant::getCreateTime);

            Page<SysTenant> page = new Page<>(pageNum, pageSize);
            Page<SysTenant> result = tenantService.page(page, wrapper);

            return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping("/add")
    @PreAuthorize(PermissionConstant.Tenant.ADD)
    @RequireAdminType(0)
    public Result<Void> add(@RequestBody SysTenant tenant) {
        Long tenantId = IdUtil.getSnowflakeNextId();
        tenant.setTenantId(tenantId);
        tenantService.save(tenant);
         
        SysOrg defaultOrg = new SysOrg();
        defaultOrg.setTenantId(tenantId);
        defaultOrg.setParentId(0L);
        defaultOrg.setAncestors("0");
        defaultOrg.setOrgName("默认组织");
        orgService.save(defaultOrg);
        
        SysRole superAdminRole = new SysRole();
        superAdminRole.setTenantId(tenantId);
        superAdminRole.setRoleName("超级管理员");
        superAdminRole.setRoleKey("super_admin");
        superAdminRole.setDataScope(1);
        superAdminRole.setAdminType(0);
        superAdminRole.setRoleSort(0);
        roleService.save(superAdminRole);
        
        SysRole adminRole = new SysRole();
        adminRole.setTenantId(tenantId);
        adminRole.setRoleName("系统管理员");
        adminRole.setRoleKey("system_admin");
        adminRole.setDataScope(1);
        adminRole.setAdminType(1);
        adminRole.setRoleSort(1);
        roleService.save(adminRole);
        
        SysRole securityRole = new SysRole();
        securityRole.setTenantId(tenantId);
        securityRole.setRoleName("安全保密员");
        securityRole.setRoleKey("security_officer");
        securityRole.setDataScope(1);
        securityRole.setAdminType(2);
        securityRole.setRoleSort(2);
        roleService.save(securityRole);
        
        SysRole auditorRole = new SysRole();
        auditorRole.setTenantId(tenantId);
        auditorRole.setRoleName("安全审计员");
        auditorRole.setRoleKey("auditor");
        auditorRole.setDataScope(1);
        auditorRole.setAdminType(3);
        auditorRole.setRoleSort(3);
        roleService.save(auditorRole);
        
        saveOperLog("新增租户", "新增");
        return Result.success();
    }

    @PostMapping("/edit")
    @PreAuthorize(PermissionConstant.Tenant.EDIT)
    @RequireAdminType(1)
    public Result<Void> edit(@RequestBody SysTenant tenant) {
        tenantService.updateById(tenant);
        saveOperLog("编辑租户", "修改");
        return Result.success();
    }

    @PostMapping("/changeStatus")
    @PreAuthorize(PermissionConstant.Tenant.EDIT)
    @RequireAdminType(1)
    public Result<Void> changeStatus(@RequestBody SysTenant tenant) {
        SysTenant updateTenant = new SysTenant();
        updateTenant.setTenantId(tenant.getTenantId());
        updateTenant.setStatus(tenant.getStatus());
        tenantService.updateById(updateTenant);
        saveOperLog("修改租户状态", "修改");
        return Result.success();
    }

    @PostMapping("/remove")
    @PreAuthorize(PermissionConstant.Tenant.REMOVE)
    @RequireAdminType(0)
    public Result<Void> remove(@RequestParam Long tenantId) {
        if (tenantId == 0L) {
            return Result.error("超级单位不可删除");
        }
        
        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(SysUser::getTenantId, tenantId);
        long userCount = userService.count(userWrapper);
        if (userCount > 0) {
            return Result.error("该租户下存在" + userCount + "个用户，请先删除用户");
        }
        
        LambdaQueryWrapper<SysOrg> orgWrapper = new LambdaQueryWrapper<>();
        orgWrapper.eq(SysOrg::getTenantId, tenantId);
        long orgCount = orgService.count(orgWrapper);
        if (orgCount > 0) {
            return Result.error("该租户下存在" + orgCount + "个组织，请先删除组织");
        }
        
        LambdaQueryWrapper<SysRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(SysRole::getTenantId, tenantId);
        long roleCount = roleService.count(roleWrapper);
        if (roleCount > 0) {
            return Result.error("该租户下存在" + roleCount + "个角色，请先删除角色");
        }
        
        LambdaQueryWrapper<com.example.auth_data_01.generator.domain.SysPermission> permWrapper = 
            new LambdaQueryWrapper<>();
        permWrapper.eq(com.example.auth_data_01.generator.domain.SysPermission::getTenantId, tenantId);
        long permCount = permissionService.count(permWrapper);
        if (permCount > 0) {
            return Result.error("该租户下存在" + permCount + "个权限，请先删除权限");
        }
        
        SysTenant tenant = new SysTenant();
        tenant.setTenantId(tenantId);
        tenant.setDelFlag(1);
        tenantService.updateById(tenant);
        
        saveOperLog("删除租户", "删除");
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

    private Integer getCurrentAdminType() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof Long userId)) {
            return null;
        }
        
        Long tenantId = TenantContext.getTenantId();
        
        LambdaQueryWrapper<SysUserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(SysUserRole::getUserId, userId)
                 .eq(SysUserRole::getTenantId, tenantId);
        var userRoles = userRoleService.list(urWrapper);
        
        if (userRoles.isEmpty()) {
            return null;
        }
        
        var roleIds = userRoles.stream()
            .map(SysUserRole::getRoleId)
            .toList();
        
        LambdaQueryWrapper<SysRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.in(SysRole::getRoleId, roleIds)
                   .eq(SysRole::getTenantId, tenantId);
        var roles = roleService.list(roleWrapper);
        
        return roles.stream()
                .map(SysRole::getAdminType)
                .max(Integer::compareTo)
                .orElse(null);
    }
}