package com.example.auth_data_01.enums;

import lombok.Getter;

@Getter
public enum TenantStatusEnum {

    NORMAL(0, "正常"),
    FROZEN(1, "冻结"),
    EXPIRED(2, "过期");

    private final int code;
    private final String desc;

    TenantStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}