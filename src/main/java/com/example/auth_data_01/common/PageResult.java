package com.example.auth_data_01.common;

import lombok.Data;

@Data
public class PageResult<T> {
    private Long total;
    private java.util.List<T> rows;

    public PageResult(Long total, java.util.List<T> rows) {
        this.total = total;
        this.rows = rows;
    }
}