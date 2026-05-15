package com.example.auth_data_01.constant;

public class PermissionConstant {

    public static class Tenant {
        public static final String LIST = "system:tenant:list";
        public static final String ADD = "system:tenant:add";
        public static final String EDIT = "system:tenant:edit";
        public static final String REMOVE = "system:tenant:remove";
    }

    public static class User {
        public static final String LIST = "system:user:list";
        public static final String ADD = "system:user:add";
        public static final String EDIT = "system:user:edit";
        public static final String REMOVE = "system:user:remove";
    }

    public static class Role {
        public static final String LIST = "system:role:list";
        public static final String ADD = "system:role:add";
        public static final String EDIT = "system:role:edit";
        public static final String REMOVE = "system:role:remove";
    }

    public static class Permission {
        public static final String LIST = "system:permission:list";
        public static final String ADD = "system:permission:add";
        public static final String EDIT = "system:permission:edit";
        public static final String REMOVE = "system:permission:remove";
    }

    public static class Org {
        public static final String LIST = "system:org:list";
        public static final String ADD = "system:org:add";
        public static final String EDIT = "system:org:edit";
        public static final String REMOVE = "system:org:remove";
    }
}