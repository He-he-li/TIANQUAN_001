package com.example.auth_data_01.controller;

import com.example.auth_data_01.annotation.PreAuthorize;
import com.example.auth_data_01.annotation.RequireAdminType;
import com.example.auth_data_01.common.Result;
import com.example.auth_data_01.config.TenantContext;
import com.example.auth_data_01.constant.PermissionConstant;
import com.example.auth_data_01.generator.domain.SysOperLog;
import com.example.auth_data_01.generator.domain.SysRole;
import com.example.auth_data_01.generator.domain.SysRolePermission;
import com.example.auth_data_01.generator.domain.SysUser;
import com.example.auth_data_01.generator.domain.SysUserRole;
import com.example.auth_data_01.generator.service.SysOperLogService;
import com.example.auth_data_01.generator.service.SysRolePermissionService;
import com.example.auth_data_01.generator.service.SysRoleService;
import com.example.auth_data_01.generator.service.SysUserRoleService;
import com.example.auth_data_01.generator.service.SysUserService;
import com.example.auth_data_01.util.RedisCache;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/role")
@RequiredArgsConstructor
public class RoleController {

    private final SysRoleService roleService;
    private final SysRolePermissionService rolePermissionService;
    private final SysUserRoleService userRoleService;
    private final SysUserService userService;
    private final SysOperLogService operLogService;
    private final RedisCache redisCache;

    @GetMapping("/list")
    @PreAuthorize(PermissionConstant.Role.LIST)
    public Result<List<SysRole>> list() {
        return Result.success(roleService.list());
    }

    @PostMapping("/add")
    @PreAuthorize(PermissionConstant.Role.ADD)
    @RequireAdminType(2)
    public Result<Void> add(@RequestBody SysRole role) {
        Long tenantId = TenantContext.getTenantId();
        
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleKey, role.getRoleKey())
               .eq(SysRole::getTenantId, tenantId);
        long count = roleService.count(wrapper);
        
        if (count > 0) {
            return Result.error("角色标识已存在：" + role.getRoleKey());
        }
        
        role.setTenantId(tenantId);
        roleService.save(role);
        saveOperLog("新增角色", "新增");
        return Result.success();
    }

    @PostMapping("/edit")
    @PreAuthorize(PermissionConstant.Role.EDIT)
    @RequireAdminType(2)
    public Result<Void> edit(@RequestBody SysRole role) {
        roleService.updateById(role);
        saveOperLog("编辑角色", "修改");
        return Result.success();
    }

    @PostMapping("/assignPerm")
    @PreAuthorize(PermissionConstant.Role.EDIT)
    @RequireAdminType(2)
    public Result<Void> assignPerm(@RequestParam Long roleId, @RequestParam List<Long> permissionIds) {
        Long tenantId = TenantContext.getTenantId();
        
        LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRolePermission::getRoleId, roleId)
               .eq(SysRolePermission::getTenantId, tenantId);
        rolePermissionService.remove(wrapper);
        
        for (Long permissionId : permissionIds) {
            SysRolePermission rp = new SysRolePermission();
            rp.setRoleId(roleId);
            rp.setPermissionId(permissionId);
            rp.setTenantId(tenantId);
            rolePermissionService.save(rp);
        }
        
        LambdaQueryWrapper<SysUserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(SysUserRole::getRoleId, roleId)
                 .eq(SysUserRole::getTenantId, tenantId);
        List<SysUserRole> userRoles = userRoleService.list(urWrapper);
        
        for (SysUserRole ur : userRoles) {
            redisCache.delete("user:permissions:" + ur.getUserId());
        }
        
        saveOperLog("分配权限", "修改");
        return Result.success();
    }

    @PostMapping("/remove")
    @PreAuthorize(PermissionConstant.Role.REMOVE)
    @RequireAdminType(2)
    public Result<Void> remove(@RequestParam Long roleId) {
        Long tenantId = TenantContext.getTenantId();
        
        LambdaQueryWrapper<SysUserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(SysUserRole::getRoleId, roleId)
                 .eq(SysUserRole::getTenantId, tenantId);
        List<SysUserRole> userRoles = userRoleService.list(urWrapper);
        
        for (SysUserRole ur : userRoles) {
            redisCache.delete("user:permissions:" + ur.getUserId());
        }
        
        userRoleService.remove(urWrapper);
        
        LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
        rpWrapper.eq(SysRolePermission::getRoleId, roleId)
                 .eq(SysRolePermission::getTenantId, tenantId);
        rolePermissionService.remove(rpWrapper);
        
        roleService.removeById(roleId);
        saveOperLog("删除角色", "删除");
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