package com.example.auth_data_01.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.auth_data_01.annotation.PreAuthorize;
import com.example.auth_data_01.annotation.RequireAdminType;
import com.example.auth_data_01.common.Result;
import com.example.auth_data_01.config.TenantContext;
import com.example.auth_data_01.constant.PermissionConstant;
import com.example.auth_data_01.dto.OrgTreeNode;
import com.example.auth_data_01.generator.domain.SysOperLog;
import com.example.auth_data_01.generator.domain.SysOrg;
import com.example.auth_data_01.generator.domain.SysUser;
import com.example.auth_data_01.generator.service.SysOperLogService;
import com.example.auth_data_01.generator.service.SysOrgService;
import com.example.auth_data_01.generator.service.SysUserService;
import com.example.auth_data_01.util.TreeUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/org")
@RequiredArgsConstructor
public class OrgController {

    private final SysOrgService orgService;
    private final SysUserService userService;
    private final SysOperLogService operLogService;

    @GetMapping("/tree")
    @PreAuthorize(PermissionConstant.Org.LIST)
    public Result<List<OrgTreeNode>> tree() {
        List<SysOrg> orgs = orgService.list();
        List<OrgTreeNode> nodes = orgs.stream().map(org -> {
            OrgTreeNode node = new OrgTreeNode();
            BeanUtils.copyProperties(org, node);
            return node;
        }).collect(Collectors.toList());
        return Result.success(TreeUtil.buildTree(nodes));
    }

    @PostMapping("/add")
    @PreAuthorize(PermissionConstant.Org.ADD)
    @RequireAdminType(1)
    public Result<Void> add(@RequestBody SysOrg org) {
        Long tenantId = TenantContext.getTenantId();

        if (org.getParentId() == null || org.getParentId() == 0) {
            org.setAncestors("0");
        } else {
            LambdaQueryWrapper<SysOrg> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysOrg::getOrgId, org.getParentId())
                   .eq(SysOrg::getTenantId, tenantId);
            SysOrg parent = orgService.getOne(wrapper);

            if (parent != null) {
                org.setAncestors(parent.getAncestors() + "," + parent.getOrgId());
            } else {
                return Result.error("父组织不存在");
            }
        }

        org.setTenantId(tenantId);
        orgService.save(org);
        saveOperLog("新增组织", "新增");
        return Result.success();
    }

    @PostMapping("/edit")
    @PreAuthorize(PermissionConstant.Org.EDIT)
    @RequireAdminType(1)
    public Result<Void> edit(@RequestBody SysOrg org) {
        Long tenantId = TenantContext.getTenantId();

        LambdaQueryWrapper<SysOrg> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysOrg::getOrgId, org.getOrgId())
               .eq(SysOrg::getTenantId, tenantId);
        SysOrg existOrg = orgService.getOne(wrapper);

        if (existOrg == null) {
            return Result.error("组织不存在或无权限操作");
        }

        if (org.getParentId() != null && org.getParentId() != 0) {
            LambdaQueryWrapper<SysOrg> parentWrapper = new LambdaQueryWrapper<>();
            parentWrapper.eq(SysOrg::getOrgId, org.getParentId())
                        .eq(SysOrg::getTenantId, tenantId);
            SysOrg parent = orgService.getOne(parentWrapper);

            if (parent != null) {
                org.setAncestors(parent.getAncestors() + "," + parent.getOrgId());
            }
        } else {
            org.setAncestors("0");
        }

        org.setTenantId(tenantId);
        orgService.updateById(org);
        saveOperLog("编辑组织", "修改");
        return Result.success();
    }

    @PostMapping("/remove")
    @PreAuthorize(PermissionConstant.Org.REMOVE)
    @RequireAdminType(1)
    public Result<Void> remove(@RequestParam Long orgId) {
        Long tenantId = TenantContext.getTenantId();

        LambdaQueryWrapper<SysOrg> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysOrg::getOrgId, orgId)
               .eq(SysOrg::getTenantId, tenantId);
        SysOrg existOrg = orgService.getOne(wrapper);

        if (existOrg == null) {
            return Result.error("组织不存在或无权限操作");
        }

        orgService.removeById(orgId);
        saveOperLog("删除组织", "删除");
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