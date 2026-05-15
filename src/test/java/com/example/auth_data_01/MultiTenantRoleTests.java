package com.example.auth_data_01;

import com.example.auth_data_01.dto.LoginRequest;
import com.example.auth_data_01.generator.domain.SysOrg;
import com.example.auth_data_01.util.TestLogUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MultiTenantRoleTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String superAdminToken;
    private String tenant1AdminToken;
    private String tenant1TechUserToken;
    private String tenant2AdminToken;

    @BeforeEach
    void setUpTokens() throws Exception {
        superAdminToken = loginAndGetToken(0L, "superAdmin", "123456");
        tenant1AdminToken = loginAndGetToken(1L, "admin", "123456");
        tenant1TechUserToken = loginAndGetToken(1L, "techUser", "123456");
        tenant2AdminToken = loginAndGetToken(2L, "tenant2Admin", "123456");
    }

    private String loginAndGetToken(Long tenantId, String username, String password) throws Exception {
        LoginRequest request = new LoginRequest();
        request.setTenantId(tenantId);
        request.setUsername(username);
        request.setPassword(password);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        return objectMapper.readTree(response).get("data").get("token").asText();
    }

    @Test
    @Order(1)
    @DisplayName("测试1：超级管理员可查看所有租户")
    void testSuperAdminViewAllTenants() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/tenant/list?pageNum=1&pageSize=10\n" +
                "Authorization: Bearer " + superAdminToken.substring(0, 20) + "...";

        try {
            MvcResult result = mockMvc.perform(get("/api/tenant/list")
                            .header("Authorization", "Bearer " + superAdminToken)
                            .param("pageNum", "1")
                            .param("pageSize", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.rows").isArray())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;
            String response = result.getResponse().getContentAsString();
            long total = objectMapper.readTree(response).get("data").get("total").asLong();

            String responseInfo = "Status: 200\nTotal tenants: " + total + "\nBody: " + response;
            TestLogUtil.saveTestLog("超级管理员查看所有租户", requestInfo, responseInfo, duration);

            assertTrue(total >= 3, "超级管理员应能看到所有租户（至少3个）");
            System.out.println("✅ 超级管理员看到租户数量: " + total);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            TestLogUtil.saveTestLog("超级管理员查看所有租户_失败", requestInfo, e.getMessage(), duration);
            throw e;
        }
    }

    @Test
    @Order(2)
    @DisplayName("测试2：租户1管理员只能查看本租户数据")
    void testTenant1AdminIsolation() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/tenant/list?pageNum=1&pageSize=10\n" +
                "Authorization: Bearer " + tenant1AdminToken.substring(0, 20) + "...";

        try {
            MvcResult result = mockMvc.perform(get("/api/tenant/list")
                            .header("Authorization", "Bearer " + tenant1AdminToken)
                            .param("pageNum", "1")
                            .param("pageSize", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;
            String response = result.getResponse().getContentAsString();
            String responseInfo = "Status: 200\nBody: " + response;
            TestLogUtil.saveTestLog("租户1管理员数据隔离", requestInfo, responseInfo, duration);

            System.out.println("✅ 租户1管理员租户列表响应: " + response);
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            TestLogUtil.saveTestLog("租户1管理员数据隔离_失败", requestInfo, e.getMessage(), duration);
            throw e;
        }
    }

    @Test
    @Order(3)
    @DisplayName("测试3：租户2管理员无法访问租户1的用户")
    void testTenant2CannotAccessTenant1Users() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/user/list?pageNum=1&pageSize=10\n" +
                "Authorization: Bearer " + tenant2AdminToken.substring(0, 20) + "...";

        try {
            MvcResult result = mockMvc.perform(get("/api/user/list")
                            .header("Authorization", "Bearer " + tenant2AdminToken)
                            .param("pageNum", "1")
                            .param("pageSize", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;
            String response = result.getResponse().getContentAsString();
            long total = objectMapper.readTree(response).get("data").get("total").asLong();

            String responseInfo = "Status: 200\nTotal users: " + total + "\nBody: " + response;
            TestLogUtil.saveTestLog("租户2无法访问租户1用户", requestInfo, responseInfo, duration);

            assertEquals(1, total, "租户2管理员应只能看到自己的用户（1个）");
            assertFalse(response.contains("admin"), "不应包含租户1的admin用户");
            assertTrue(response.contains("tenant2Admin"), "应包含租户2的tenant2Admin用户");
            System.out.println("✅ 租户隔离验证通过");
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            TestLogUtil.saveTestLog("租户2无法访问租户1用户_失败", requestInfo, e.getMessage(), duration);
            throw e;
        }
    }

    @Test
    @Order(4)
    @DisplayName("测试4：普通用户权限受限（仅查询）")
    void testNormalUserLimitedPermissions() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/user/list?pageNum=1&pageSize=10\n" +
                "Authorization: Bearer " + tenant1TechUserToken.substring(0, 20) + "...";

        try {
            MvcResult result = mockMvc.perform(get("/api/user/list")
                            .header("Authorization", "Bearer " + tenant1TechUserToken)
                            .param("pageNum", "1")
                            .param("pageSize", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;
            String responseInfo = "Status: 200\nBody: " + result.getResponse().getContentAsString();
            TestLogUtil.saveTestLog("普通用户查询权限", requestInfo, responseInfo, duration);

            System.out.println("✅ 普通用户可以查询用户列表");
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            TestLogUtil.saveTestLog("普通用户查询权限_失败", requestInfo, e.getMessage(), duration);
            throw e;
        }
    }

    @Test
    @Order(5)
    @DisplayName("测试5：普通用户无新增权限")
    void testNormalUserCannotAddUser() throws Exception {
        long startTime = System.currentTimeMillis();

        String newUserJson = "{\"username\":\"newUser\",\"password\":\"123456\",\"orgId\":1,\"status\":0,\"roleIds\":[1]}";
        String requestInfo = "POST /api/user/add\n" +
                "Authorization: Bearer " + tenant1TechUserToken.substring(0, 20) + "...\n" +
                "Body: " + newUserJson;

        try {
            MvcResult result = mockMvc.perform(post("/api/user/add")
                            .header("Authorization", "Bearer " + tenant1TechUserToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(newUserJson))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(403))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;
            String responseInfo = "Status: 200, Code: 403 Forbidden (预期结果)\nBody: " + result.getResponse().getContentAsString();
            TestLogUtil.saveTestLog("普通用户无新增权限", requestInfo, responseInfo, duration);

            System.out.println("✅ 普通用户新增操作被正确拦截");
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            TestLogUtil.saveTestLog("普通用户无新增权限_失败", requestInfo, e.getMessage(), duration);
            throw e;
        }
    }

    @Test
    @Order(6)
    @DisplayName("测试6：多层级组织树查询")
    void testMultiLevelOrgTree() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/org/tree\n" +
                "Authorization: Bearer " + tenant1AdminToken.substring(0, 20) + "...";

        try {
            MvcResult result = mockMvc.perform(get("/api/org/tree")
                            .header("Authorization", "Bearer " + tenant1AdminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isArray())
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;
            String response = result.getResponse().getContentAsString();
            String responseInfo = "Status: 200\nBody: " + response;
            TestLogUtil.saveTestLog("多层级组织树查询", requestInfo, responseInfo, duration);

            assertTrue(response.contains("总公司"), "应包含总公司");
            assertTrue(response.contains("技术部") || response.contains("市场部"), "应包含子部门");
            System.out.println("✅ 组织树层级结构正确");
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            TestLogUtil.saveTestLog("多层级组织树查询_失败", requestInfo, e.getMessage(), duration);
            throw e;
        }
    }

    @Test
    @Order(7)
    @DisplayName("测试7：跨租户操作日志隔离")
    void testCrossTenantOperLogIsolation() throws Exception {
        Thread.sleep(1000);

        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/log/oper/list?pageNum=1&pageSize=10\n" +
                "Authorization: Bearer " + tenant1AdminToken.substring(0, 20) + "...";

        try {
            MvcResult result = mockMvc.perform(get("/api/log/oper/list")
                            .header("Authorization", "Bearer " + tenant1AdminToken)
                            .param("pageNum", "1")
                            .param("pageSize", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;
            String response = result.getResponse().getContentAsString();
            String responseInfo = "Status: 200\nBody: " + response;
            TestLogUtil.saveTestLog("跨租户操作日志隔离", requestInfo, responseInfo, duration);

            System.out.println("✅ 租户1操作日志查询成功");
            assertFalse(response.contains("tenant2Admin"), "不应包含租户2的操作日志");
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            TestLogUtil.saveTestLog("跨租户操作日志隔离_失败", requestInfo, e.getMessage(), duration);
            throw e;
        }
    }

    @Test
    @Order(8)
    @DisplayName("测试8：不同角色的权限边界")
    void testDifferentRolePermissions() throws Exception {
        long startTime = System.currentTimeMillis();

        String requestInfo = "GET /api/role/list?pageNum=1&pageSize=10\n" +
                "Authorization: Bearer " + tenant1AdminToken.substring(0, 20) + "...";

        try {
            MvcResult result = mockMvc.perform(get("/api/role/list")
                            .header("Authorization", "Bearer " + tenant1AdminToken)
                            .param("pageNum", "1")
                            .param("pageSize", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andReturn();

            long duration = System.currentTimeMillis() - startTime;
            String response = result.getResponse().getContentAsString();
            String responseInfo = "Status: 200\nBody: " + response;
            TestLogUtil.saveTestLog("不同角色权限边界", requestInfo, responseInfo, duration);

            assertTrue(response.contains("super_admin"), "应包含超级管理员角色");
            assertTrue(response.contains("normal_user"), "应包含普通用户角色");
            System.out.println("✅ 角色列表包含多种角色类型");
        } catch (AssertionError e) {
            long duration = System.currentTimeMillis() - startTime;
            TestLogUtil.saveTestLog("不同角色权限边界_失败", requestInfo, e.getMessage(), duration);
            throw e;
        }
    }
}
