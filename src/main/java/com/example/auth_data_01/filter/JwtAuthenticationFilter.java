package com.example.auth_data_01.filter;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.auth_data_01.config.DataPermissionContext;
import com.example.auth_data_01.config.TenantContext;
import com.example.auth_data_01.generator.domain.SysRole;
import com.example.auth_data_01.generator.domain.SysUser;
import com.example.auth_data_01.generator.domain.SysUserRole;
import com.example.auth_data_01.generator.service.SysRoleService;
import com.example.auth_data_01.generator.service.SysUserService;
import com.example.auth_data_01.generator.service.SysUserRoleService;
import com.example.auth_data_01.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final SysUserService userService;
    private final SysUserRoleService userRoleService;
    private final SysRoleService roleService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            
            try {
                Claims claims = jwtUtil.parseToken(token);
                
                Long userId = claims.get("userId", Long.class);
                Long tenantId = claims.get("tenantId", Long.class);
                String username = claims.getSubject();
                
                TenantContext.setTenantId(tenantId);
                
                SysUser user = userService.getById(userId);
                if (user != null) {
                    LambdaQueryWrapper<SysUserRole> urWrapper = new LambdaQueryWrapper<>();
                    urWrapper.eq(SysUserRole::getUserId, userId)
                             .eq(SysUserRole::getTenantId, tenantId);
                    List<SysUserRole> userRoles = userRoleService.list(urWrapper);
                    
                    if (!userRoles.isEmpty()) {
                        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).toList();
                        
                        LambdaQueryWrapper<SysRole> roleWrapper = new LambdaQueryWrapper<>();
                        roleWrapper.in(SysRole::getRoleId, roleIds)
                                   .eq(SysRole::getTenantId, tenantId);
                        List<SysRole> roles = roleService.list(roleWrapper);
                        
                        Integer dataScope = roles.stream()
                                .map(SysRole::getDataScope)
                                .min(Integer::compareTo)
                                .orElse(4);
                        
                        DataPermissionContext.setDataScope(dataScope);
                    } else {
                        DataPermissionContext.setDataScope(4);
                    }
                    
                    DataPermissionContext.setUserId(userId);
                    DataPermissionContext.setOrgId(user.getOrgId());
                }
                
                UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(userId, null, new ArrayList<>());
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
            } catch (Exception e) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"msg\":\"Token无效或已过期\"}");
                return;
            }
        }
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
            DataPermissionContext.clear();
        }
    }
}