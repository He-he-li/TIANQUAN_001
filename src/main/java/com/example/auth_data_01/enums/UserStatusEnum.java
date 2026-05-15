package com.example.auth_data_01.enums;

import lombok.Getter;

@Getter
public enum UserStatusEnum {

    NORMAL(0, "正常"),
    DISABLED(1, "停用"),
    LOCKED(2, "锁定");

    private final int code;
    private final String desc;

    UserStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}