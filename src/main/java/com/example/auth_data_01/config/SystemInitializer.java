package com.example.auth_data_01.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.auth_data_01.generator.domain.*;
import com.example.auth_data_01.generator.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SystemInitializer implements CommandLineRunner {

    private final SysTenantService tenantService;
    private final SysUserService userService;
    private final SysRoleService roleService;
    private final SysOrgService orgService;
    private final SysUserRoleService userRoleService;
    private final SysPermissionService permissionService;
    private final SysRolePermissionService rolePermissionService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("开始系统初始化...");

        try {
            initSuperTenant();
            initNormalTenant();
            initSecondTenant();
            log.info("系统初始化完成！");
        } finally {
            TenantContext.clear();
        }
        
        log.info("========================================");
        log.info("测试账号信息：");
        log.info("【超级管理员】租户ID: 0, 用户名: superAdmin, 密码: 123456");
        log.info("【普通管理员】租户ID: 1, 用户名: admin, 密码: 123456");
        log.info("【技术部用户】租户ID: 1, 用户名: techUser, 密码: 123456");
        log.info("【第二租户管理员】租户ID: 2, 用户名: tenant2Admin, 密码: 123456");
        log.info("========================================");
    }

    private void initSuperTenant() {
        TenantContext.setTenantId(0L);
        log.info("【超级租户】设置 TenantContext.tenantId = {}", TenantContext.getTenantId());

        LambdaQueryWrapper<SysTenant> tenantWrapper = new LambdaQueryWrapper<>();
        tenantWrapper.eq(SysTenant::getTenantId, 0L);
        if (tenantService.count(tenantWrapper) == 0) {
            SysTenant tenant = new SysTenant();
            tenant.setTenantId(0L);
            tenant.setTenantName("系统维护单位");
            tenant.setStatus(0);
            tenant.setAccountCount(-1);
            tenant.setQuotaCpu(-1);
            tenant.setQuotaMemory(-1);
            tenant.setQuotaStorage(-1L);
            tenantService.save(tenant);
            log.info("✓ 创建超级单位（tenant_id=0）");
        }

        LambdaQueryWrapper<SysOrg> orgWrapper = new LambdaQueryWrapper<>();
        orgWrapper.eq(SysOrg::getTenantId, 0L);
        if (orgService.count(orgWrapper) == 0) {
            SysOrg org = new SysOrg();
            org.setTenantId(0L);
            org.setParentId(0L);
            org.setAncestors("0");
            org.setOrgName("超级管理组织");
            orgService.save(org);
            log.info("✓ 创建超级单位默认组织");
        }

        LambdaQueryWrapper<SysPermission> permWrapper = new LambdaQueryWrapper<>();
        permWrapper.eq(SysPermission::getTenantId, 0L);
        if (permissionService.count(permWrapper) == 0) {
            String[][] permissions = {
                    {"系统管理", "system", "M", "", "0"},
                    {"租户管理", "system:tenant", "M", "/system/tenant", "system"},
                    {"租户查询", "system:tenant:list", "A", "", "system:tenant"},
                    {"租户新增", "system:tenant:add", "A", "", "system:tenant"},
                    {"租户修改", "system:tenant:edit", "A", "", "system:tenant"},
                    {"租户删除", "system:tenant:remove", "A", "", "system:tenant"},
                    {"用户管理", "system:user", "M", "/system/user", "system"},
                    {"用户查询", "system:user:list", "A", "", "system:user"},
                    {"用户新增", "system:user:add", "A", "", "system:user"},
                    {"用户修改", "system:user:edit", "A", "", "system:user"},
                    {"用户删除", "system:user:remove", "A", "", "system:user"},
                    {"角色管理", "system:role", "M", "/system/role", "system"},
                    {"角色查询", "system:role:list", "A", "", "system:role"},
                    {"角色新增", "system:role:add", "A", "", "system:role"},
                    {"角色修改", "system:role:edit", "A", "", "system:role"},
                    {"角色删除", "system:role:remove", "A", "", "system:role"},
                    {"权限管理", "system:permission", "M", "/system/permission", "system"},
                    {"权限查询", "system:permission:list", "A", "", "system:permission"},
                    {"权限新增", "system:permission:add", "A", "", "system:permission"},
                    {"权限修改", "system:permission:edit", "A", "", "system:permission"},
                    {"权限删除", "system:permission:remove", "A", "", "system:permission"},
                    {"组织管理", "system:org", "M", "/system/org", "system"},
                    {"组织查询", "system:org:list", "A", "", "system:org"},
                    {"组织新增", "system:org:add", "A", "", "system:org"},
                    {"组织修改", "system:org:edit", "A", "", "system:org"},
                    {"组织删除", "system:org:remove", "A", "", "system:org"}
            };

            java.util.Map<String, Long> codeToIdMap = new java.util.HashMap<>();
            
            for (String[] perm : permissions) {
                SysPermission permission = new SysPermission();
                permission.setTenantId(0L);
                permission.setPermissionName(perm[0]);
                permission.setPermissionCode(perm[1]);
                permission.setType(perm[2]);
                permission.setComponent(perm[3]);
                
                String parentCode = perm[4];
                if ("0".equals(parentCode)) {
                    permission.setParentId(0L);
                } else {
                    Long parentId = codeToIdMap.get(parentCode);
                    permission.setParentId(parentId != null ? parentId : 0L);
                }
                
                permissionService.save(permission);
                codeToIdMap.put(perm[1], permission.getPermissionId());
            }

            log.info("✓ 创建超级单位基础权限（26个）");
        }

        LambdaQueryWrapper<SysRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(SysRole::getTenantId, 0L);
        if (roleService.count(roleWrapper) == 0) {
            SysRole superAdminRole = new SysRole();
            superAdminRole.setTenantId(0L);
            superAdminRole.setRoleName("超级管理员");
            superAdminRole.setRoleKey("super_admin");
            superAdminRole.setDataScope(1);
            superAdminRole.setAdminType(0);
            superAdminRole.setRoleSort(0);
            roleService.save(superAdminRole);

            SysRole adminRole = new SysRole();
            adminRole.setTenantId(0L);
            adminRole.setRoleName("系统管理员");
            adminRole.setRoleKey("system_admin");
            adminRole.setDataScope(1);
            adminRole.setAdminType(1);
            adminRole.setRoleSort(1);
            roleService.save(adminRole);

            SysRole securityRole = new SysRole();
            securityRole.setTenantId(0L);
            securityRole.setRoleName("安全保密员");
            securityRole.setRoleKey("security_officer");
            securityRole.setDataScope(1);
            securityRole.setAdminType(2);
            securityRole.setRoleSort(2);
            roleService.save(securityRole);

            SysRole auditorRole = new SysRole();
            auditorRole.setTenantId(0L);
            auditorRole.setRoleName("安全审计员");
            auditorRole.setRoleKey("auditor");
            auditorRole.setDataScope(1);
            auditorRole.setAdminType(3);
            auditorRole.setRoleSort(3);
            roleService.save(auditorRole);

            log.info("✓ 创建超级单位四权角色");

            SysRole superRole = roleService.getOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getTenantId, 0L)
                    .eq(SysRole::getAdminType, 0));

            if (superRole != null) {
                LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
                rpWrapper.eq(SysRolePermission::getRoleId, superRole.getRoleId());
                if (rolePermissionService.count(rpWrapper) == 0) {
                    LambdaQueryWrapper<SysPermission> allPermWrapper = new LambdaQueryWrapper<>();
                    allPermWrapper.eq(SysPermission::getTenantId, 0L);
                    var permissions = permissionService.list(allPermWrapper);

                    for (SysPermission perm : permissions) {
                        SysRolePermission rp = new SysRolePermission();
                        rp.setTenantId(0L);
                        rp.setRoleId(superRole.getRoleId());
                        rp.setPermissionId(perm.getPermissionId());
                        rolePermissionService.save(rp);
                    }

                    log.info("✓ 为超级单位-超级管理员分配所有权限（{}个）", permissions.size());
                }
            }

            SysRole adminRoleEntity = roleService.getOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getTenantId, 0L)
                    .eq(SysRole::getAdminType, 1));

            if (adminRoleEntity != null) {
                LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
                rpWrapper.eq(SysRolePermission::getRoleId, adminRoleEntity.getRoleId());
                if (rolePermissionService.count(rpWrapper) == 0) {
                    LambdaQueryWrapper<SysPermission> adminPermWrapper = new LambdaQueryWrapper<>();
                    adminPermWrapper.eq(SysPermission::getTenantId, 0L)
                            .in(SysPermission::getPermissionCode,
                                    "system", "system:user", "system:user:list", "system:user:add",
                                    "system:user:edit", "system:user:remove", "system:org",
                                    "system:org:list", "system:org:add", "system:org:edit", "system:org:remove");
                    var permissions = permissionService.list(adminPermWrapper);

                    for (SysPermission perm : permissions) {
                        SysRolePermission rp = new SysRolePermission();
                        rp.setTenantId(0L);
                        rp.setRoleId(adminRoleEntity.getRoleId());
                        rp.setPermissionId(perm.getPermissionId());
                        rolePermissionService.save(rp);
                    }

                    log.info("✓ 为超级单位-系统管理员分配权限（{}个）", permissions.size());
                }
            }

            SysRole securityRoleEntity = roleService.getOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getTenantId, 0L)
                    .eq(SysRole::getAdminType, 2));

            if (securityRoleEntity != null) {
                LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
                rpWrapper.eq(SysRolePermission::getRoleId, securityRoleEntity.getRoleId());
                if (rolePermissionService.count(rpWrapper) == 0) {
                    LambdaQueryWrapper<SysPermission> securityPermWrapper = new LambdaQueryWrapper<>();
                    securityPermWrapper.eq(SysPermission::getTenantId, 0L)
                            .in(SysPermission::getPermissionCode,
                                    "system", "system:role", "system:role:list", "system:role:add",
                                    "system:role:edit", "system:role:remove", "system:permission",
                                    "system:permission:list", "system:permission:add", "system:permission:edit",
                                    "system:permission:remove");
                    var permissions = permissionService.list(securityPermWrapper);

                    for (SysPermission perm : permissions) {
                        SysRolePermission rp = new SysRolePermission();
                        rp.setTenantId(0L);
                        rp.setRoleId(securityRoleEntity.getRoleId());
                        rp.setPermissionId(perm.getPermissionId());
                        rolePermissionService.save(rp);
                    }

                    log.info("✓ 为超级单位-安全保密员分配权限（{}个）", permissions.size());
                }
            }

            SysRole auditorRoleEntity = roleService.getOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getTenantId, 0L)
                    .eq(SysRole::getAdminType, 3));

            if (auditorRoleEntity != null) {
                LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
                rpWrapper.eq(SysRolePermission::getRoleId, auditorRoleEntity.getRoleId());
                if (rolePermissionService.count(rpWrapper) == 0) {
                    LambdaQueryWrapper<SysPermission> auditorPermWrapper = new LambdaQueryWrapper<>();
                    auditorPermWrapper.eq(SysPermission::getTenantId, 0L)
                            .in(SysPermission::getPermissionCode,
                                    "system", "system:tenant:list", "system:user:list", "system:role:list",
                                    "system:permission:list", "system:org:list");
                    var permissions = permissionService.list(auditorPermWrapper);

                    for (SysPermission perm : permissions) {
                        SysRolePermission rp = new SysRolePermission();
                        rp.setTenantId(0L);
                        rp.setRoleId(auditorRoleEntity.getRoleId());
                        rp.setPermissionId(perm.getPermissionId());
                        rolePermissionService.save(rp);
                    }

                    log.info("✓ 为超级单位-安全审计员分配权限（{}个）", permissions.size());
                }
            }
        }

        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(SysUser::getTenantId, 0L)
                .eq(SysUser::getUsername, "superAdmin");
        if (userService.count(userWrapper) == 0) {
            SysOrg superOrg = orgService.getOne(new LambdaQueryWrapper<SysOrg>().eq(SysOrg::getTenantId, 0L));

            SysUser user = new SysUser();
            user.setTenantId(0L);
            user.setUsername("superAdmin");
            user.setPassword(passwordEncoder.encode("123456"));
            user.setOrgId(superOrg != null ? superOrg.getOrgId() : 0L);
            user.setStatus(0);
            userService.save(user);

            SysRole superRole = roleService.getOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getTenantId, 0L)
                    .eq(SysRole::getAdminType, 0));

            if (superRole != null) {
                SysUserRole userRole = new SysUserRole();
                userRole.setTenantId(0L);
                userRole.setUserId(user.getUserId());
                userRole.setRoleId(superRole.getRoleId());
                userRoleService.save(userRole);
            }

            log.info("✓ 创建超级管理员账号 (superAdmin/123456)");
        }

        TenantContext.clear();
        log.info("【超级租户】初始化完成，已清理 TenantContext");
    }

    private void initNormalTenant() {
        TenantContext.setTenantId(1L);
        log.info("【普通租户】设置 TenantContext.tenantId = {}", TenantContext.getTenantId());

        LambdaQueryWrapper<SysTenant> tenantWrapper = new LambdaQueryWrapper<>();
        tenantWrapper.eq(SysTenant::getTenantId, 1L);
        if (tenantService.count(tenantWrapper) == 0) {
            SysTenant tenant = new SysTenant();
            tenant.setTenantId(1L);
            tenant.setTenantName("测试租户");
            tenant.setStatus(0);
            tenant.setAccountCount(100);
            tenant.setQuotaCpu(80);
            tenant.setQuotaMemory(8192);
            tenant.setQuotaStorage(1000L);
            tenantService.save(tenant);
            log.info("✓ 创建普通租户（tenant_id=1）");
        }

        LambdaQueryWrapper<SysOrg> orgWrapper = new LambdaQueryWrapper<>();
        orgWrapper.eq(SysOrg::getTenantId, 1L);
        if (orgService.count(orgWrapper) == 0) {
            SysOrg rootOrg = new SysOrg();
            rootOrg.setTenantId(1L);
            rootOrg.setParentId(0L);
            rootOrg.setAncestors("0");
            rootOrg.setOrgName("总公司");
            orgService.save(rootOrg);

            SysOrg dept1 = new SysOrg();
            dept1.setTenantId(1L);
            dept1.setParentId(rootOrg.getOrgId());
            dept1.setAncestors("0," + rootOrg.getOrgId());
            dept1.setOrgName("技术部");
            orgService.save(dept1);

            SysOrg dept2 = new SysOrg();
            dept2.setTenantId(1L);
            dept2.setParentId(rootOrg.getOrgId());
            dept2.setAncestors("0," + rootOrg.getOrgId());
            dept2.setOrgName("市场部");
            orgService.save(dept2);

            log.info("✓ 创建普通租户组织架构（总公司、技术部、市场部）");
        }

        LambdaQueryWrapper<SysRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(SysRole::getTenantId, 1L);
        if (roleService.count(roleWrapper) == 0) {
            SysRole superAdminRole = new SysRole();
            superAdminRole.setTenantId(1L);
            superAdminRole.setRoleName("超级管理员");
            superAdminRole.setRoleKey("super_admin");
            superAdminRole.setDataScope(1);
            superAdminRole.setAdminType(0);
            superAdminRole.setRoleSort(0);
            roleService.save(superAdminRole);

            SysRole adminRole = new SysRole();
            adminRole.setTenantId(1L);
            adminRole.setRoleName("系统管理员");
            adminRole.setRoleKey("system_admin");
            adminRole.setDataScope(1);
            adminRole.setAdminType(1);
            adminRole.setRoleSort(1);
            roleService.save(adminRole);

            SysRole securityRole = new SysRole();
            securityRole.setTenantId(1L);
            securityRole.setRoleName("安全保密员");
            securityRole.setRoleKey("security_officer");
            securityRole.setDataScope(1);
            securityRole.setAdminType(2);
            securityRole.setRoleSort(2);
            roleService.save(securityRole);

            SysRole auditorRole = new SysRole();
            auditorRole.setTenantId(1L);
            auditorRole.setRoleName("安全审计员");
            auditorRole.setRoleKey("auditor");
            auditorRole.setDataScope(1);
            auditorRole.setAdminType(3);
            auditorRole.setRoleSort(3);
            roleService.save(auditorRole);

            SysRole normalUserRole = new SysRole();
            normalUserRole.setTenantId(1L);
            normalUserRole.setRoleName("普通用户");
            normalUserRole.setRoleKey("normal_user");
            normalUserRole.setDataScope(4);
            normalUserRole.setAdminType(9);
            normalUserRole.setRoleSort(10);
            roleService.save(normalUserRole);

            log.info("✓ 创建普通租户五类角色（含普通用户）");
        }

        LambdaQueryWrapper<SysPermission> permWrapper = new LambdaQueryWrapper<>();
        permWrapper.eq(SysPermission::getTenantId, 1L);
        if (permissionService.count(permWrapper) == 0) {
            String[][] permissions = {
                    {"系统管理", "system", "M", "", "0"},
                    {"租户管理", "system:tenant", "M", "/system/tenant", "system"},
                    {"租户查询", "system:tenant:list", "A", "", "system:tenant"},
                    {"租户新增", "system:tenant:add", "A", "", "system:tenant"},
                    {"租户修改", "system:tenant:edit", "A", "", "system:tenant"},
                    {"租户删除", "system:tenant:remove", "A", "", "system:tenant"},
                    {"用户管理", "system:user", "M", "/system/user", "system"},
                    {"用户查询", "system:user:list", "A", "", "system:user"},
                    {"用户新增", "system:user:add", "A", "", "system:user"},
                    {"用户修改", "system:user:edit", "A", "", "system:user"},
                    {"用户删除", "system:user:remove", "A", "", "system:user"},
                    {"角色管理", "system:role", "M", "/system/role", "system"},
                    {"角色查询", "system:role:list", "A", "", "system:role"},
                    {"角色新增", "system:role:add", "A", "", "system:role"},
                    {"角色修改", "system:role:edit", "A", "", "system:role"},
                    {"角色删除", "system:role:remove", "A", "", "system:role"},
                    {"权限管理", "system:permission", "M", "/system/permission", "system"},
                    {"权限查询", "system:permission:list", "A", "", "system:permission"},
                    {"权限新增", "system:permission:add", "A", "", "system:permission"},
                    {"权限修改", "system:permission:edit", "A", "", "system:permission"},
                    {"权限删除", "system:permission:remove", "A", "", "system:permission"},
                    {"组织管理", "system:org", "M", "/system/org", "system"},
                    {"组织查询", "system:org:list", "A", "", "system:org"},
                    {"组织新增", "system:org:add", "A", "", "system:org"},
                    {"组织修改", "system:org:edit", "A", "", "system:org"},
                    {"组织删除", "system:org:remove", "A", "", "system:org"}
            };

            java.util.Map<String, Long> codeToIdMap = new java.util.HashMap<>();
            
            for (String[] perm : permissions) {
                SysPermission permission = new SysPermission();
                permission.setTenantId(1L);
                permission.setPermissionName(perm[0]);
                permission.setPermissionCode(perm[1]);
                permission.setType(perm[2]);
                permission.setComponent(perm[3]);
                
                String parentCode = perm[4];
                if ("0".equals(parentCode)) {
                    permission.setParentId(0L);
                } else {
                    Long parentId = codeToIdMap.get(parentCode);
                    permission.setParentId(parentId != null ? parentId : 0L);
                }
                
                permissionService.save(permission);
                codeToIdMap.put(perm[1], permission.getPermissionId());
            }

            log.info("✓ 创建基础权限");
        }

        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(SysUser::getTenantId, 1L)
                .eq(SysUser::getUsername, "admin");
        if (userService.count(userWrapper) == 0) {
            List<SysOrg> orgs = orgService.list(new LambdaQueryWrapper<SysOrg>().eq(SysOrg::getTenantId, 1L));
            SysOrg rootOrg = orgs.stream().filter(o -> o.getParentId() == 0).findFirst().orElse(null);
            SysOrg techDept = orgs.stream().filter(o -> "技术部".equals(o.getOrgName())).findFirst().orElse(null);

            SysUser adminUser = new SysUser();
            adminUser.setTenantId(1L);
            adminUser.setUsername("admin");
            adminUser.setPassword(passwordEncoder.encode("123456"));
            adminUser.setOrgId(rootOrg != null ? rootOrg.getOrgId() : 0L);
            adminUser.setStatus(0);
            userService.save(adminUser);

            SysRole superRole = roleService.getOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getTenantId, 1L)
                    .eq(SysRole::getAdminType, 0));

            if (superRole != null) {
                SysUserRole userRole = new SysUserRole();
                userRole.setTenantId(1L);
                userRole.setUserId(adminUser.getUserId());
                userRole.setRoleId(superRole.getRoleId());
                userRoleService.save(userRole);

                LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
                rpWrapper.eq(SysRolePermission::getRoleId, superRole.getRoleId());
                if (rolePermissionService.count(rpWrapper) == 0) {
                    LambdaQueryWrapper<SysPermission> allPermWrapper = new LambdaQueryWrapper<>();
                    allPermWrapper.eq(SysPermission::getTenantId, 1L);
                    var permissions = permissionService.list(allPermWrapper);

                    for (SysPermission perm : permissions) {
                        SysRolePermission rp = new SysRolePermission();
                        rp.setTenantId(1L);
                        rp.setRoleId(superRole.getRoleId());
                        rp.setPermissionId(perm.getPermissionId());
                        rolePermissionService.save(rp);
                    }
                }
            }

            log.info("✓ 创建普通租户超级管理员账号 (admin/123456)");
        }

        LambdaQueryWrapper<SysUser> techUserWrapper = new LambdaQueryWrapper<>();
        techUserWrapper.eq(SysUser::getTenantId, 1L)
                .eq(SysUser::getUsername, "techUser");
        if (userService.count(techUserWrapper) == 0) {
            List<SysOrg> orgs = orgService.list(new LambdaQueryWrapper<SysOrg>().eq(SysOrg::getTenantId, 1L));
            SysOrg techDept = orgs.stream().filter(o -> "技术部".equals(o.getOrgName())).findFirst().orElse(null);

            SysUser techUser = new SysUser();
            techUser.setTenantId(1L);
            techUser.setUsername("techUser");
            techUser.setPassword(passwordEncoder.encode("123456"));
            techUser.setOrgId(techDept != null ? techDept.getOrgId() : 0L);
            techUser.setStatus(0);
            userService.save(techUser);

            SysRole normalRole = roleService.getOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getTenantId, 1L)
                    .eq(SysRole::getRoleKey, "normal_user"));

            if (normalRole != null) {
                SysUserRole userRole = new SysUserRole();
                userRole.setTenantId(1L);
                userRole.setUserId(techUser.getUserId());
                userRole.setRoleId(normalRole.getRoleId());
                userRoleService.save(userRole);

                LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
                rpWrapper.eq(SysRolePermission::getRoleId, normalRole.getRoleId());
                if (rolePermissionService.count(rpWrapper) == 0) {
                    LambdaQueryWrapper<SysPermission> viewPermWrapper = new LambdaQueryWrapper<>();
                    viewPermWrapper.eq(SysPermission::getTenantId, 1L)
                            .in(SysPermission::getPermissionCode,
                                    "system:user:list", "system:org:list", "system:role:list");
                    var permissions = permissionService.list(viewPermWrapper);

                    for (SysPermission perm : permissions) {
                        SysRolePermission rp = new SysRolePermission();
                        rp.setTenantId(1L);
                        rp.setRoleId(normalRole.getRoleId());
                        rp.setPermissionId(perm.getPermissionId());
                        rolePermissionService.save(rp);
                    }
                }
            }

            log.info("✓ 创建普通租户技术部用户 (techUser/123456)");
        }

        TenantContext.clear();
        log.info("【普通租户】初始化完成，已清理 TenantContext");
    }

    private void initSecondTenant() {
        TenantContext.setTenantId(2L);
        log.info("【第二租户】设置 TenantContext.tenantId = {}", TenantContext.getTenantId());

        LambdaQueryWrapper<SysTenant> tenantWrapper = new LambdaQueryWrapper<>();
        tenantWrapper.eq(SysTenant::getTenantId, 2L);
        if (tenantService.count(tenantWrapper) == 0) {
            SysTenant tenant = new SysTenant();
            tenant.setTenantId(2L);
            tenant.setTenantName("第二测试租户");
            tenant.setStatus(0);
            tenant.setAccountCount(50);
            tenant.setQuotaCpu(40);
            tenant.setQuotaMemory(4096);
            tenant.setQuotaStorage(500L);
            tenantService.save(tenant);
            log.info("✓ 创建第二租户（tenant_id=2）");
        }

        LambdaQueryWrapper<SysOrg> orgWrapper = new LambdaQueryWrapper<>();
        orgWrapper.eq(SysOrg::getTenantId, 2L);
        if (orgService.count(orgWrapper) == 0) {
            SysOrg rootOrg = new SysOrg();
            rootOrg.setTenantId(2L);
            rootOrg.setParentId(0L);
            rootOrg.setAncestors("0");
            rootOrg.setOrgName("总部");
            orgService.save(rootOrg);

            SysOrg salesDept = new SysOrg();
            salesDept.setTenantId(2L);
            salesDept.setParentId(rootOrg.getOrgId());
            salesDept.setAncestors("0," + rootOrg.getOrgId());
            salesDept.setOrgName("销售部");
            orgService.save(salesDept);

            log.info("✓ 创建第二租户组织架构（总部、销售部）");
        }

        LambdaQueryWrapper<SysRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(SysRole::getTenantId, 2L);
        if (roleService.count(roleWrapper) == 0) {
            SysRole superAdminRole = new SysRole();
            superAdminRole.setTenantId(2L);
            superAdminRole.setRoleName("超级管理员");
            superAdminRole.setRoleKey("super_admin");
            superAdminRole.setDataScope(1);
            superAdminRole.setAdminType(0);
            superAdminRole.setRoleSort(0);
            roleService.save(superAdminRole);

            SysRole auditorRole = new SysRole();
            auditorRole.setTenantId(2L);
            auditorRole.setRoleName("安全审计员");
            auditorRole.setRoleKey("auditor");
            auditorRole.setDataScope(1);
            auditorRole.setAdminType(3);
            auditorRole.setRoleSort(3);
            roleService.save(auditorRole);

            log.info("✓ 创建第二租户角色");
        }

        LambdaQueryWrapper<SysPermission> permWrapper = new LambdaQueryWrapper<>();
        permWrapper.eq(SysPermission::getTenantId, 2L);
        if (permissionService.count(permWrapper) == 0) {
            String[][] permissions = {
                    {"系统管理", "system", "M", "", "0"},
                    {"用户管理", "system:user", "M", "/system/user", "system"},
                    {"用户查询", "system:user:list", "A", "", "system:user"},
                    {"组织管理", "system:org", "M", "/system/org", "system"},
                    {"组织查询", "system:org:list", "A", "", "system:org"}
            };

            java.util.Map<String, Long> codeToIdMap = new java.util.HashMap<>();
            
            for (String[] perm : permissions) {
                SysPermission permission = new SysPermission();
                permission.setTenantId(2L);
                permission.setPermissionName(perm[0]);
                permission.setPermissionCode(perm[1]);
                permission.setType(perm[2]);
                permission.setComponent(perm[3]);
                
                String parentCode = perm[4];
                if ("0".equals(parentCode)) {
                    permission.setParentId(0L);
                } else {
                    Long parentId = codeToIdMap.get(parentCode);
                    permission.setParentId(parentId != null ? parentId : 0L);
                }
                
                permissionService.save(permission);
                codeToIdMap.put(perm[1], permission.getPermissionId());
            }

            log.info("✓ 创建第二租户权限");
        }

        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(SysUser::getTenantId, 2L)
                .eq(SysUser::getUsername, "tenant2Admin");
        if (userService.count(userWrapper) == 0) {
            List<SysOrg> orgs = orgService.list(new LambdaQueryWrapper<SysOrg>().eq(SysOrg::getTenantId, 2L));
            SysOrg rootOrg = orgs.stream().filter(o -> o.getParentId() == 0).findFirst().orElse(null);

            SysUser adminUser = new SysUser();
            adminUser.setTenantId(2L);
            adminUser.setUsername("tenant2Admin");
            adminUser.setPassword(passwordEncoder.encode("123456"));
            adminUser.setOrgId(rootOrg != null ? rootOrg.getOrgId() : 0L);
            adminUser.setStatus(0);
            userService.save(adminUser);

            SysRole superRole = roleService.getOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getTenantId, 2L)
                    .eq(SysRole::getAdminType, 0));

            if (superRole != null) {
                SysUserRole userRole = new SysUserRole();
                userRole.setTenantId(2L);
                userRole.setUserId(adminUser.getUserId());
                userRole.setRoleId(superRole.getRoleId());
                userRoleService.save(userRole);

                LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
                rpWrapper.eq(SysRolePermission::getRoleId, superRole.getRoleId());
                if (rolePermissionService.count(rpWrapper) == 0) {
                    LambdaQueryWrapper<SysPermission> allPermWrapper = new LambdaQueryWrapper<>();
                    allPermWrapper.eq(SysPermission::getTenantId, 2L);
                    var permissions = permissionService.list(allPermWrapper);

                    for (SysPermission perm : permissions) {
                        SysRolePermission rp = new SysRolePermission();
                        rp.setTenantId(2L);
                        rp.setRoleId(superRole.getRoleId());
                        rp.setPermissionId(perm.getPermissionId());
                        rolePermissionService.save(rp);
                    }
                }
            }

            log.info("✓ 创建第二租户管理员账号 (tenant2Admin/123456)");
        }

        TenantContext.clear();
        log.info("【第二租户】初始化完成，已清理 TenantContext");
    }

}