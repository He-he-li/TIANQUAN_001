package com.example.auth_data_01.dto;

import lombok.Data;
import java.util.List;

@Data
public class LoginResponse {
    private String token;
    private String refreshToken;
    private String expireTime;
    private UserInfo userInfo;
    private List<String> roles;
    private List<String> permissions;

    @Data
    public static class UserInfo {
        private Long userId;
        private String username;
        private Long orgId;
        private Integer status;
    }
}