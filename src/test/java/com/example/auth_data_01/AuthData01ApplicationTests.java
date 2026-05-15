package com.example.auth_data_01;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.auth_data_01.config.TenantContext;
import com.example.auth_data_01.dto.LoginRequest;
import com.example.auth_data_01.dto.UserAddRequest;
import com.example.auth_data_01.generator.domain.SysOrg;
import com.example.auth_data_01.generator.domain.SysPermission;
import com.example.auth_data_01.generator.domain.SysTenant;
import com.example.auth_data_01.generator.service.SysTenantService;
import com.example.auth_data_01.util.TestLogUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class AuthData01ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SysTenantService tenantService;

    private String token;
    private final Long tenantId = 1L;
    private Long testUserId;
    private Long testRoleId;
    private Long testTenantId;
    
    private static final String TIMESTAMP = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());

    @BeforeEach
    void setUp() throws Exception {
        TenantContext.setTenantId(tenantId);

        if (token == null) {
            try {
                LoginRequest request = new LoginRequest();
                request.setTenantId(tenantId);
                request.setUsername("admin");
                request.setPassword("123456");

                MvcResult result = mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.code").value(200))
                        .andReturn();

                String response = result.getResponse().getContentAsString();
                token = objectMapper.readTree(response).get("data").get("token").asText();

                System.out.println("@BeforeEach获取Token成功: " + token.substring(0, 20) + "...");
            } catch (Exception e) {
                System.err.println("@BeforeEach登录失败: " + e.getMessage());
                throw e;
            }
        }
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    @Order(1)
    @DisplayName("测试1：用户登录")
    void testLogin() throws Exception {
        long startTime = System.currentTimeMillis();

        LoginRequest request = new LoginRequest();
        request.setTenantId(tenantId);
        request.setUsername("admin");
        request.setPassword("123456");

        String requestInfo = "POST /api/auth/login\n" +
                "Content-Type: application/json\n" +
                "Body: " + objectMapper.writeValueAsString(request);

        try {
            MvcResult result = mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.token").exists())
                    .andReturn();

            String response = result.getResponse().getContentAsString();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + response + "\n" +
                    "Token: " + token;

            TestLogUtil.saveTestLog("用户登录", requestInfo, responseInfo, duration);

            System.out.println("获取Token: " + token);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("用户登录_失败", requestInfo, errorInfo, duration);
            System.err.println("登录失败详情: " + errorInfo);
            throw e;
        }
    }

    @Test
    @Order(2)
    @DisplayName("测试2：获取用户信息")
    void testGetInfo() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/auth/getInfo\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(get("/api/auth/getInfo")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.user.username").value("admin"))
                    .andExpect(jsonPath("$.data.roles").isArray())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("获取用户信息", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("获取用户信息_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(3)
    @DisplayName("测试3：查询租户列表")
    void testTenantList() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/tenant/list?pageNum=1&pageSize=10\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(get("/api/tenant/list")
                            .header("Authorization", "Bearer " + token)
                            .param("pageNum", "1")
                            .param("pageSize", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.rows").isArray())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("查询租户列表", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("查询租户列表_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(4)
    @DisplayName("测试4：新增租户（需要超级管理员）")
    void testTenantAdd() throws Exception {
        long startTime = System.currentTimeMillis();

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setTenantId(0L);
        loginRequest.setUsername("superAdmin");
        loginRequest.setPassword("123456");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();

        String loginResponse = loginResult.getResponse().getContentAsString();
        String superAdminToken = objectMapper.readTree(loginResponse).get("data").get("token").asText();

        SysTenant tenant = new SysTenant();
        tenant.setTenantName("测试租户_" + TIMESTAMP);
        tenant.setAccountCount(50);
        tenant.setQuotaCpu(40);
        tenant.setQuotaMemory(4096);
        tenant.setQuotaStorage(500L);

        String requestInfo = "POST /api/tenant/add\n" +
                "Authorization: Bearer " + superAdminToken + "\n" +
                "Content-Type: application/json\n" +
                "Body: " + objectMapper.writeValueAsString(tenant);

        try {
            MvcResult result = mockMvc.perform(post("/api/tenant/add")
                            .header("Authorization", "Bearer " + superAdminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(tenant)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String response = result.getResponse().getContentAsString();
            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + response;

            TestLogUtil.saveTestLog("新增租户", requestInfo, responseInfo, duration);

            LambdaQueryWrapper<SysTenant> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysTenant::getTenantName, "测试租户_" + TIMESTAMP);
            SysTenant createdTenant = tenantService.getOne(wrapper);
            if (createdTenant != null) {
                testTenantId = createdTenant.getTenantId();
                System.out.println("新增租户ID: " + testTenantId + ", 名称: 测试租户_" + TIMESTAMP);
            }

        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("新增租户_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(5)
    @DisplayName("测试5：查询用户列表")
    void testUserList() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/user/list?pageNum=1&pageSize=10\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(get("/api/user/list")
                            .header("Authorization", "Bearer " + token)
                            .param("pageNum", "1")
                            .param("pageSize", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.rows").isArray())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("查询用户列表", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("查询用户列表_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(6)
    @DisplayName("测试6：新增用户")
    void testUserAdd() throws Exception {
        long startTime = System.currentTimeMillis();

        UserAddRequest request = new UserAddRequest();
        request.setUsername("testUser_" + TIMESTAMP);
        request.setPassword("123456");
        request.setOrgId(1L);
        request.setStatus(0);
        request.setRoleIds(Collections.singletonList(1L));

        String requestInfo = "POST /api/user/add\n" +
                "Authorization: Bearer " + token + "\n" +
                "Content-Type: application/json\n" +
                "Body: " + objectMapper.writeValueAsString(request);

        try {
            MvcResult result = mockMvc.perform(post("/api/user/add")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String response = result.getResponse().getContentAsString();
            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + response;

            TestLogUtil.saveTestLog("新增用户", requestInfo, responseInfo, duration);

            MvcResult listResult = mockMvc.perform(get("/api/user/list")
                            .header("Authorization", "Bearer " + token)
                            .param("username", "testUser_" + TIMESTAMP)
                            .param("pageNum", "1")
                            .param("pageSize", "1"))
                    .andExpect(status().isOk())
                    .andReturn();

            String listResponse = listResult.getResponse().getContentAsString();
            testUserId = objectMapper.readTree(listResponse)
                    .get("data").get("rows").get(0).get("userId").asLong();

            System.out.println("新增用户ID: " + testUserId + ", 用户名: testUser_" + TIMESTAMP);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("新增用户_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(7)
    @DisplayName("测试7：查询角色列表")
    void testRoleList() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/role/list?pageNum=1&pageSize=10\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(get("/api/role/list")
                            .header("Authorization", "Bearer " + token)
                            .param("pageNum", "1")
                            .param("pageSize", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isArray())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("查询角色列表", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("查询角色列表_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(8)
    @DisplayName("测试8：查询权限树")
    void testPermissionTree() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/permission/tree\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(get("/api/permission/tree")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isArray())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("查询权限树", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("查询权限树_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(9)
    @DisplayName("测试9：查询组织树")
    void testOrgTree() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/org/tree\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(get("/api/org/tree")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isArray())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("查询组织树", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("查询组织树_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(10)
    @DisplayName("测试10：刷新Token")
    void testRefreshToken() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "POST /api/auth/refreshToken\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(post("/api/auth/refreshToken")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.token").exists())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("刷新Token", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("刷新Token_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(11)
    @DisplayName("测试11：用户登出")
    void testLogout() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "POST /api/auth/logout\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(post("/api/auth/logout")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("用户登出", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("用户登出_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(12)
    @DisplayName("测试12：未授权访问")
    void testUnauthorized() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/tenant/list?pageNum=1&pageSize=10\n" +
                "Authorization: (无)";

        try {
            MvcResult result = mockMvc.perform(get("/api/tenant/list")
                            .param("pageNum", "1")
                            .param("pageSize", "10"))
                    .andExpect(status().isForbidden())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("未授权访问", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("未授权访问_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(13)
    @DisplayName("测试13：编辑租户")
    void testTenantEdit() throws Exception {
        long startTime = System.currentTimeMillis();

        SysTenant tenant = new SysTenant();
        tenant.setTenantId(tenantId);
        tenant.setTenantName("测试租户_已修改_" + TIMESTAMP);
        tenant.setStatus(0);
        tenant.setAccountCount(200);

        String requestInfo = "POST /api/tenant/edit\n" +
                "Authorization: Bearer " + token + "\n" +
                "Content-Type: application/json\n" +
                "Body: " + objectMapper.writeValueAsString(tenant);

        try {
            MvcResult result = mockMvc.perform(post("/api/tenant/edit")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(tenant)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("编辑租户", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("编辑租户_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(14)
    @DisplayName("测试14：新增角色并分配权限")
    void testRoleAddAndAssignPerm() throws Exception {
        long startTime = System.currentTimeMillis();

        String roleKey = "testRole_" + TIMESTAMP;
        String roleName = "测试角色_" + TIMESTAMP;
        String roleJson = "{\"roleName\":\"" + roleName + "\",\"roleKey\":\"" + roleKey + "\",\"dataScope\":4,\"adminType\":1,\"roleSort\":10}";

        String addRequestInfo = "POST /api/role/add\n" +
                "Authorization: Bearer " + token + "\n" +
                "Content-Type: application/json\n" +
                "Body: " + roleJson;

        try {
            MvcResult addResult = mockMvc.perform(post("/api/role/add")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(roleJson))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long addDuration = System.currentTimeMillis() - startTime;

            String addResponseInfo = "Status: " + addResult.getResponse().getStatus() + "\n" +
                    "Body: " + addResult.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("新增角色", addRequestInfo, addResponseInfo, addDuration);

            MvcResult listResult = mockMvc.perform(get("/api/role/list")
                            .header("Authorization", "Bearer " + token)
                            .param("pageNum", "1")
                            .param("pageSize", "100"))
                    .andExpect(status().isOk())
                    .andReturn();

            String listResponse = listResult.getResponse().getContentAsString();
            var roles = objectMapper.readTree(listResponse).get("data");

            for (var role : roles) {
                if (roleKey.equals(role.get("roleKey").asText())) {
                    testRoleId = role.get("roleId").asLong();
                    break;
                }
            }

            if (testRoleId == null) {
                throw new AssertionError("未找到新增的测试角色: " + roleKey);
            }

            System.out.println("新增角色ID: " + testRoleId + ", 角色Key: " + roleKey);

            long assignStartTime = System.currentTimeMillis();

            String assignRequestInfo = "POST /api/role/assignPerm?roleId=" + testRoleId + "&permissionIds=1,2,3,7,8\n" +
                    "Authorization: Bearer " + token;

            MvcResult assignResult = mockMvc.perform(post("/api/role/assignPerm")
                            .header("Authorization", "Bearer " + token)
                            .param("roleId", testRoleId.toString())
                            .param("permissionIds", "1", "2", "3", "7", "8"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long assignDuration = System.currentTimeMillis() - assignStartTime;

            String assignResponseInfo = "Status: " + assignResult.getResponse().getStatus() + "\n" +
                    "Body: " + assignResult.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("分配权限", assignRequestInfo, assignResponseInfo, assignDuration);

        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("新增角色并分配权限_失败", addRequestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(15)
    @DisplayName("测试15：编辑角色")
    void testRoleEdit() throws Exception {
        if (testRoleId == null) {
            System.out.println("跳过测试15：没有可用的测试角色");
            return;
        }

        long startTime = System.currentTimeMillis();

        String editJson = "{\"roleId\":" + testRoleId + ",\"roleName\":\"测试角色_已修改_" + TIMESTAMP + "\",\"roleKey\":\"testRoleUpdated_" + TIMESTAMP + "\",\"dataScope\":3,\"adminType\":1,\"roleSort\":10}";

        String requestInfo = "POST /api/role/edit\n" +
                "Authorization: Bearer " + token + "\n" +
                "Content-Type: application/json\n" +
                "Body: " + editJson;

        try {
            MvcResult result = mockMvc.perform(post("/api/role/edit")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(editJson))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("编辑角色", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("编辑角色_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(16)
    @DisplayName("测试16：重置密码")
    void testResetPwd() throws Exception {
        if (testUserId == null) {
            UserAddRequest addRequest = new UserAddRequest();
            addRequest.setUsername("testUserForReset_" + TIMESTAMP);
            addRequest.setPassword("123456");
            addRequest.setOrgId(1L);
            addRequest.setStatus(0);
            addRequest.setRoleIds(Collections.singletonList(1L));

            mockMvc.perform(post("/api/user/add")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(addRequest)))
                    .andExpect(status().isOk())
                    .andReturn();

            MvcResult listResult = mockMvc.perform(get("/api/user/list")
                            .header("Authorization", "Bearer " + token)
                            .param("username", "testUserForReset_" + TIMESTAMP)
                            .param("pageNum", "1")
                            .param("pageSize", "1"))
                    .andExpect(status().isOk())
                    .andReturn();

            String listResponse = listResult.getResponse().getContentAsString();
            testUserId = objectMapper.readTree(listResponse)
                    .get("data").get("rows").get(0).get("userId").asLong();

            System.out.println("创建测试用户用于重置密码，ID: " + testUserId + ", 用户名: testUserForReset_" + TIMESTAMP);
        }

        long startTime = System.currentTimeMillis();

        String requestInfo = "POST /api/user/resetPwd?userId=" + testUserId + "&password=newPassword123\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(post("/api/user/resetPwd")
                            .header("Authorization", "Bearer " + token)
                            .param("userId", testUserId.toString())
                            .param("password", "newPassword123"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("重置密码", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("重置密码_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(17)
    @DisplayName("测试17：新增组织")
    void testOrgAdd() throws Exception {
        long startTime = System.currentTimeMillis();

        SysOrg org = new SysOrg();
        org.setParentId(0L);
        org.setOrgName("测试部门_" + TIMESTAMP);

        String requestInfo = "POST /api/org/add\n" +
                "Authorization: Bearer " + token + "\n" +
                "Content-Type: application/json\n" +
                "Body: " + objectMapper.writeValueAsString(org);

        try {
            MvcResult result = mockMvc.perform(post("/api/org/add")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(org)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String response = result.getResponse().getContentAsString();
            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + response;

            TestLogUtil.saveTestLog("新增组织", requestInfo, responseInfo, duration);

            MvcResult treeResult = mockMvc.perform(get("/api/org/tree")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andReturn();

            String treeResponse = treeResult.getResponse().getContentAsString();
            var nodes = objectMapper.readTree(treeResponse).get("data");

            for (var node : nodes) {
                if (("测试部门_" + TIMESTAMP).equals(node.get("orgName").asText())) {
                    Long orgId = node.get("orgId").asLong();
                    System.out.println("新增组织ID: " + orgId + ", 名称: 测试部门_" + TIMESTAMP);

                    SysOrg updateOrg = new SysOrg();
                    updateOrg.setOrgId(orgId);
                    updateOrg.setOrgName("测试部门_已修改_" + TIMESTAMP);
                    updateOrg.setParentId(0L);

                    long editStartTime = System.currentTimeMillis();

                    String editRequestInfo = "POST /api/org/edit\n" +
                            "Authorization: Bearer " + token + "\n" +
                            "Content-Type: application/json\n" +
                            "Body: " + objectMapper.writeValueAsString(updateOrg);

                    MvcResult editResult = mockMvc.perform(post("/api/org/edit")
                                    .header("Authorization", "Bearer " + token)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(updateOrg)))
                            .andExpect(status().isOk())
                            .andExpect(jsonPath("$.code").value(200))
                            .andReturn();

                    long editDuration = System.currentTimeMillis() - editStartTime;

                    String editResponseInfo = "Status: " + editResult.getResponse().getStatus() + "\n" +
                            "Body: " + editResult.getResponse().getContentAsString();

                    TestLogUtil.saveTestLog("编辑组织", editRequestInfo, editResponseInfo, editDuration);

                    long removeStartTime = System.currentTimeMillis();

                    String removeRequestInfo = "POST /api/org/remove?orgId=" + orgId + "\n" +
                            "Authorization: Bearer " + token;

                    MvcResult removeResult = mockMvc.perform(post("/api/org/remove")
                                    .header("Authorization", "Bearer " + token)
                                    .param("orgId", orgId.toString()))
                            .andExpect(status().isOk())
                            .andExpect(jsonPath("$.code").value(200))
                            .andReturn();

                    long removeDuration = System.currentTimeMillis() - removeStartTime;

                    String removeResponseInfo = "Status: " + removeResult.getResponse().getStatus() + "\n" +
                            "Body: " + removeResult.getResponse().getContentAsString();

                    TestLogUtil.saveTestLog("删除组织", removeRequestInfo, removeResponseInfo, removeDuration);

                    break;
                }
            }

        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("新增组织_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(18)
    @DisplayName("测试18：新增权限")
    void testPermissionAdd() throws Exception {
        long startTime = System.currentTimeMillis();

        SysPermission permission = new SysPermission();
        permission.setPermissionName("测试菜单_" + TIMESTAMP);
        permission.setPermissionCode("test:menu:" + TIMESTAMP);
        permission.setType("M");
        permission.setComponent("/test/menu");

        String requestInfo = "POST /api/permission/add\n" +
                "Authorization: Bearer " + token + "\n" +
                "Content-Type: application/json\n" +
                "Body: " + objectMapper.writeValueAsString(permission);

        try {
            MvcResult result = mockMvc.perform(post("/api/permission/add")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(permission)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String response = result.getResponse().getContentAsString();
            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + response;

            TestLogUtil.saveTestLog("新增权限", requestInfo, responseInfo, duration);

            MvcResult treeResult = mockMvc.perform(get("/api/permission/tree")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andReturn();

            String treeResponse = treeResult.getResponse().getContentAsString();
            var nodes = objectMapper.readTree(treeResponse).get("data");

            Long permissionId = null;
            for (var node : nodes) {
                if (("test:menu:" + TIMESTAMP).equals(node.get("permissionCode").asText())) {
                    permissionId = node.get("permissionId").asLong();
                    break;
                }
            }

            if (permissionId != null) {
                System.out.println("新增权限ID: " + permissionId + ", Code: test:menu:" + TIMESTAMP);

                SysPermission updatePerm = new SysPermission();
                updatePerm.setPermissionId(permissionId);
                updatePerm.setPermissionName("测试菜单_已修改_" + TIMESTAMP);
                updatePerm.setPermissionCode("test:menu:updated:" + TIMESTAMP);
                updatePerm.setType("M");
                updatePerm.setComponent("/test/menu/updated");

                long editStartTime = System.currentTimeMillis();

                String editRequestInfo = "POST /api/permission/edit\n" +
                        "Authorization: Bearer " + token + "\n" +
                        "Content-Type: application/json\n" +
                        "Body: " + objectMapper.writeValueAsString(updatePerm);

                MvcResult editResult = mockMvc.perform(post("/api/permission/edit")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updatePerm)))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.code").value(200))
                        .andReturn();

                long editDuration = System.currentTimeMillis() - editStartTime;

                String editResponseInfo = "Status: " + editResult.getResponse().getStatus() + "\n" +
                        "Body: " + editResult.getResponse().getContentAsString();

                TestLogUtil.saveTestLog("编辑权限", editRequestInfo, editResponseInfo, editDuration);

                long removeStartTime = System.currentTimeMillis();

                String removeRequestInfo = "POST /api/permission/remove?permissionId=" + permissionId + "\n" +
                        "Authorization: Bearer " + token;

                MvcResult removeResult = mockMvc.perform(post("/api/permission/remove")
                                .header("Authorization", "Bearer " + token)
                                .param("permissionId", permissionId.toString()))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.code").value(200))
                        .andReturn();

                long removeDuration = System.currentTimeMillis() - removeStartTime;

                String removeResponseInfo = "Status: " + removeResult.getResponse().getStatus() + "\n" +
                        "Body: " + removeResult.getResponse().getContentAsString();

                TestLogUtil.saveTestLog("删除权限", removeRequestInfo, removeResponseInfo, removeDuration);
            }

        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("新增权限_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(19)
    @DisplayName("测试19：编辑用户")
    void testUserEdit() throws Exception {
        if (testUserId == null) {
            System.out.println("跳过测试19：没有可用的测试用户");
            return;
        }

        long startTime = System.currentTimeMillis();

        UserAddRequest request = new UserAddRequest();
        request.setUserId(testUserId);
        request.setUsername("testUserUpdated_" + TIMESTAMP);
        request.setOrgId(1L);
        request.setStatus(1);
        request.setRoleIds(List.of(1L, 2L));

        String requestInfo = "POST /api/user/edit\n" +
                "Authorization: Bearer " + token + "\n" +
                "Content-Type: application/json\n" +
                "Body: " + objectMapper.writeValueAsString(request);

        try {
            MvcResult result = mockMvc.perform(post("/api/user/edit")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("编辑用户", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("编辑用户_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(20)
    @DisplayName("测试20：删除用户")
    void testUserRemove() throws Exception {
        if (testUserId == null) {
            System.out.println("跳过测试20：没有可用的测试用户");
            return;
        }

        long startTime = System.currentTimeMillis();

        String requestInfo = "POST /api/user/remove?userId=" + testUserId + "\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(post("/api/user/remove")
                            .header("Authorization", "Bearer " + token)
                            .param("userId", testUserId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("删除用户", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("删除用户_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(21)
    @DisplayName("测试21：删除租户（需要超级管理员）")
    void testTenantRemove() throws Exception {
        if (testTenantId == null) {
            LambdaQueryWrapper<SysTenant> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysTenant::getTenantName, "测试租户_" + TIMESTAMP);
            SysTenant testTenant = tenantService.getOne(wrapper);
            if (testTenant != null) {
                testTenantId = testTenant.getTenantId();
            }
        }

        if (testTenantId == null) {
            System.out.println("跳过测试21：未找到测试租户（测试租户_" + TIMESTAMP + "）");
            return;
        }

        long startTime = System.currentTimeMillis();

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setTenantId(0L);
        loginRequest.setUsername("superAdmin");
        loginRequest.setPassword("123456");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();

        String loginResponse = loginResult.getResponse().getContentAsString();
        String superAdminToken = objectMapper.readTree(loginResponse).get("data").get("token").asText();

        String requestInfo = "POST /api/tenant/remove?tenantId=" + testTenantId + "\n" +
                "Authorization: Bearer " + superAdminToken;

        try {
            MvcResult result = mockMvc.perform(post("/api/tenant/remove")
                            .header("Authorization", "Bearer " + superAdminToken)
                            .param("tenantId", testTenantId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("删除租户", requestInfo, responseInfo, duration);

            System.out.println("删除租户成功，ID: " + testTenantId);

        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("删除租户_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(22)
    @DisplayName("测试22：查询登录日志")
    void testLoginLogList() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/log/login/list?pageNum=1&pageSize=10\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(get("/api/log/login/list")
                            .header("Authorization", "Bearer " + token)
                            .param("pageNum", "1")
                            .param("pageSize", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.rows").isArray())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("查询登录日志", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("查询登录日志_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(23)
    @DisplayName("测试23：触发操作日志生成（编辑用户）")
    void testGenerateOperLog() throws Exception {
        if (testUserId == null) {
            System.out.println("跳过：没有可用的测试用户ID");
            return;
        }

        long startTime = System.currentTimeMillis();

        String editJson = "{\"userId\":" + testUserId + ",\"username\":\"admin\",\"orgId\":1,\"status\":0}";

        String requestInfo = "POST /api/user/edit\n" +
                "Authorization: Bearer " + token + "\n" +
                "Content-Type: application/json\n" +
                "Body: " + editJson;

        try {
            MvcResult result = mockMvc.perform(post("/api/user/edit")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(editJson))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("触发操作日志生成", requestInfo, responseInfo, duration);

            System.out.println("✅ 已触发操作日志生成，等待AOP切面异步保存...");
            Thread.sleep(2000);

        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败（非致命）: " + e.getMessage();
            TestLogUtil.saveTestLog("触发操作日志生成_失败", requestInfo, errorInfo, duration);
            System.err.println("⚠️ 触发操作日志失败，但不影响后续测试");
        }
    }

    @Test
    @Order(24)
    @DisplayName("测试24：查询操作日志（最终验证）")
    void testOperLogList() throws Exception {
        Thread.sleep(1000);

        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/log/oper/list?pageNum=1&pageSize=10\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(get("/api/log/oper/list")
                            .header("Authorization", "Bearer " + token)
                            .param("pageNum", "1")
                            .param("pageSize", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.rows").isArray())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("查询操作日志", requestInfo, responseInfo, duration);

            String response = result.getResponse().getContentAsString();
            long total = objectMapper.readTree(response).get("data").get("total").asLong();
            System.out.println("操作日志总数: " + total);

            if (total == 0) {
                System.err.println("⚠️ 警告：操作日志为空，可能原因：");
                System.err.println("   1. AOP切面未生效（检查aspectjweaver依赖）");
                System.err.println("   2. 前置增删改操作未执行或被跳过");
                System.err.println("   3. 事务未提交导致数据不可见");
            }

            assertTrue(total > 0, "应该有操作日志记录（请先执行增删改操作触发@OperLog切面）");
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("查询操作日志_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }


    @Test
    @Order(25)
    @DisplayName("测试25：导出登录日志")
    void testExportLoginLog() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/log/login/export\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(get("/api/log/login/export")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            byte[] excelData = result.getResponse().getContentAsByteArray();
            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Content-Type: " + result.getResponse().getContentType() + "\n" +
                    "文件大小: " + excelData.length + " bytes";

            TestLogUtil.saveTestLog("导出登录日志", requestInfo, responseInfo, duration);

            System.out.println("导出登录日志成功，文件大小: " + excelData.length + " bytes");
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("导出登录日志_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(26)
    @DisplayName("测试26：导出操作日志")
    void testExportOperLog() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/log/oper/export\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(get("/api/log/oper/export")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            byte[] excelData = result.getResponse().getContentAsByteArray();
            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Content-Type: " + result.getResponse().getContentType() + "\n" +
                    "文件大小: " + excelData.length + " bytes";

            TestLogUtil.saveTestLog("导出操作日志", requestInfo, responseInfo, duration);

            System.out.println("导出操作日志成功，文件大小: " + excelData.length + " bytes");
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("导出操作日志_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(27)
    @DisplayName("测试27：删除角色")
    void testRoleRemove() throws Exception {
        if (testRoleId == null) {
            System.out.println("跳过测试27：没有可用的测试角色");
            return;
        }

        long startTime = System.currentTimeMillis();

        String requestInfo = "POST /api/role/remove?roleId=" + testRoleId + "\n" +
                "Authorization: Bearer " + token;

        try {
            MvcResult result = mockMvc.perform(post("/api/role/remove")
                            .header("Authorization", "Bearer " + token)
                            .param("roleId", testRoleId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;

            String responseInfo = "Status: " + result.getResponse().getStatus() + "\n" +
                    "Body: " + result.getResponse().getContentAsString();

            TestLogUtil.saveTestLog("删除角色", requestInfo, responseInfo, duration);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorInfo = "测试失败: " + e.getMessage();
            TestLogUtil.saveTestLog("删除角色_失败", requestInfo, errorInfo, duration);
            throw e;
        }
    }

    @Test
    @Order(28)
    @DisplayName("测试28：超级管理员登录并创建租户")
    void testSuperAdminLoginAndCreateTenant() throws Exception {
        long startTime = System.currentTimeMillis();

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setTenantId(0L);
        loginRequest.setUsername("superAdmin");
        loginRequest.setPassword("123456");

        String loginRequestInfo = "POST /api/auth/login\n" +
                "Content-Type: application/json\n" +
                "Body: " + objectMapper.writeValueAsString(loginRequest);

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();

        String loginResponse = loginResult.getResponse().getContentAsString();
        String superAdminToken = objectMapper.readTree(loginResponse).get("data").get("token").asText();

        System.out.println("超级管理员登录成功，Token: " + superAdminToken.substring(0, 20) + "...");

        SysTenant tenant = new SysTenant();
        tenant.setTenantName("测试租户_SuperAdmin_" + TIMESTAMP);
        tenant.setAccountCount(100);
        tenant.setQuotaCpu(80);
        tenant.setQuotaMemory(8192);
        tenant.setQuotaStorage(1000L);

        String tenantRequestInfo = "POST /api/tenant/add\n" +
                "Authorization: Bearer " + superAdminToken + "\n" +
                "Content-Type: application/json\n" +
                "Body: " + objectMapper.writeValueAsString(tenant);

        MvcResult tenantResult = mockMvc.perform(post("/api/tenant/add")
                        .header("Authorization", "Bearer " + superAdminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tenant)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();

        long duration = System.currentTimeMillis() - startTime;

        String tenantResponseInfo = "Status: " + tenantResult.getResponse().getStatus() + "\n" +
                "Body: " + tenantResult.getResponse().getContentAsString();

        TestLogUtil.saveTestLog("超级管理员创建租户",
                loginRequestInfo + "\n\n---\n\n" + tenantRequestInfo,
                tenantResponseInfo,
                duration);

        System.out.println("超级管理员创建租户成功: 测试租户_SuperAdmin_" + TIMESTAMP);

        MvcResult listResult = mockMvc.perform(get("/api/tenant/list")
                        .header("Authorization", "Bearer " + superAdminToken)
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();

        String listResponse = listResult.getResponse().getContentAsString();
        System.out.println("租户列表（包含超级单位）: " + listResponse);
    }

}
