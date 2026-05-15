package com.example.auth_data_01.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.handler.DataPermissionHandler;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.DataPermissionInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Configuration
public class MybatisPlusConfig {

    private static final Set<String> IGNORE_TENANT_TABLES = new HashSet<>(Arrays.asList(
        "sys_oper_log",
        "sys_login_log"
    ));

    @Bean
    public TenantLineHandler tenantLineHandler() {
        return new TenantLineHandler() {
            @Override
            public Expression getTenantId() {
                if (TenantContext.isIgnoreTenant()) {
                    return null;
                }
                Long tenantId = TenantContext.getTenantId();
                if (tenantId == null) {
                    log.warn("TenantContext.getTenantId()返回null，当前线程: {}", Thread.currentThread().getName());
                }
                return tenantId != null ? new LongValue(tenantId) : null;
            }

            @Override
            public String getTenantIdColumn() {
                return "tenant_id";
            }

            @Override
            public boolean ignoreTable(String tableName) {
                if (TenantContext.isIgnoreTenant()) {
                    return true;
                }
                boolean ignore = IGNORE_TENANT_TABLES.contains(tableName.toLowerCase());
                if (ignore) {
                    log.debug("忽略多租户拦截表: {}", tableName);
                }
                return ignore;
            }
        };
    }

    @Bean
    public TenantLineInnerInterceptor tenantLineInnerInterceptor(TenantLineHandler tenantLineHandler) {
        return new TenantLineInnerInterceptor(tenantLineHandler);
    }

    @Bean
    public DataPermissionInterceptor dataPermissionInterceptor() {
        return new DataPermissionInterceptor(new DataPermissionHandler() {
            @Override
            public Expression getSqlSegment(Expression where, String mappedStatementId) {
                try {
                    Integer dataScope = DataPermissionContext.getDataScope();
                    if (dataScope == null || dataScope == 1) {
                        return where;
                    }

                    Long userId = DataPermissionContext.getUserId();
                    Long orgId = DataPermissionContext.getOrgId();

                    String condition = buildDataScopeCondition(dataScope, userId, orgId);
                    if (condition == null || condition.isEmpty()) {
                        return where;
                    }

                    Expression additional = CCJSqlParserUtil.parseCondExpression(condition);
                    return where == null ? additional : new AndExpression(where, additional);
                } catch (Exception e) {
                    log.error("数据权限SQL拼接失败", e);
                    return where;
                }
            }
        });
    }

    private String buildDataScopeCondition(Integer dataScope, Long userId, Long orgId) {
        return switch (dataScope) {
            case 2 -> "org_id IN (SELECT org_id FROM sys_org WHERE ancestors LIKE '%" + orgId + "%')";
            case 3 -> "org_id = " + orgId;
            case 4 -> "user_id = " + userId;
            case 5 -> "org_id IN (SELECT org_id FROM sys_role_org WHERE role_id IN (SELECT role_id FROM sys_user_role WHERE user_id = " + userId + "))";
            default -> null;
        };
    }

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor(TenantLineInnerInterceptor tenantLineInnerInterceptor, DataPermissionInterceptor dataPermissionInterceptor) {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(tenantLineInnerInterceptor);
        // 暂时禁用数据权限拦截器，使用@PreAuthorize和@RequireAdminType进行权限控制
        // interceptor.addInnerInterceptor(dataPermissionInterceptor);
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.POSTGRE_SQL));
        return interceptor;
    }
}