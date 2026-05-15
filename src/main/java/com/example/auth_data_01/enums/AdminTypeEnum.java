package com.example.auth_data_01.enums;

import lombok.Getter;

@Getter
public enum AdminTypeEnum {
    SUPER_ADMIN(0, "超级管理员"),
    SYSTEM_ADMIN(1, "系统管理员"),
    SECURITY_OFFICER(2, "安全保密员"),
    AUDITOR(3, "安全审计员");

    private final int code;
    private final String desc;

    AdminTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static AdminTypeEnum getByCode(int code) {
        for (AdminTypeEnum type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}