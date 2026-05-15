package com.example.auth_data_01.aspect;

import com.example.auth_data_01.annotation.RequireAdminType;
import com.example.auth_data_01.common.Result;
import com.example.auth_data_01.common.ResultCode;
import com.example.auth_data_01.config.TenantContext;
import com.example.auth_data_01.generator.domain.SysRole;
import com.example.auth_data_01.generator.domain.SysUserRole;
import com.example.auth_data_01.generator.service.SysRoleService;
import com.example.auth_data_01.generator.service.SysUserRoleService;
import com.example.auth_data_01.util.RedisCache;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AdminTypeAspect {

    private final SysRoleService roleService;
    private final SysUserRoleService userRoleService;
    private final RedisCache redisCache;

    @Around("@annotation(requireAdminType)")
    @SuppressWarnings("unchecked")
    public Object checkAdminType(ProceedingJoinPoint joinPoint, RequireAdminType requireAdminType) throws Throwable {
        log.info("【管理员类型检查】开始检查，要求类型: {}", Arrays.toString(requireAdminType.value()));
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            log.warn("【管理员类型检查】未认证");
            return Result.error(ResultCode.UNAUTHORIZED, "未认证");
        }
        
        Long userId = (Long) authentication.getPrincipal();
        Long tenantId = TenantContext.getTenantId();
        final int[] requiredTypes = requireAdminType.value();

        log.info("【管理员类型检查】用户ID: {}, 租户ID: {}", userId, tenantId);

        String cacheKey = "user:permissions:" + userId;
        Map<String, Object> cached = (Map<String, Object>) redisCache.get(cacheKey);
        
        Integer adminType = getAdminType(userId, tenantId, cached);
        
        log.info("【管理员类型检查】用户的管理员类型: {}", adminType);
        
        if (adminType == null) {
            log.warn("【管理员类型检查】无法获取管理员类型");
            return Result.error(ResultCode.FORBIDDEN, "无法获取管理员类型");
        }
        
        if (adminType == 0) {
            log.info("【管理员类型检查】超级管理员，直接放行");
            return joinPoint.proceed();
        }

        boolean hasRequiredType = Arrays.stream(requiredTypes).anyMatch(t -> t == adminType);

        if (!hasRequiredType) {
            String typeDesc = Arrays.toString(requiredTypes);
            log.warn("【管理员类型检查】权限不足，需要类型: {}, 实际类型: {}", typeDesc, adminType);
            return Result.error(ResultCode.FORBIDDEN, "权限不足，需要管理员类型: " + typeDesc);
        }

        log.info("【管理员类型检查】检查通过");
        return joinPoint.proceed();
    }

    private Integer getAdminType(Long userId, Long tenantId, Map<String, Object> cached) {
        if (cached != null && cached.containsKey("adminType")) {
            return (Integer) cached.get("adminType");
        }
        
        LambdaQueryWrapper<SysUserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(SysUserRole::getUserId, userId)
                 .eq(SysUserRole::getTenantId, tenantId);
        List<SysUserRole> userRoles = userRoleService.list(urWrapper);
        
        if (userRoles.isEmpty()) {
            return null;
        }
        
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).toList();
        
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SysRole::getRoleId, roleIds)
               .eq(SysRole::getTenantId, tenantId);
        List<SysRole> roles = roleService.list(wrapper);
        
        return roles.stream()
                .map(SysRole::getAdminType)
                .max(Integer::compareTo)
                .orElse(null);
    }
}