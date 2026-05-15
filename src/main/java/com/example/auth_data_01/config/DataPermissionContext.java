package com.example.auth_data_01.config;

public class DataPermissionContext {
    private static final ThreadLocal<Integer> DATA_SCOPE_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Long> ORG_ID_HOLDER = new ThreadLocal<>();

    public static void setDataScope(Integer dataScope) {
        DATA_SCOPE_HOLDER.set(dataScope);
    }

    public static Integer getDataScope() {
        return DATA_SCOPE_HOLDER.get();
    }

    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }

    public static void setOrgId(Long orgId) {
        ORG_ID_HOLDER.set(orgId);
    }

    public static Long getOrgId() {
        return ORG_ID_HOLDER.get();
    }

    public static void clear() {
        DATA_SCOPE_HOLDER.remove();
        USER_ID_HOLDER.remove();
        ORG_ID_HOLDER.remove();
    }
}