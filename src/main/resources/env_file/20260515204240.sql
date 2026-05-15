/*
PostgreSQL Backup
Database: Authority_Data_Core_20260514_SH/public
Backup Time: 2026-05-15 20:42:41
*/

DROP SEQUENCE IF EXISTS "public"."sys_login_log_id_seq";
DROP SEQUENCE IF EXISTS "public"."sys_oper_log_id_seq";
DROP TABLE IF EXISTS "public"."sys_login_log";
DROP TABLE IF EXISTS "public"."sys_oper_log";
DROP TABLE IF EXISTS "public"."sys_org";
DROP TABLE IF EXISTS "public"."sys_permission";
DROP TABLE IF EXISTS "public"."sys_role";
DROP TABLE IF EXISTS "public"."sys_role_org";
DROP TABLE IF EXISTS "public"."sys_role_permission";
DROP TABLE IF EXISTS "public"."sys_tenant";
DROP TABLE IF EXISTS "public"."sys_user";
DROP TABLE IF EXISTS "public"."sys_user_role";
CREATE SEQUENCE "sys_login_log_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;
CREATE SEQUENCE "sys_oper_log_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;
CREATE TABLE "sys_login_log" (
  "id" int8 NOT NULL DEFAULT nextval('sys_login_log_id_seq'::regclass),
  "tenant_id" int8 NOT NULL,
  "user_id" int8,
  "username" varchar(50) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "ipaddr" varchar(128) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "status" int2 DEFAULT 0,
  "msg" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "trace_id" varchar(64) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "login_time" timestamp(6) DEFAULT CURRENT_TIMESTAMP
)
;
ALTER TABLE "sys_login_log" OWNER TO "postgres";
COMMENT ON COLUMN "sys_login_log"."id" IS '主键';
COMMENT ON COLUMN "sys_login_log"."tenant_id" IS '租户ID';
COMMENT ON COLUMN "sys_login_log"."user_id" IS '用户ID';
COMMENT ON COLUMN "sys_login_log"."username" IS '登录账号';
COMMENT ON COLUMN "sys_login_log"."ipaddr" IS '登录IP';
COMMENT ON COLUMN "sys_login_log"."status" IS '0-成功 1-失败';
COMMENT ON COLUMN "sys_login_log"."msg" IS '登录信息';
COMMENT ON COLUMN "sys_login_log"."trace_id" IS '全链路追踪ID';
COMMENT ON COLUMN "sys_login_log"."login_time" IS '登录时间';
COMMENT ON TABLE "sys_login_log" IS '系统登录日志表';
CREATE TABLE "sys_oper_log" (
  "id" int8 NOT NULL DEFAULT nextval('sys_oper_log_id_seq'::regclass),
  "tenant_id" int8 NOT NULL,
  "user_id" int8,
  "username" varchar(50) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "ipaddr" varchar(128) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "oper_type" varchar(20) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "oper_content" text COLLATE "pg_catalog"."default",
  "data_before" text COLLATE "pg_catalog"."default",
  "data_after" text COLLATE "pg_catalog"."default",
  "trace_id" varchar(64) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "oper_time" timestamp(6) DEFAULT CURRENT_TIMESTAMP
)
;
ALTER TABLE "sys_oper_log" OWNER TO "postgres";
COMMENT ON COLUMN "sys_oper_log"."id" IS '主键';
COMMENT ON COLUMN "sys_oper_log"."tenant_id" IS '租户ID';
COMMENT ON COLUMN "sys_oper_log"."user_id" IS '操作人ID';
COMMENT ON COLUMN "sys_oper_log"."username" IS '操作人账号';
COMMENT ON COLUMN "sys_oper_log"."ipaddr" IS '操作IP';
COMMENT ON COLUMN "sys_oper_log"."oper_type" IS '操作类型 新增/修改/删除/导出';
COMMENT ON COLUMN "sys_oper_log"."oper_content" IS '操作描述';
COMMENT ON COLUMN "sys_oper_log"."data_before" IS '修改前数据快照';
COMMENT ON COLUMN "sys_oper_log"."data_after" IS '修改后数据快照';
COMMENT ON COLUMN "sys_oper_log"."trace_id" IS '全链路追踪ID';
COMMENT ON COLUMN "sys_oper_log"."oper_time" IS '操作时间';
COMMENT ON TABLE "sys_oper_log" IS '系统操作审计日志表';
CREATE TABLE "sys_org" (
  "org_id" int8 NOT NULL,
  "tenant_id" int8 NOT NULL,
  "parent_id" int8 NOT NULL DEFAULT 0,
  "ancestors" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "org_name" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "del_flag" int2 NOT NULL DEFAULT 0
)
;
ALTER TABLE "sys_org" OWNER TO "postgres";
COMMENT ON COLUMN "sys_org"."org_id" IS '组织ID';
COMMENT ON COLUMN "sys_org"."tenant_id" IS '租户ID';
COMMENT ON COLUMN "sys_org"."parent_id" IS '父组织ID';
COMMENT ON COLUMN "sys_org"."ancestors" IS '祖级ID列表 如：0,100,101';
COMMENT ON COLUMN "sys_org"."org_name" IS '组织名称';
COMMENT ON COLUMN "sys_org"."del_flag" IS '逻辑删除 0-否 1-是';
COMMENT ON TABLE "sys_org" IS '组织架构表';
CREATE TABLE "sys_permission" (
  "permission_id" int8 NOT NULL,
  "tenant_id" int8 NOT NULL,
  "permission_name" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "permission_code" varchar(100) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "type" char(1) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'M'::bpchar,
  "component" varchar(255) COLLATE "pg_catalog"."default",
  "del_flag" int2 NOT NULL DEFAULT 0,
  "parent_id" int8 NOT NULL DEFAULT 0
)
;
ALTER TABLE "sys_permission" OWNER TO "postgres";
COMMENT ON COLUMN "sys_permission"."permission_id" IS '权限ID';
COMMENT ON COLUMN "sys_permission"."tenant_id" IS '租户ID';
COMMENT ON COLUMN "sys_permission"."permission_name" IS '权限/菜单名称';
COMMENT ON COLUMN "sys_permission"."permission_code" IS '权限字符 如system:user:list';
COMMENT ON COLUMN "sys_permission"."type" IS '类型 M-菜单 B-按钮 A-接口';
COMMENT ON COLUMN "sys_permission"."component" IS '前端组件路径';
COMMENT ON COLUMN "sys_permission"."del_flag" IS '逻辑删除 0-否 1-是';
COMMENT ON COLUMN "sys_permission"."parent_id" IS '父权限ID';
COMMENT ON TABLE "sys_permission" IS '菜单权限表';
CREATE TABLE "sys_role" (
  "role_id" int8 NOT NULL,
  "tenant_id" int8 NOT NULL,
  "role_name" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "role_key" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "data_scope" int2 NOT NULL DEFAULT 4,
  "admin_type" int2 NOT NULL DEFAULT 0,
  "role_sort" int4 NOT NULL DEFAULT 0,
  "del_flag" int2 NOT NULL DEFAULT 0
)
;
ALTER TABLE "sys_role" OWNER TO "postgres";
COMMENT ON COLUMN "sys_role"."role_id" IS '角色ID';
COMMENT ON COLUMN "sys_role"."tenant_id" IS '租户ID';
COMMENT ON COLUMN "sys_role"."role_name" IS '角色名称';
COMMENT ON COLUMN "sys_role"."role_key" IS '角色权限标识';
COMMENT ON COLUMN "sys_role"."data_scope" IS '数据范围 1-全部 2-本部门及下级 3-本部门 4-仅本人 5-自定义';
COMMENT ON COLUMN "sys_role"."admin_type" IS '管理员类型 0-普通 1-系统管理员 2-安全保密员 3-安全审计员';
COMMENT ON COLUMN "sys_role"."role_sort" IS '角色排序号';
COMMENT ON COLUMN "sys_role"."del_flag" IS '逻辑删除 0-否 1-是';
COMMENT ON TABLE "sys_role" IS '角色权限表';
CREATE TABLE "sys_role_org" (
  "id" int8 NOT NULL,
  "tenant_id" int8 NOT NULL,
  "role_id" int8 NOT NULL,
  "org_id" int8 NOT NULL
)
;
ALTER TABLE "sys_role_org" OWNER TO "postgres";
COMMENT ON COLUMN "sys_role_org"."id" IS '主键';
COMMENT ON COLUMN "sys_role_org"."tenant_id" IS '租户ID';
COMMENT ON COLUMN "sys_role_org"."role_id" IS '角色ID';
COMMENT ON COLUMN "sys_role_org"."org_id" IS '组织ID';
COMMENT ON TABLE "sys_role_org" IS '角色自定义组织数据权限表';
CREATE TABLE "sys_role_permission" (
  "id" int8 NOT NULL,
  "tenant_id" int8 NOT NULL,
  "role_id" int8 NOT NULL,
  "permission_id" int8 NOT NULL
)
;
ALTER TABLE "sys_role_permission" OWNER TO "postgres";
COMMENT ON COLUMN "sys_role_permission"."id" IS '主键';
COMMENT ON COLUMN "sys_role_permission"."tenant_id" IS '租户ID';
COMMENT ON COLUMN "sys_role_permission"."role_id" IS '角色ID';
COMMENT ON COLUMN "sys_role_permission"."permission_id" IS '权限ID';
COMMENT ON TABLE "sys_role_permission" IS '角色权限关联表';
CREATE TABLE "sys_tenant" (
  "tenant_id" int8 NOT NULL,
  "tenant_name" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "status" int2 NOT NULL DEFAULT 0,
  "expire_time" timestamp(6),
  "account_count" int4 NOT NULL DEFAULT 0,
  "quota_cpu" int4 NOT NULL DEFAULT 0,
  "quota_memory" int4 NOT NULL DEFAULT 0,
  "quota_storage" int8 NOT NULL DEFAULT 0,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_time" timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP
)
;
ALTER TABLE "sys_tenant" OWNER TO "postgres";
COMMENT ON COLUMN "sys_tenant"."tenant_id" IS '租户主键ID';
COMMENT ON COLUMN "sys_tenant"."tenant_name" IS '租户名称';
COMMENT ON COLUMN "sys_tenant"."status" IS '状态 0-正常 1-冻结 2-过期';
COMMENT ON COLUMN "sys_tenant"."expire_time" IS '服务过期时间';
COMMENT ON COLUMN "sys_tenant"."account_count" IS '最大允许用户数 0-不限制';
COMMENT ON COLUMN "sys_tenant"."quota_cpu" IS 'CPU资源配额(%)';
COMMENT ON COLUMN "sys_tenant"."quota_memory" IS '内存资源配额(MB)';
COMMENT ON COLUMN "sys_tenant"."quota_storage" IS '存储资源配额(GB)';
COMMENT ON COLUMN "sys_tenant"."del_flag" IS '逻辑删除 0-否 1-是';
COMMENT ON COLUMN "sys_tenant"."create_time" IS '创建时间';
COMMENT ON TABLE "sys_tenant" IS '租户信息表';
CREATE TABLE "sys_user" (
  "user_id" int8 NOT NULL,
  "tenant_id" int8 NOT NULL,
  "username" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "password" varchar(200) COLLATE "pg_catalog"."default" NOT NULL,
  "org_id" int8,
  "status" int2 NOT NULL DEFAULT 0,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_time" timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP
)
;
ALTER TABLE "sys_user" OWNER TO "postgres";
COMMENT ON COLUMN "sys_user"."user_id" IS '用户ID';
COMMENT ON COLUMN "sys_user"."tenant_id" IS '租户ID';
COMMENT ON COLUMN "sys_user"."username" IS '登录账号';
COMMENT ON COLUMN "sys_user"."password" IS '加密密码';
COMMENT ON COLUMN "sys_user"."org_id" IS '所属组织ID';
COMMENT ON COLUMN "sys_user"."status" IS '状态 0-正常 1-停用 2-锁定';
COMMENT ON COLUMN "sys_user"."del_flag" IS '逻辑删除 0-否 1-是';
COMMENT ON COLUMN "sys_user"."create_time" IS '创建时间';
COMMENT ON TABLE "sys_user" IS '系统用户表';
CREATE TABLE "sys_user_role" (
  "id" int8 NOT NULL,
  "tenant_id" int8 NOT NULL,
  "user_id" int8 NOT NULL,
  "role_id" int8 NOT NULL
)
;
ALTER TABLE "sys_user_role" OWNER TO "postgres";
COMMENT ON COLUMN "sys_user_role"."id" IS '主键';
COMMENT ON COLUMN "sys_user_role"."tenant_id" IS '租户ID';
COMMENT ON COLUMN "sys_user_role"."user_id" IS '用户ID';
COMMENT ON COLUMN "sys_user_role"."role_id" IS '角色ID';
COMMENT ON TABLE "sys_user_role" IS '用户角色关联表';
BEGIN;
LOCK TABLE "public"."sys_login_log" IN SHARE MODE;
DELETE FROM "public"."sys_login_log";
INSERT INTO "public"."sys_login_log" ("id","tenant_id","user_id","username","ipaddr","status","msg","trace_id","login_time") VALUES (2055263187846668290, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:03.591'),(2055263188693917698, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:03.798'),(2055263189411143682, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:03.969'),(2055263190199672834, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:04.151'),(2055263191235665922, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:04.396'),(2055263191697039361, 0, 2055263179382562817, 'superAdmin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:04.504'),(2055263193005662210, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:04.816'),(2055263193857105922, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:05.022'),(2055263195492884481, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:05.42'),(2055263196281413633, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:05.6'),(2055263196939919362, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:05.764'),(2055263197669728257, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:05.925'),(2055263198265319426, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:06.067'),(2055263198852521986, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:06.212'),(2055263199376809986, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:06.346'),(2055263199896903682, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:06.468'),(2055263200358277121, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:06.577'),(2055263200815456257, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:06.686'),(2055263201276829697, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:06.792'),(2055263201926946818, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:06.94'),(2055263202388320258, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:07.059'),(2055263203365593090, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:07.286'),(2055263203894075393, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:07.411'),(2055263205999616002, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:07.925'),(2055263207903830017, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:08.37'),(2055263208948211713, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:08.623'),(2055263212630810626, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:09.501'),(2055263213226401794, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:09.642'),(2055263213683580930, 1, 2055263180829597697, 'admin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:09.746'),(2055263214077845505, 0, 2055263179382562817, 'superAdmin', '127.0.0.1', 0, '登录成功', '', '2026-05-15 20:25:09.84')
;
COMMIT;
BEGIN;
LOCK TABLE "public"."sys_oper_log" IN SHARE MODE;
DELETE FROM "public"."sys_oper_log";
INSERT INTO "public"."sys_oper_log" ("id","tenant_id","user_id","username","ipaddr","oper_type","oper_content","data_before","data_after","trace_id","oper_time") VALUES (1, 1, 1, 'test', '127.0.0.1', '测试', '测试操作', NULL, NULL, '', '2026-05-15 12:30:50.944684')
;
COMMIT;
BEGIN;
LOCK TABLE "public"."sys_org" IN SHARE MODE;
DELETE FROM "public"."sys_org";
INSERT INTO "public"."sys_org" ("org_id","tenant_id","parent_id","ancestors","org_name","del_flag") VALUES (2055263176102617089, 0, 0, '0', '超级管理组织', 0),(2055263179646803970, 1, 0, '0', '总公司', 0),(2055263192221327361, 2055263192241790976, 0, '0', '默认组织', 0),(2055263206200942593, 1, 0, '0', '测试部门_已修改', 1),(2055263214207868929, 2055263214232526848, 0, '0', '默认组织', 0)
;
COMMIT;
BEGIN;
LOCK TABLE "public"."sys_permission" IN SHARE MODE;
DELETE FROM "public"."sys_permission";
INSERT INTO "public"."sys_permission" ("permission_id","tenant_id","permission_name","permission_code","type","component","del_flag","parent_id") VALUES (2055263176144560129, 0, '系统管理', 'system', 'M', '', 0, 0),(2055263176144560130, 0, '租户管理', 'system:tenant', 'M', '/system/tenant', 0, 2055263176144560129),(2055263176211668993, 0, '租户查询', 'system:tenant:list', 'A', '', 0, 2055263176144560130),(2055263176211668994, 0, '租户新增', 'system:tenant:add', 'A', '', 0, 2055263176144560130),(2055263176211668995, 0, '租户修改', 'system:tenant:edit', 'A', '', 0, 2055263176144560130),(2055263176211668996, 0, '租户删除', 'system:tenant:remove', 'A', '', 0, 2055263176144560130),(2055263176278777858, 0, '用户管理', 'system:user', 'M', '/system/user', 0, 2055263176144560129),(2055263176278777859, 0, '用户查询', 'system:user:list', 'A', '', 0, 2055263176278777858),(2055263176278777860, 0, '用户新增', 'system:user:add', 'A', '', 0, 2055263176278777858),(2055263176350081026, 0, '用户修改', 'system:user:edit', 'A', '', 0, 2055263176278777858),(2055263176358469634, 0, '用户删除', 'system:user:remove', 'A', '', 0, 2055263176278777858),(2055263176358469635, 0, '角色管理', 'system:role', 'M', '/system/role', 0, 2055263176144560129),(2055263176412995585, 0, '角色查询', 'system:role:list', 'A', '', 0, 2055263176358469635),(2055263176412995586, 0, '角色新增', 'system:role:add', 'A', '', 0, 2055263176358469635),(2055263176412995587, 0, '角色修改', 'system:role:edit', 'A', '', 0, 2055263176358469635),(2055263176475910145, 0, '角色删除', 'system:role:remove', 'A', '', 0, 2055263176358469635),(2055263176475910146, 0, '权限管理', 'system:permission', 'M', '/system/permission', 0, 2055263176144560129),(2055263176475910147, 0, '权限查询', 'system:permission:list', 'A', '', 0, 2055263176475910146),(2055263176543019010, 0, '权限新增', 'system:permission:add', 'A', '', 0, 2055263176475910146),(2055263176543019011, 0, '权限修改', 'system:permission:edit', 'A', '', 0, 2055263176475910146),(2055263176543019012, 0, '权限删除', 'system:permission:remove', 'A', '', 0, 2055263176475910146),(2055263176605933569, 0, '组织管理', 'system:org', 'M', '/system/org', 0, 2055263176144560129),(2055263176605933570, 0, '组织查询', 'system:org:list', 'A', '', 0, 2055263176605933569),(2055263176673042433, 0, '组织新增', 'system:org:add', 'A', '', 0, 2055263176605933569),(2055263176673042434, 0, '组织修改', 'system:org:edit', 'A', '', 0, 2055263176605933569),(2055263176740151297, 0, '组织删除', 'system:org:remove', 'A', '', 0, 2055263176605933569),(2055263179776827393, 1, '系统管理', 'system', 'M', '', 0, 0),(2055263179776827394, 1, '租户管理', 'system:tenant', 'M', '/system/tenant', 0, 2055263179776827393),(2055263179843936258, 1, '租户查询', 'system:tenant:list', 'A', '', 0, 2055263179776827394),(2055263179843936259, 1, '租户新增', 'system:tenant:add', 'A', '', 0, 2055263179776827394),(2055263179911045121, 1, '租户修改', 'system:tenant:edit', 'A', '', 0, 2055263179776827394),(2055263179911045122, 1, '租户删除', 'system:tenant:remove', 'A', '', 0, 2055263179776827394),(2055263179911045123, 1, '用户管理', 'system:user', 'M', '/system/user', 0, 2055263179776827393),(2055263179911045124, 1, '用户查询', 'system:user:list', 'A', '', 0, 2055263179911045123),(2055263179973959682, 1, '用户新增', 'system:user:add', 'A', '', 0, 2055263179911045123),(2055263179973959683, 1, '用户修改', 'system:user:edit', 'A', '', 0, 2055263179911045123),(2055263179973959684, 1, '用户删除', 'system:user:remove', 'A', '', 0, 2055263179911045123),(2055263180036874241, 1, '角色管理', 'system:role', 'M', '/system/role', 0, 2055263179776827393),(2055263180036874242, 1, '角色查询', 'system:role:list', 'A', '', 0, 2055263180036874241),(2055263180103983105, 1, '角色新增', 'system:role:add', 'A', '', 0, 2055263180036874241),(2055263180103983106, 1, '角色修改', 'system:role:edit', 'A', '', 0, 2055263180036874241),(2055263180103983107, 1, '角色删除', 'system:role:remove', 'A', '', 0, 2055263180036874241),(2055263180103983108, 1, '权限管理', 'system:permission', 'M', '/system/permission', 0, 2055263179776827393),(2055263180171091969, 1, '权限查询', 'system:permission:list', 'A', '', 0, 2055263180103983108),(2055263180171091970, 1, '权限新增', 'system:permission:add', 'A', '', 0, 2055263180103983108),(2055263180171091971, 1, '权限修改', 'system:permission:edit', 'A', '', 0, 2055263180103983108),(2055263180234006529, 1, '权限删除', 'system:permission:remove', 'A', '', 0, 2055263180103983108),(2055263180234006530, 1, '组织管理', 'system:org', 'M', '/system/org', 0, 2055263179776827393),(2055263180234006531, 1, '组织查询', 'system:org:list', 'A', '', 0, 2055263180234006530),(2055263180301115393, 1, '组织新增', 'system:org:add', 'A', '', 0, 2055263180234006530),(2055263180301115394, 1, '组织修改', 'system:org:edit', 'A', '', 0, 2055263180234006530),(2055263180372418561, 1, '组织删除', 'system:org:remove', 'A', '', 0, 2055263180234006530),(2055263208033853441, 1, '测试菜单_已修改', 'test:menu:updated', 'M', '/test/menu/updated', 1, 0)
;
COMMIT;
BEGIN;
LOCK TABLE "public"."sys_role" IN SHARE MODE;
DELETE FROM "public"."sys_role";
INSERT INTO "public"."sys_role" ("role_id","tenant_id","role_name","role_key","data_scope","admin_type","role_sort","del_flag") VALUES (2055263176803065858, 0, '超级管理员', 'super_admin', 1, 0, 0, 0),(2055263176874369026, 0, '系统管理员', 'system_admin', 1, 1, 1, 0),(2055263176874369027, 0, '安全保密员', 'security_officer', 1, 2, 2, 0),(2055263176933089281, 0, '安全审计员', 'auditor', 1, 3, 3, 0),(2055263179713912833, 1, '超级管理员', 'super_admin', 1, 0, 0, 0),(2055263179713912834, 1, '系统管理员', 'system_admin', 1, 1, 1, 0),(2055263179713912835, 1, '安全保密员', 'security_officer', 1, 2, 2, 0),(2055263179713912836, 1, '安全审计员', 'auditor', 1, 3, 3, 0),(2055263192288436226, 2055263192241790976, '超级管理员', 'super_admin', 1, 0, 0, 0),(2055263192288436227, 2055263192241790976, '系统管理员', 'system_admin', 1, 1, 1, 0),(2055263192288436228, 2055263192241790976, '安全保密员', 'security_officer', 1, 2, 2, 0),(2055263192288436229, 2055263192241790976, '安全审计员', 'auditor', 1, 3, 3, 0),(2055263202581258242, 1, '测试角色19', 'testRole19', 4, 1, 10, 0),(2055263214207868930, 2055263214232526848, '超级管理员', 'super_admin', 1, 0, 0, 0),(2055263214270783489, 2055263214232526848, '系统管理员', 'system_admin', 1, 1, 1, 0),(2055263214270783490, 2055263214232526848, '安全保密员', 'security_officer', 1, 2, 2, 0),(2055263214270783491, 2055263214232526848, '安全审计员', 'auditor', 1, 3, 3, 0)
;
COMMIT;
BEGIN;
LOCK TABLE "public"."sys_role_org" IN SHARE MODE;
DELETE FROM "public"."sys_role_org";
COMMIT;
BEGIN;
LOCK TABLE "public"."sys_role_permission" IN SHARE MODE;
DELETE FROM "public"."sys_role_permission";
INSERT INTO "public"."sys_role_permission" ("id","tenant_id","role_id","permission_id") VALUES (2055263177130221569, 0, 2055263176803065858, 2055263176144560129),(2055263177130221570, 0, 2055263176803065858, 2055263176144560130),(2055263177130221571, 0, 2055263176803065858, 2055263176211668993),(2055263177197330433, 0, 2055263176803065858, 2055263176211668994),(2055263177197330434, 0, 2055263176803065858, 2055263176211668995),(2055263177197330435, 0, 2055263176803065858, 2055263176211668996),(2055263177264439298, 0, 2055263176803065858, 2055263176278777858),(2055263177264439299, 0, 2055263176803065858, 2055263176278777859),(2055263177264439300, 0, 2055263176803065858, 2055263176278777860),(2055263177264439301, 0, 2055263176803065858, 2055263176350081026),(2055263177264439302, 0, 2055263176803065858, 2055263176358469634),(2055263177331548162, 0, 2055263176803065858, 2055263176358469635),(2055263177331548163, 0, 2055263176803065858, 2055263176412995585),(2055263177331548164, 0, 2055263176803065858, 2055263176412995586),(2055263177331548165, 0, 2055263176803065858, 2055263176412995587),(2055263177402851329, 0, 2055263176803065858, 2055263176475910145),(2055263177402851330, 0, 2055263176803065858, 2055263176475910146),(2055263177402851331, 0, 2055263176803065858, 2055263176475910147),(2055263177402851332, 0, 2055263176803065858, 2055263176543019010),(2055263177465765890, 0, 2055263176803065858, 2055263176543019011),(2055263177465765891, 0, 2055263176803065858, 2055263176543019012),(2055263177537069057, 0, 2055263176803065858, 2055263176605933569),(2055263177537069058, 0, 2055263176803065858, 2055263176605933570),(2055263177537069059, 0, 2055263176803065858, 2055263176673042433),(2055263177599983618, 0, 2055263176803065858, 2055263176673042434),(2055263177599983619, 0, 2055263176803065858, 2055263176740151297),(2055263177797115905, 0, 2055263176874369026, 2055263176144560129),(2055263177864224769, 0, 2055263176874369026, 2055263176278777858),(2055263177864224770, 0, 2055263176874369026, 2055263176278777859),(2055263177931333633, 0, 2055263176874369026, 2055263176278777860),(2055263177931333634, 0, 2055263176874369026, 2055263176350081026),(2055263178023608321, 0, 2055263176874369026, 2055263176358469634),(2055263178023608322, 0, 2055263176874369026, 2055263176605933569),(2055263178065551362, 0, 2055263176874369026, 2055263176605933570),(2055263178065551363, 0, 2055263176874369026, 2055263176673042433),(2055263178065551364, 0, 2055263176874369026, 2055263176673042434),(2055263178065551365, 0, 2055263176874369026, 2055263176740151297),(2055263178195574785, 0, 2055263176874369027, 2055263176144560129),(2055263178262683650, 0, 2055263176874369027, 2055263176358469635),(2055263178325598210, 0, 2055263176874369027, 2055263176412995585),(2055263178325598211, 0, 2055263176874369027, 2055263176412995586),(2055263178325598212, 0, 2055263176874369027, 2055263176412995587),(2055263178388512770, 0, 2055263176874369027, 2055263176475910145),(2055263178388512771, 0, 2055263176874369027, 2055263176475910146),(2055263178455621634, 0, 2055263176874369027, 2055263176475910147),(2055263178455621635, 0, 2055263176874369027, 2055263176543019010),(2055263178518536193, 0, 2055263176874369027, 2055263176543019011),(2055263178518536194, 0, 2055263176874369027, 2055263176543019012),(2055263178719862785, 0, 2055263176933089281, 2055263176144560129),(2055263178719862786, 0, 2055263176933089281, 2055263176211668993),(2055263178786971650, 0, 2055263176933089281, 2055263176278777859),(2055263178786971651, 0, 2055263176933089281, 2055263176412995585),(2055263178786971652, 0, 2055263176933089281, 2055263176475910147),(2055263178866663426, 0, 2055263176933089281, 2055263176605933570),(2055263181022535681, 1, 2055263179713912833, 2055263179776827393),(2055263181022535682, 1, 2055263179713912833, 2055263179776827394),(2055263181089644546, 1, 2055263179713912833, 2055263179843936258),(2055263181089644547, 1, 2055263179713912833, 2055263179843936259),(2055263181089644548, 1, 2055263179713912833, 2055263179911045121),(2055263181165142018, 1, 2055263179713912833, 2055263179911045122),(2055263181223862274, 1, 2055263179713912833, 2055263179911045123),(2055263181223862275, 1, 2055263179713912833, 2055263179911045124),(2055263181290971138, 1, 2055263179713912833, 2055263179973959682),(2055263181290971139, 1, 2055263179713912833, 2055263179973959683),(2055263181290971140, 1, 2055263179713912833, 2055263179973959684),(2055263181353885697, 1, 2055263179713912833, 2055263180036874241),(2055263181353885698, 1, 2055263179713912833, 2055263180036874242),(2055263181420994562, 1, 2055263179713912833, 2055263180103983105),(2055263181420994563, 1, 2055263179713912833, 2055263180103983106),(2055263181488103425, 1, 2055263179713912833, 2055263180103983107),(2055263181488103426, 1, 2055263179713912833, 2055263180103983108),(2055263181551017986, 1, 2055263179713912833, 2055263180171091969),(2055263181551017987, 1, 2055263179713912833, 2055263180171091970),(2055263181618126850, 1, 2055263179713912833, 2055263180171091971),(2055263181618126851, 1, 2055263179713912833, 2055263180234006529),(2055263181618126852, 1, 2055263179713912833, 2055263180234006530),(2055263181681041410, 1, 2055263179713912833, 2055263180234006531),(2055263181681041411, 1, 2055263179713912833, 2055263180301115393),(2055263181681041412, 1, 2055263179713912833, 2055263180301115394),(2055263181748150274, 1, 2055263179713912833, 2055263180372418561),(2055263202786779138, 1, 2055263202581258242, 1),(2055263202845499394, 1, 2055263202581258242, 2),(2055263202845499395, 1, 2055263202581258242, 3),(2055263202845499396, 1, 2055263202581258242, 7),(2055263202845499397, 1, 2055263202581258242, 8)
;
COMMIT;
BEGIN;
LOCK TABLE "public"."sys_tenant" IN SHARE MODE;
DELETE FROM "public"."sys_tenant";
INSERT INTO "public"."sys_tenant" ("tenant_id","tenant_name","status","expire_time","account_count","quota_cpu","quota_memory","quota_storage","del_flag","create_time") VALUES (0, '系统维护单位', 0, NULL, -1, -1, -1, -1, 0, '2026-05-15 20:25:01.576882'),(2055263192241790976, '测试租户-完整测试', 0, NULL, 50, 40, 4096, 500, 0, '2026-05-15 20:25:05.281097'),(1, '测试租户_已修改', 0, NULL, 200, 80, 8192, 1000, 0, '2026-05-15 20:25:02.441494'),(2055263214232526848, '测试租户-SuperAdmin创建', 0, NULL, 100, 80, 8192, 1000, 0, '2026-05-15 20:25:10.128633')
;
COMMIT;
BEGIN;
LOCK TABLE "public"."sys_user" IN SHARE MODE;
DELETE FROM "public"."sys_user";
INSERT INTO "public"."sys_user" ("user_id","tenant_id","username","password","org_id","status","del_flag","create_time") VALUES (2055263179382562817, 0, 'superAdmin', '$2a$10$20rSyD.q8ewl3Z2hILKEiOJcWce79uBSKA3P6UJbrpRHBol9UHkDG', 2055263176102617089, 0, 0, '2026-05-15 20:25:02.402831'),(2055263180829597697, 1, 'admin', '$2a$10$/ZHLAX8vT83TKP0bHH/Ut.20YmTDoXTm/iZx9Ce76fWGrf2YwXsaS', 2055263179646803970, 0, 0, '2026-05-15 20:25:02.745334'),(2055263194511417345, 1, 'testUser', '$2a$10$1QFSO661NMJ88uNSXv8GEuwL4gCyNePNM9tXGPIHmN0XTCrWY6c1a', 1, 0, 0, '2026-05-15 20:25:05.780371'),(2055263204481277953, 1, 'testUserForReset', '$2a$10$yZKJvPGTDMYoHYU.H3manO6i3Er1GV6bMce/9bcSrdJ64sX8KG11C', 1, 0, 0, '2026-05-15 20:25:07.963864')
;
COMMIT;
BEGIN;
LOCK TABLE "public"."sys_user_role" IN SHARE MODE;
DELETE FROM "public"."sys_user_role";
INSERT INTO "public"."sys_user_role" ("id","tenant_id","user_id","role_id") VALUES (2055263179449671682, 0, 2055263179382562817, 2055263176803065858),(2055263180896706562, 1, 2055263180829597697, 2055263179713912833),(2055263194511417346, 1, 2055263194511417345, 1),(2055263204481277954, 1, 2055263204481277953, 1)
;
COMMIT;
ALTER TABLE "sys_login_log" ADD CONSTRAINT "sys_login_log_pkey" PRIMARY KEY ("id");
CREATE INDEX "idx_sys_login_tenant" ON "sys_login_log" USING btree (
  "tenant_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
ALTER TABLE "sys_oper_log" ADD CONSTRAINT "sys_oper_log_pkey" PRIMARY KEY ("id");
CREATE INDEX "idx_sys_oper_tenant" ON "sys_oper_log" USING btree (
  "tenant_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
ALTER TABLE "sys_org" ADD CONSTRAINT "sys_org_pkey" PRIMARY KEY ("org_id");
CREATE INDEX "idx_sys_org_tenant_parent" ON "sys_org" USING btree (
  "tenant_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
  "parent_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
ALTER TABLE "sys_permission" ADD CONSTRAINT "sys_permission_pkey" PRIMARY KEY ("permission_id");
CREATE INDEX "idx_sys_perm_parent" ON "sys_permission" USING btree (
  "tenant_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
  "parent_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
CREATE INDEX "idx_sys_perm_tenant" ON "sys_permission" USING btree (
  "tenant_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
ALTER TABLE "sys_role" ADD CONSTRAINT "sys_role_pkey" PRIMARY KEY ("role_id");
CREATE INDEX "idx_sys_role_tenant" ON "sys_role" USING btree (
  "tenant_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
ALTER TABLE "sys_role_org" ADD CONSTRAINT "sys_role_org_pkey" PRIMARY KEY ("id");
CREATE INDEX "idx_sys_ro_org" ON "sys_role_org" USING btree (
  "org_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
CREATE INDEX "idx_sys_ro_tenant_role" ON "sys_role_org" USING btree (
  "tenant_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
  "role_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
ALTER TABLE "sys_role_permission" ADD CONSTRAINT "sys_role_permission_pkey" PRIMARY KEY ("id");
CREATE INDEX "idx_sys_rp_perm" ON "sys_role_permission" USING btree (
  "permission_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
CREATE INDEX "idx_sys_rp_tenant_role" ON "sys_role_permission" USING btree (
  "tenant_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
  "role_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
ALTER TABLE "sys_tenant" ADD CONSTRAINT "sys_tenant_pkey" PRIMARY KEY ("tenant_id");
ALTER TABLE "sys_user" ADD CONSTRAINT "sys_user_pkey" PRIMARY KEY ("user_id");
CREATE INDEX "idx_sys_user_org" ON "sys_user" USING btree (
  "org_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
CREATE UNIQUE INDEX "uk_tenant_username" ON "sys_user" USING btree (
  "tenant_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
  "username" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
ALTER TABLE "sys_user_role" ADD CONSTRAINT "sys_user_role_pkey" PRIMARY KEY ("id");
CREATE INDEX "idx_sys_ur_role" ON "sys_user_role" USING btree (
  "role_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
CREATE INDEX "idx_sys_ur_tenant_user" ON "sys_user_role" USING btree (
  "tenant_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
  "user_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
SELECT setval('"sys_login_log_id_seq"', 1, false);
ALTER SEQUENCE "sys_login_log_id_seq" OWNER TO "postgres";
SELECT setval('"sys_oper_log_id_seq"', 1, true);
ALTER SEQUENCE "sys_oper_log_id_seq" OWNER TO "postgres";
