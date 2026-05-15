package com.example.auth_data_01.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.auth_data_01.common.Result;
import com.example.auth_data_01.common.ResultCode;
import com.example.auth_data_01.config.TenantContext;
import com.example.auth_data_01.dto.LoginRequest;
import com.example.auth_data_01.dto.LoginResponse;
import com.example.auth_data_01.generator.domain.SysLoginLog;
import com.example.auth_data_01.generator.domain.SysPermission;
import com.example.auth_data_01.generator.domain.SysRole;
import com.example.auth_data_01.generator.domain.SysRolePermission;
import com.example.auth_data_01.generator.domain.SysUser;
import com.example.auth_data_01.generator.domain.SysUserRole;
import com.example.auth_data_01.generator.service.SysLoginLogService;
import com.example.auth_data_01.generator.service.SysPermissionService;
import com.example.auth_data_01.generator.service.SysRolePermissionService;
import com.example.auth_data_01.generator.service.SysRoleService;
import com.example.auth_data_01.generator.service.SysUserRoleService;
import com.example.auth_data_01.generator.service.SysUserService;
import com.example.auth_data_01.util.JwtUtil;
import com.example.auth_data_01.util.RedisCache;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SysUserService userService;
    private final SysRoleService roleService;
    private final SysPermissionService permissionService;
    private final SysRolePermissionService rolePermissionService;
    private final SysUserRoleService userRoleService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SysLoginLogService loginLogService;
    private final RedisCache redisCache;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        TenantContext.setTenantId(request.getTenantId());
        
        try {
            LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUser::getTenantId, request.getTenantId())
                   .eq(SysUser::getUsername, request.getUsername());
            SysUser user = userService.getOne(wrapper);

            String ipaddr = getClientIp();

            if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                SysLoginLog failLog = new SysLoginLog();
                failLog.setTenantId(request.getTenantId());
                failLog.setUsername(request.getUsername());
                failLog.setIpaddr(ipaddr);
                failLog.setStatus(1);
                failLog.setMsg(user == null ? "用户不存在" : "密码错误");
                failLog.setTraceId(UUID.randomUUID().toString());
                failLog.setLoginTime(new Date());
                loginLogService.save(failLog);
                return Result.error("用户名或密码错误");
            }

            if (user.getStatus() != 0) {
                SysLoginLog failLog = new SysLoginLog();
                failLog.setTenantId(user.getTenantId());
                failLog.setUserId(user.getUserId());
                failLog.setUsername(user.getUsername());
                failLog.setIpaddr(ipaddr);
                failLog.setStatus(1);
                failLog.setMsg("账号已被停用或锁定");
                failLog.setTraceId(UUID.randomUUID().toString());
                failLog.setLoginTime(new Date());
                loginLogService.save(failLog);
                return Result.error("账号已被停用或锁定");
            }

            List<SysRole> roles = getRolesByUserId(user.getUserId(), user.getTenantId());
            List<SysPermission> permissions = getPermissionsByUserId(user.getUserId(), user.getTenantId());

            String token = jwtUtil.generateToken(user.getUserId(), user.getTenantId(), user.getUsername());
            String refreshToken = jwtUtil.generateRefreshToken(user.getUserId(), user.getTenantId(), user.getUsername());

            Integer dataScope = roles.stream()
                    .map(SysRole::getDataScope)
                    .min(Integer::compareTo)
                    .orElse(4);
            
            Integer adminType = roles.stream()
                    .map(SysRole::getAdminType)
                    .max(Integer::compareTo)
                    .orElse(0);

            String cacheKey = "user:permissions:" + user.getUserId();
            Map<String, Object> permCache = new HashMap<>();
            permCache.put("roles", roles.stream().map(SysRole::getRoleKey).collect(Collectors.toList()));
            permCache.put("permissions", permissions.stream().map(SysPermission::getPermissionCode).filter(code -> code != null && !code.isEmpty()).collect(Collectors.toList()));
            permCache.put("dataScope", dataScope);
            permCache.put("adminType", adminType);
            redisCache.set(cacheKey, permCache, 24, TimeUnit.HOURS);

            SysLoginLog loginLog = new SysLoginLog();
            loginLog.setTenantId(user.getTenantId());
            loginLog.setUserId(user.getUserId());
            loginLog.setUsername(user.getUsername());
            loginLog.setIpaddr(ipaddr);
            loginLog.setStatus(0);
            loginLog.setMsg("登录成功");
            loginLog.setTraceId(UUID.randomUUID().toString());
            loginLog.setLoginTime(new Date());
            loginLogService.save(loginLog);

            LoginResponse response = new LoginResponse();
            response.setToken(token);
            response.setRefreshToken(refreshToken);
            
            response.setExpireTime(LocalDateTime.now().plusDays(1).format(DATE_TIME_FORMATTER));

            LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
            userInfo.setUserId(user.getUserId());
            userInfo.setUsername(user.getUsername());
            userInfo.setOrgId(user.getOrgId());
            userInfo.setStatus(user.getStatus());
            response.setUserInfo(userInfo);

            response.setRoles((List<String>) permCache.get("roles"));
            response.setPermissions((List<String>) permCache.get("permissions"));

            return Result.success(response);
        } finally {
            TenantContext.clear();
        }
    }

    private String getClientIp() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("X-Real-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
            return ip;
        }
        return "";
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        redisCache.delete("user:permissions:" + userId);
        return Result.success();
    }

    @GetMapping("/getInfo")
    @SuppressWarnings("unchecked")
    public Result<Object> getInfo() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String cacheKey = "user:permissions:" + userId;
        
        Map<String, Object> cached = (Map<String, Object>) redisCache.get(cacheKey);
        if (cached != null) {
            SysUser user = userService.getById(userId);
            Map<String, Object> result = new HashMap<>();
            result.put("user", user);
            result.putAll(cached);
            return Result.success(result);
        }
        
        SysUser user = userService.getById(userId);
        
        List<SysRole> roles = getRolesByUserId(user.getUserId(), user.getTenantId());
        List<SysPermission> permissions = getPermissionsByUserId(user.getUserId(), user.getTenantId());
        
        Integer dataScope = roles.stream()
                .map(SysRole::getDataScope)
                .min(Integer::compareTo)
                .orElse(4);
        
        Integer adminType = roles.stream()
                .map(SysRole::getAdminType)
                .max(Integer::compareTo)
                .orElse(0);
        
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("roles", roles);
        result.put("permissions", permissions);
        result.put("dataScope", dataScope);
        result.put("adminType", adminType);
        
        return Result.success(result);
    }

    @PostMapping("/refreshToken")
    public Result<Object> refreshToken(@RequestHeader("Authorization") String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return Result.error(ResultCode.UNAUTHORIZED, "无效的Token");
        }
        
        String refreshToken = authorization.substring(7);
        
        try {
            Claims claims = jwtUtil.parseToken(refreshToken);
            Long userId = claims.get("userId", Long.class);
            Long tenantId = claims.get("tenantId", Long.class);
            String username = claims.getSubject();
            
            String newToken = jwtUtil.generateToken(userId, tenantId, username);
            String newRefreshToken = jwtUtil.generateRefreshToken(userId, tenantId, username);
            
            return Result.success(Map.of(
                "token", newToken,
                "refreshToken", newRefreshToken
            ));
        } catch (Exception e) {
            return Result.error(ResultCode.UNAUTHORIZED, "刷新令牌已过期");

        }
    }

    private List<SysRole> getRolesByUserId(Long userId, Long tenantId) {
        LambdaQueryWrapper<SysUserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(SysUserRole::getUserId, userId)
                 .eq(SysUserRole::getTenantId, tenantId);
        List<SysUserRole> userRoles = userRoleService.list(urWrapper);
        
        if (userRoles.isEmpty()) {
            return List.of();
        }
        
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).toList();
        LambdaQueryWrapper<SysRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.in(SysRole::getRoleId, roleIds)
                   .eq(SysRole::getTenantId, tenantId);
        return roleService.list(roleWrapper);
    }

    private List<SysPermission> getPermissionsByUserId(Long userId, Long tenantId) {
        List<SysRole> roles = getRolesByUserId(userId, tenantId);
        if (roles.isEmpty()) {
            return List.of();
        }
        
        List<Long> roleIds = roles.stream().map(SysRole::getRoleId).toList();
        LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
        rpWrapper.in(SysRolePermission::getRoleId, roleIds)
                 .eq(SysRolePermission::getTenantId, tenantId);
        List<SysRolePermission> rolePermissions = rolePermissionService.list(rpWrapper);
        
        if (rolePermissions.isEmpty()) {
            return List.of();
        }
        
        List<Long> permissionIds = rolePermissions.stream().map(SysRolePermission::getPermissionId).toList();
        LambdaQueryWrapper<SysPermission> permWrapper = new LambdaQueryWrapper<>();
        permWrapper.in(SysPermission::getPermissionId, permissionIds)
                   .eq(SysPermission::getTenantId, tenantId);
        return permissionService.list(permWrapper);
    }
}