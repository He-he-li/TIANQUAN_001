package com.example.auth_data_01.controller;

import com.example.auth_data_01.annotation.RequireAdminType;
import com.example.auth_data_01.common.PageResult;
import com.example.auth_data_01.common.Result;
import com.example.auth_data_01.generator.domain.SysLoginLog;
import com.example.auth_data_01.generator.domain.SysOperLog;
import com.example.auth_data_01.generator.service.SysLoginLogService;
import com.example.auth_data_01.generator.service.SysOperLogService;
import com.example.auth_data_01.util.ExcelExportUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/log")
@RequiredArgsConstructor
public class LogController {

    private final SysLoginLogService loginLogService;
    private final SysOperLogService operLogService;
    private final ExcelExportUtil excelExportUtil;

    @GetMapping("/login/list")
    @RequireAdminType(3)
    public Result<PageResult<SysLoginLog>> loginList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<SysLoginLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysLoginLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysLoginLog::getLoginTime);

        Page<SysLoginLog> result = loginLogService.page(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/login/export")
    @RequireAdminType(3)
    public ResponseEntity<byte[]> exportLoginLog() throws IOException {
        List<SysLoginLog> logs = loginLogService.list();

        String[] headers = {"ID", "租户ID", "用户ID", "用户名", "IP地址", "状态", "消息", "登录时间"};
        String[] fields = {"id", "tenantId", "userId", "username", "ipaddr", "status", "msg", "loginTime"};

        List<Map<String, Object>> data = logs.stream().map(log -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", log.getId());
            map.put("tenantId", log.getTenantId());
            map.put("userId", log.getUserId());
            map.put("username", log.getUsername());
            map.put("ipaddr", log.getIpaddr());
            map.put("status", log.getStatus() == 0 ? "成功" : "失败");
            map.put("msg", log.getMsg());
            map.put("loginTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(log.getLoginTime()));
            return map;
        }).collect(Collectors.toList());

        byte[] excelData = excelExportUtil.exportToExcel(data, headers, fields);

        HttpHeaders headers_response = new HttpHeaders();
        headers_response.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers_response.setContentDispositionFormData("attachment", "login_log.xlsx");

        return ResponseEntity.ok().headers(headers_response).body(excelData);
    }

    @GetMapping("/oper/list")
    @RequireAdminType(3)
    public Result<PageResult<SysOperLog>> operList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<SysOperLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysOperLog::getOperTime);

        Page<SysOperLog> result = operLogService.page(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/oper/detail")
    @RequireAdminType(3)
    public Result<SysOperLog> operDetail(@RequestParam Long id) {
        return Result.success(operLogService.getById(id));
    }

    @GetMapping("/oper/export")
    @RequireAdminType(3)
    public ResponseEntity<byte[]> exportOperLog() throws IOException {
        List<SysOperLog> logs = operLogService.list();

        String[] headers = {"ID", "租户ID", "用户ID", "用户名", "IP地址", "操作类型", "操作内容", "操作时间"};
        String[] fields = {"id", "tenantId", "userId", "username", "ipaddr", "operType", "operContent", "operTime"};

        List<Map<String, Object>> data = logs.stream().map(log -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", log.getId());
            map.put("tenantId", log.getTenantId());
            map.put("userId", log.getUserId());
            map.put("username", log.getUsername());
            map.put("ipaddr", log.getIpaddr());
            map.put("operType", log.getOperType());
            map.put("operContent", log.getOperContent());
            map.put("operTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(log.getOperTime()));
            return map;
        }).collect(Collectors.toList());

        byte[] excelData = excelExportUtil.exportToExcel(data, headers, fields);

        HttpHeaders headers_response = new HttpHeaders();
        headers_response.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers_response.setContentDispositionFormData("attachment", "oper_log.xlsx");

        return ResponseEntity.ok().headers(headers_response).body(excelData);
    }
}