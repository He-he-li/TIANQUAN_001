package com.example.auth_data_01.dto;

import lombok.Data;
import java.util.List;

@Data
public class UserAddRequest {
    private Long userId;
    private String username;
    private String password;
    private Long orgId;
    private Integer status;
    private List<Long> roleIds;
}