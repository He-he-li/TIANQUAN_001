package com.example.auth_data_01.enums;

import lombok.Getter;

@Getter
public enum OperTypeEnum {

    ADD("新增", "新增"),
    EDIT("修改", "修改"),
    DELETE("删除", "删除"),
    EXPORT("导出", "导出"),
    LOGIN("登录", "登录"),
    LOGOUT("登出", "登出"),
    OTHER("其他", "其他");

    private final String code;
    private final String desc;

    OperTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}