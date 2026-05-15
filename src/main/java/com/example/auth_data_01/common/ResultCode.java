package com.example.auth_data_01.common;

public class ResultCode {

    public static final int SUCCESS = 200;
    public static final int FAIL = 500;

    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;

    public static final String MSG_SUCCESS = "操作成功";
    public static final String MSG_FAIL = "操作失败";
    public static final String MSG_UNAUTHORIZED = "未登录或Token已过期";
    public static final String MSG_FORBIDDEN = "无权访问该接口";
}