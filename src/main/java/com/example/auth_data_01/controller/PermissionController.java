package com.example.auth_data_01.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.auth_data_01.annotation.PreAuthorize;
import com.example.auth_data_01.annotation.RequireAdminType;
import com.example.auth_data_01.common.Result;
import com.example.auth_data_01.config.TenantContext;
import com.example.auth_data_01.constant.PermissionConstant;
import com.example.auth_data_01.dto.PermissionTreeNode;
import com.example.auth_data_01.generator.domain.SysOperLog;
import com.example.auth_data_01.generator.domain.SysPermission;
import com.example.auth_data_01.generator.domain.SysUser;
import com.example.auth_data_01.generator.service.SysOperLogService;
import com.example.auth_data_01.generator.service.SysPermissionService;
import com.example.auth_data_01.generator.service.SysUserService;
import com.example.auth_data_01.util.TreeUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/permission")
@RequiredArgsConstructor
public class PermissionController {

    private final SysPermissionService permissionService;
    private final SysUserService userService;
    private final SysOperLogService operLogService;

    @GetMapping("/tree")
    @PreAuthorize(PermissionConstant.Permission.LIST)
    public Result<List<PermissionTreeNode>> tree() {
        List<SysPermission> permissions = permissionService.list();
        List<PermissionTreeNode> nodes = permissions.stream()
                .map(perm -> {
                    PermissionTreeNode node = new PermissionTreeNode();
                    BeanUtils.copyProperties(perm, node);
                    return node;
                })
                .sorted(Comparator.comparing(PermissionTreeNode::getPermissionId))
                .collect(Collectors.toList());
        return Result.success(TreeUtil.buildTree(nodes));
    }

    @PostMapping("/add")
    @PreAuthorize(PermissionConstant.Permission.ADD)
    @RequireAdminType(2)
    public Result<Void> add(@RequestBody SysPermission permission) {
        Long tenantId = TenantContext.getTenantId();

        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getPermissionCode, permission.getPermissionCode())
                .eq(SysPermission::getTenantId, tenantId);
        long count = permissionService.count(wrapper);

        if (count > 0) {
            return Result.error("权限标识已存在：" + permission.getPermissionCode());
        }

        permission.setTenantId(tenantId);
        permissionService.save(permission);
        saveOperLog("新增权限", "新增");
        return Result.success();
    }

    @PostMapping("/edit")
    @PreAuthorize(PermissionConstant.Permission.EDIT)
    @RequireAdminType(2)
    public Result<Void> edit(@RequestBody SysPermission permission) {
        Long tenantId = TenantContext.getTenantId();

        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getPermissionId, permission.getPermissionId())
                .eq(SysPermission::getTenantId, tenantId);
        SysPermission existPerm = permissionService.getOne(wrapper);

        if (existPerm == null) {
            return Result.error("权限不存在或无权限操作");
        }

        permission.setTenantId(tenantId);
        permissionService.updateById(permission);
        saveOperLog("编辑权限", "修改");
        return Result.success();
    }

    @PostMapping("/remove")
    @PreAuthorize(PermissionConstant.Permission.REMOVE)
    @RequireAdminType(2)
    public Result<Void> remove(@RequestParam Long permissionId) {
        Long tenantId = TenantContext.getTenantId();

        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getPermissionId, permissionId)
                .eq(SysPermission::getTenantId, tenantId);
        SysPermission existPerm = permissionService.getOne(wrapper);

        if (existPerm == null) {
            return Result.error("权限不存在或无权限操作");
        }

        permissionService.removeById(permissionId);
        saveOperLog("删除权限", "删除");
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