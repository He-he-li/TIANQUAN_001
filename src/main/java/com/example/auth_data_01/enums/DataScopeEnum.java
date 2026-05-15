package com.example.auth_data_01.enums;

import lombok.Getter;

@Getter
public enum DataScopeEnum {

    ALL(1, "全部数据"),
    DEPT_AND_CHILD(2, "本部门及下级"),
    DEPT(3, "本部门"),
    SELF(4, "仅本人"),
    CUSTOM(5, "自定义");

    private final int code;
    private final String desc;

    DataScopeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}