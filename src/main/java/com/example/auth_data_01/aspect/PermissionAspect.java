package com.example.auth_data_01.aspect;

import com.example.auth_data_01.annotation.PreAuthorize;
import com.example.auth_data_01.common.Result;
import com.example.auth_data_01.common.ResultCode;
import com.example.auth_data_01.config.TenantContext;
import com.example.auth_data_01.generator.domain.SysPermission;
import com.example.auth_data_01.generator.domain.SysRolePermission;
import com.example.auth_data_01.generator.domain.SysUser;
import com.example.auth_data_01.generator.domain.SysUserRole;
import com.example.auth_data_01.generator.service.SysPermissionService;
import com.example.auth_data_01.generator.service.SysRolePermissionService;
import com.example.auth_data_01.generator.service.SysUserRoleService;
import com.example.auth_data_01.generator.service.SysUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class PermissionAspect {
    
    private final SysUserService userService;
    private final SysUserRoleService userRoleService;
    private final SysRolePermissionService rolePermissionService;
    private final SysPermissionService permissionService;
    
    @Around("@annotation(preAuthorize)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, PreAuthorize preAuthorize) throws Throwable {
        String requiredPermission = preAuthorize.value();
        
        log.info("【权限检查】开始检查权限: {}", requiredPermission);
        
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            log.warn("【权限检查】未登录");
            return Result.error(ResultCode.UNAUTHORIZED, "未登录");
        }
        
        Long userId = (Long) authentication.getPrincipal();
        Long tenantId = TenantContext.getTenantId();
        
        log.info("【权限检查】用户ID: {}, 租户ID: {}", userId, tenantId);
        
        LambdaQueryWrapper<SysUserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(SysUserRole::getUserId, userId)
                 .eq(SysUserRole::getTenantId, tenantId);
        List<SysUserRole> userRoles = userRoleService.list(urWrapper);
        
        if (userRoles.isEmpty()) {
            log.warn("【权限检查】用户没有角色，拒绝访问");
            return Result.error(ResultCode.FORBIDDEN, ResultCode.MSG_FORBIDDEN);
        }
        
        log.info("【权限检查】用户角色数量: {}", userRoles.size());
        
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).toList();
        
        LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
        rpWrapper.in(SysRolePermission::getRoleId, roleIds)
                 .eq(SysRolePermission::getTenantId, tenantId);
        List<SysRolePermission> rolePermissions = rolePermissionService.list(rpWrapper);
        
        if (rolePermissions.isEmpty()) {
            log.warn("【权限检查】角色没有权限，拒绝访问");
            return Result.error(ResultCode.FORBIDDEN, ResultCode.MSG_FORBIDDEN);
        }
        
        log.info("【权限检查】角色权限数量: {}", rolePermissions.size());
        
        List<Long> permissionIds = rolePermissions.stream().map(SysRolePermission::getPermissionId).toList();
        
        LambdaQueryWrapper<SysPermission> permWrapper = new LambdaQueryWrapper<>();
        permWrapper.in(SysPermission::getPermissionId, permissionIds)
                   .eq(SysPermission::getTenantId, tenantId);
        List<SysPermission> permissions = permissionService.list(permWrapper);
        
        log.info("【权限检查】查询到的权限列表: {}", 
                permissions.stream().map(SysPermission::getPermissionCode).toList());
        
        boolean hasPermission = permissions.stream()
                .anyMatch(p -> requiredPermission.equals(p.getPermissionCode()));
        
        if (!hasPermission) {
            log.warn("【权限检查】权限不足，需要: {}, 实际拥有: {}", requiredPermission,
                    permissions.stream().map(SysPermission::getPermissionCode).toList());
            return Result.error(ResultCode.FORBIDDEN, ResultCode.MSG_FORBIDDEN);
        }
        
        log.info("【权限检查】权限检查通过");
        return joinPoint.proceed();
    }
}