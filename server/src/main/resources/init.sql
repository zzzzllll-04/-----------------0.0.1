-- ============================================================
-- 商丘市农业农村局智能农田管理系统 — 数据库初始化脚本
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- 创建日期: 2026-06-25
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS agri_farmland
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE agri_farmland;

-- ============================================================
-- 第一部分: 系统管理相关表
-- ============================================================

-- 1. 行政区划表
DROP TABLE IF EXISTS sys_district;
CREATE TABLE sys_district (
    id          BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    code        VARCHAR(12)     NOT NULL UNIQUE             COMMENT '行政区划编码',
    name        VARCHAR(100)    NOT NULL                    COMMENT '行政区划名称',
    parent_code VARCHAR(12)     DEFAULT '0'                 COMMENT '父级编码',
    level       TINYINT         NOT NULL DEFAULT 1          COMMENT '层级: 1=市级, 2=区县级, 3=乡镇级',
    sort_order  INT             DEFAULT 0                   COMMENT '排序号',
    create_time DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行政区划表';

-- 2. 部门表
DROP TABLE IF EXISTS sys_department;
CREATE TABLE sys_department (
    id          BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    dept_name   VARCHAR(100)    NOT NULL                    COMMENT '部门名称',
    parent_id   BIGINT          DEFAULT 0                   COMMENT '父部门ID',
    dept_code   VARCHAR(32)                                 COMMENT '部门编码',
    leader      VARCHAR(50)                                 COMMENT '负责人',
    phone       VARCHAR(20)                                 COMMENT '联系电话',
    email       VARCHAR(100)                                COMMENT '邮箱',
    sort_order  INT             DEFAULT 0                   COMMENT '排序号',
    status      TINYINT         DEFAULT 1                   COMMENT '状态: 1=正常, 0=停用',
    create_time DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 3. 菜单权限表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id          BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    menu_name   VARCHAR(100)    NOT NULL                    COMMENT '菜单名称',
    parent_id   BIGINT          DEFAULT 0                   COMMENT '父菜单ID',
    menu_type   VARCHAR(20)     NOT NULL                    COMMENT '菜单类型: DIRECTORY=目录, MENU=菜单, BUTTON=按钮',
    path        VARCHAR(200)                                COMMENT '路由路径',
    component   VARCHAR(200)                                COMMENT '组件路径',
    perms       VARCHAR(200)                                COMMENT '权限标识 (sys:user:list)',
    icon        VARCHAR(100)                                COMMENT '图标名称',
    sort_order  INT             DEFAULT 0                   COMMENT '排序号',
    status      TINYINT         DEFAULT 1                   COMMENT '状态: 1=正常, 0=停用',
    visible     TINYINT         DEFAULT 1                   COMMENT '是否可见: 1=是, 0=否',
    create_time DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- 4. 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id          BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    role_name   VARCHAR(50)     NOT NULL                    COMMENT '角色名称',
    role_code   VARCHAR(50)     NOT NULL UNIQUE             COMMENT '角色编码',
    description VARCHAR(200)                                COMMENT '角色描述',
    status      TINYINT         DEFAULT 1                   COMMENT '状态: 1=正常, 0=停用',
    create_time DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 5. 角色菜单关联表
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id          BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    role_id     BIGINT          NOT NULL                    COMMENT '角色ID',
    menu_id     BIGINT          NOT NULL                    COMMENT '菜单ID',
    KEY idx_role_id (role_id),
    KEY idx_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 6. 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    username        VARCHAR(50)     NOT NULL UNIQUE             COMMENT '用户名',
    password        VARCHAR(200)    NOT NULL                    COMMENT '密码 (BCrypt加密)',
    real_name       VARCHAR(50)                                 COMMENT '真实姓名',
    phone           VARCHAR(20)                                 COMMENT '手机号',
    email           VARCHAR(100)                                COMMENT '邮箱',
    avatar          VARCHAR(500)                                COMMENT '头像URL',
    dept_id         BIGINT                                      COMMENT '所属部门ID',
    district_code   VARCHAR(12)                                 COMMENT '所属行政区划编码',
    status          TINYINT         DEFAULT 1                   COMMENT '状态: 1=正常, 0=停用',
    is_admin        TINYINT         DEFAULT 0                   COMMENT '是否超级管理员: 1=是, 0=否',
    last_login_time DATETIME                                    COMMENT '最后登录时间',
    create_by       BIGINT                                      COMMENT '创建人ID',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_by       BIGINT                                      COMMENT '更新人ID',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    KEY idx_dept_id (dept_id),
    KEY idx_district_code (district_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 7. 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id          BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    user_id     BIGINT          NOT NULL                    COMMENT '用户ID',
    role_id     BIGINT          NOT NULL                    COMMENT '角色ID',
    KEY idx_user_id (user_id),
    KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 8. 操作审计日志表
DROP TABLE IF EXISTS sys_audit_log;
CREATE TABLE sys_audit_log (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    user_id         BIGINT                                      COMMENT '操作人ID',
    username        VARCHAR(50)                                 COMMENT '操作人用户名',
    operation       VARCHAR(20)     NOT NULL                    COMMENT '操作类型: CREATE/UPDATE/DELETE/LOGIN/LOGOUT/EXPORT',
    module          VARCHAR(50)                                 COMMENT '操作模块',
    target_type     VARCHAR(50)                                 COMMENT '操作对象类型',
    target_id       BIGINT                                      COMMENT '操作对象ID',
    request_url     VARCHAR(500)                                COMMENT '请求URL',
    request_method  VARCHAR(10)                                 COMMENT '请求方法: GET/POST/PUT/DELETE',
    request_params  TEXT                                        COMMENT '请求参数 (JSON)',
    response_status INT                                         COMMENT '响应状态码',
    ip_address      VARCHAR(50)                                 COMMENT '客户端IP',
    duration_ms     INT                                         COMMENT '执行耗时(毫秒)',
    error_msg       TEXT                                        COMMENT '错误信息',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    KEY idx_user_id (user_id),
    KEY idx_operation (operation),
    KEY idx_create_time (create_time),
    KEY idx_module (module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作审计日志表';

-- ============================================================
-- 第二部分: 农田管理相关表
-- ============================================================

-- 9. 地块主表
DROP TABLE IF EXISTS t_farmland;
CREATE TABLE t_farmland (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    farmland_code   VARCHAR(32)     NOT NULL UNIQUE             COMMENT '地块统一编码 (如 SQ-YC-SM-00001)',
    farmland_name   VARCHAR(100)    NOT NULL                    COMMENT '地块名称',
    district_code   VARCHAR(12)     NOT NULL                    COMMENT '所属行政区划编码',
    town_id         BIGINT                                      COMMENT '所属乡镇ID',
    village_name    VARCHAR(100)                                COMMENT '行政村名称',
    area_mu         DECIMAL(10,2)   NOT NULL                    COMMENT '面积(亩)',
    land_type       VARCHAR(20)     DEFAULT 'CULTIVATED'        COMMENT '土地类型: CULTIVATED=耕地, GARDEN=园地, GREENHOUSE=设施农业',
    soil_type       VARCHAR(50)                                 COMMENT '土壤类型: 潮土/砂姜黑土/褐土/两合土',
    owner_type      VARCHAR(20)                                 COMMENT '权属类型: HOUSEHOLD=农户, COLLECTIVE=集体, TRANSFERRED=流转',
    owner_name      VARCHAR(100)                                COMMENT '经营主体名称',
    irrigation_type VARCHAR(50)                                 COMMENT '灌溉方式: SPRINKLER=喷灌, DRIP=滴灌, FLOOD=漫灌, NONE=无',
    is_high_std     TINYINT         DEFAULT 0                   COMMENT '是否高标准农田: 1=是, 0=否',
    lng             DECIMAL(10,7)                               COMMENT '中心经度',
    lat             DECIMAL(10,7)                               COMMENT '中心纬度',
    address         VARCHAR(200)                                COMMENT '详细地址',
    remark          TEXT                                        COMMENT '备注',
    status          VARCHAR(20)     DEFAULT 'ACTIVE'            COMMENT '状态: ACTIVE=使用中, FALLOW=休耕, ABANDONED=撂荒',
    create_by       BIGINT                                      COMMENT '创建人ID',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_by       BIGINT                                      COMMENT '更新人ID',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_district_code (district_code),
    KEY idx_town_id (town_id),
    KEY idx_land_type (land_type),
    KEY idx_is_high_std (is_high_std),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地块主表';

-- 10. 土壤剖面表
DROP TABLE IF EXISTS t_soil_profile;
CREATE TABLE t_soil_profile (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    farmland_id     BIGINT          NOT NULL                    COMMENT '关联地块ID',
    sample_year     INT             NOT NULL                    COMMENT '采样年份',
    ph              DECIMAL(4,1)                                COMMENT 'pH值',
    organic_matter  DECIMAL(8,2)                                COMMENT '有机质含量 (g/kg)',
    total_n         DECIMAL(8,2)                                COMMENT '全氮含量 (g/kg)',
    avail_p         DECIMAL(8,2)                                COMMENT '有效磷含量 (mg/kg)',
    avail_k         DECIMAL(8,2)                                COMMENT '速效钾含量 (mg/kg)',
    soil_texture    VARCHAR(50)                                 COMMENT '土壤质地: 砂土/壤土/粘土/砂壤土',
    sampling_depth  VARCHAR(20)     DEFAULT '0-20cm'            COMMENT '采样深度',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    KEY idx_farmland_id (farmland_id),
    KEY idx_sample_year (sample_year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='土壤剖面表';

-- 11. 作物记录表
DROP TABLE IF EXISTS t_crop_record;
CREATE TABLE t_crop_record (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    farmland_id     BIGINT          NOT NULL                    COMMENT '关联地块ID',
    crop_type       VARCHAR(50)     NOT NULL                    COMMENT '作物类型: WHEAT=小麦, CORN=玉米, COTTON=棉花, PEANUT=花生',
    variety         VARCHAR(100)                                COMMENT '品种名称 (如 济麦22/郑单958)',
    season          VARCHAR(20)                                 COMMENT '种植季: SPRING=春播, SUMMER=夏播, AUTUMN=秋播, WINTER=冬播',
    sow_date        DATE                                        COMMENT '播种日期',
    harvest_date    DATE                                        COMMENT '收获日期',
    density         DECIMAL(10,2)                               COMMENT '种植密度 (株/亩)',
    expected_yield  DECIMAL(10,2)                               COMMENT '预估产量 (公斤/亩)',
    actual_yield    DECIMAL(10,2)                               COMMENT '实际产量 (公斤/亩)',
    yield_unit      VARCHAR(10)     DEFAULT 'kg/亩'              COMMENT '产量单位',
    fertilizer_used TEXT                                        COMMENT '施肥情况 (JSON)',
    pesticide_used  TEXT                                        COMMENT '用药情况 (JSON)',
    status          VARCHAR(20)     DEFAULT 'GROWING'           COMMENT '状态: PLANTED=已播种, GROWING=生长中, HARVESTED=已收获',
    remark          TEXT                                        COMMENT '备注',
    create_by       BIGINT                                      COMMENT '创建人ID',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_farmland_id (farmland_id),
    KEY idx_crop_type (crop_type),
    KEY idx_season (season),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作物记录表';

-- 12. 设施大棚表
DROP TABLE IF EXISTS t_greenhouse;
CREATE TABLE t_greenhouse (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    farmland_id     BIGINT                                      COMMENT '关联地块ID',
    greenhouse_code VARCHAR(32)     NOT NULL UNIQUE             COMMENT '大棚编码',
    greenhouse_type VARCHAR(50)                                 COMMENT '大棚类型: SOLAR=日光温室, PLASTIC=塑料大棚, MULTI_SPAN=连栋温室',
    structure       VARCHAR(100)                                COMMENT '结构描述',
    area_mu         DECIMAL(10,2)                               COMMENT '面积(亩)',
    length_m        DECIMAL(10,2)                               COMMENT '长度(米)',
    width_m         DECIMAL(10,2)                               COMMENT '宽度(米)',
    height_m        DECIMAL(10,2)                               COMMENT '高度(米)',
    cover_material  VARCHAR(50)                                 COMMENT '覆盖材料: PE膜/PVC膜/PC板/玻璃',
    is_heated       TINYINT         DEFAULT 0                   COMMENT '是否加温: 1=是, 0=否',
    current_crop    VARCHAR(100)                                COMMENT '当前种植作物',
    status          VARCHAR(20)     DEFAULT 'ACTIVE'            COMMENT '状态: ACTIVE=使用中, IDLE=闲置, MAINTAIN=维护中',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_farmland_id (farmland_id),
    KEY idx_greenhouse_type (greenhouse_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设施大棚表';

-- ============================================================
-- 第三部分: 物联网设备相关表
-- ============================================================

-- 13. 设备表
DROP TABLE IF EXISTS t_device;
CREATE TABLE t_device (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    device_code     VARCHAR(50)     NOT NULL UNIQUE             COMMENT '设备编码',
    device_name     VARCHAR(100)    NOT NULL                    COMMENT '设备名称',
    device_type     VARCHAR(50)     NOT NULL                    COMMENT '设备类型: SOIL_SENSOR=土壤传感器, WEATHER_STATION=气象站, CAMERA=摄像头, PUMP=水泵控制器, GATEWAY=边缘网关',
    farmland_id     BIGINT                                      COMMENT '关联地块ID (可为空)',
    district_code   VARCHAR(12)                                 COMMENT '所属行政区划',
    lng             DECIMAL(10,7)                               COMMENT '经度',
    lat             DECIMAL(10,7)                               COMMENT '纬度',
    protocol        VARCHAR(20)     DEFAULT 'MQTT'              COMMENT '通信协议: MQTT/Modbus/HTTP/CoAP',
    status          VARCHAR(20)     DEFAULT 'OFFLINE'           COMMENT '状态: ONLINE=在线, OFFLINE=离线, FAULT=故障',
    ip_address      VARCHAR(50)                                 COMMENT 'IP地址',
    port            INT                                         COMMENT '端口号',
    last_heartbeat  DATETIME                                    COMMENT '最后心跳时间',
    battery_level   INT                                         COMMENT '电量百分比 (0-100)',
    signal_strength INT                                         COMMENT '信号强度 (dBm)',
    firmware_version VARCHAR(20)                                COMMENT '固件版本',
    manufacturer    VARCHAR(100)                                COMMENT '制造商',
    install_date    DATE                                        COMMENT '安装日期',
    remark          TEXT                                        COMMENT '备注',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_device_type (device_type),
    KEY idx_farmland_id (farmland_id),
    KEY idx_district_code (district_code),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物联网设备表';

-- 14. 设备告警表
DROP TABLE IF EXISTS t_device_alert;
CREATE TABLE t_device_alert (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    device_id       BIGINT          NOT NULL                    COMMENT '关联设备ID',
    alert_type      VARCHAR(50)     NOT NULL                    COMMENT '告警类型: OFFLINE=离线, THRESHOLD=超阈值, FAULT=故障, BATTERY_LOW=低电量, SIGNAL_WEAK=信号弱',
    alert_level     VARCHAR(20)     DEFAULT 'INFO'             COMMENT '告警级别: INFO=信息, WARNING=警告, CRITICAL=严重',
    metric_name     VARCHAR(50)                                 COMMENT '指标名称 (如 soil_moisture/temperature)',
    metric_value    DECIMAL(10,2)                               COMMENT '指标当前值',
    threshold_value DECIMAL(10,2)                               COMMENT '阈值',
    message         VARCHAR(500)                                COMMENT '告警描述',
    is_resolved     TINYINT         DEFAULT 0                   COMMENT '是否已解决: 1=是, 0=否',
    resolved_by     BIGINT                                      COMMENT '处理人ID',
    resolved_time   DATETIME                                    COMMENT '处理时间',
    resolution_note TEXT                                        COMMENT '处理备注',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '告警时间',
    KEY idx_device_id (device_id),
    KEY idx_alert_type (alert_type),
    KEY idx_alert_level (alert_level),
    KEY idx_is_resolved (is_resolved),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备告警表';

-- ============================================================
-- 第四部分: 初始化测试数据
-- ============================================================

-- --------------------------------------------
-- 4.1 行政区划数据 — 商丘市全境
-- --------------------------------------------
-- 市级
INSERT INTO sys_district (code, name, parent_code, level, sort_order) VALUES
('411400', '商丘市', '0', 1, 1);

-- 区县级 (2区6县1市)
INSERT INTO sys_district (code, name, parent_code, level, sort_order) VALUES
('411402', '梁园区',     '411400', 2, 1),
('411403', '睢阳区',     '411400', 2, 2),
('411481', '永城市',     '411400', 2, 3),
('411426', '夏邑县',     '411400', 2, 4),
('411425', '虞城县',     '411400', 2, 5),
('411424', '柘城县',     '411400', 2, 6),
('411423', '宁陵县',     '411400', 2, 7),
('411422', '睢县',       '411400', 2, 8),
('411421', '民权县',     '411400', 2, 9);

-- 乡镇级 (每个区县2-3个乡镇)
INSERT INTO sys_district (code, name, parent_code, level, sort_order) VALUES
-- 梁园区
('411402001', '平原街道',   '411402', 3, 1),
('411402002', '双八镇',     '411402', 3, 2),
('411402003', '谢集镇',     '411402', 3, 3),
-- 睢阳区
('411403001', '古城街道',   '411403', 3, 1),
('411403002', '宋集镇',     '411403', 3, 2),
('411403003', '冯桥镇',     '411403', 3, 3),
-- 永城市
('411481001', '演集镇',     '411481', 3, 1),
('411481002', '芒山镇',     '411481', 3, 2),
('411481003', '薛湖镇',     '411481', 3, 3),
-- 夏邑县
('411426001', '城关镇',     '411426', 3, 1),
('411426002', '会亭镇',     '411426', 3, 2),
-- 虞城县
('411425001', '城关镇',     '411425', 3, 1),
('411425002', '利民镇',     '411425', 3, 2),
-- 柘城县
('411424001', '城关镇',     '411424', 3, 1),
('411424002', '起台镇',     '411424', 3, 2),
-- 宁陵县
('411423001', '城关镇',     '411423', 3, 1),
('411423002', '柳河镇',     '411423', 3, 2),
-- 睢县
('411422001', '城关镇',     '411422', 3, 1),
('411422002', '周堂镇',     '411422', 3, 2),
-- 民权县
('411421001', '城关镇',     '411421', 3, 1),
('411421002', '龙塘镇',     '411421', 3, 2);

-- --------------------------------------------
-- 4.2 部门数据
-- --------------------------------------------
INSERT INTO sys_department (id, dept_name, parent_id, dept_code, leader, phone, sort_order) VALUES
(1,  '商丘市农业农村局',      0,    'SQ-001', '张建国', '0370-3288001', 1),
(2,  '农田建设管理科',         1,    'SQ-002', '李明辉', '0370-3288011', 2),
(3,  '种植业管理科',           1,    'SQ-003', '王建华', '0370-3288012', 3),
(4,  '农业信息化中心',         1,    'SQ-004', '赵志强', '0370-3288020', 4),
(5,  '农技推广中心',           1,    'SQ-005', '刘永刚', '0370-3288030', 5),
(6,  '植保植检站',             1,    'SQ-006', '陈文斌', '0370-3288035', 6),
(7,  '土肥站',                 1,    'SQ-007', '周建国', '0370-3288040', 7),
(8,  '梁园区农业农村局',       1,    'LY-001', '马文才', '0370-2278001', 8),
(9,  '睢阳区农业农村局',       1,    'SY-001', '韩建国', '0370-3278001', 9),
(10, '永城市农业农村局',       1,    'YC-001', '孙德胜', '0370-5117001', 10),
(11, '夏邑县农业农村局',       1,    'XY-001', '曹向辉', '0370-6211001', 11),
(12, '虞城县农业农村局',       1,    'YC-002', '田永胜', '0370-4112001', 12);

-- --------------------------------------------
-- 4.3 菜单权限数据 (系统管理 + 农田管理 + 设备管理 + 首页)
-- --------------------------------------------
-- 一级目录
INSERT INTO sys_menu (id, menu_name, parent_id, menu_type, path, component, icon, sort_order, status) VALUES
(1,  '首页',         0, 'DIRECTORY', '/dashboard',    '',             'DataAnalysis', 1, 1),
(2,  '系统管理',     0, 'DIRECTORY', '/system',       '',             'Setting',      2, 1),
(3,  '农田管理',     0, 'DIRECTORY', '/farmland',     '',             'MapLocation',  3, 1),
(4,  '设备管理',     0, 'DIRECTORY', '/device',       '',             'Monitor',      4, 1);

-- 首页子菜单
INSERT INTO sys_menu (id, menu_name, parent_id, menu_type, path, component, perms, icon, sort_order, status) VALUES
(10, '仪表盘',       1, 'MENU',    '/dashboard',     'Dashboard',           'dashboard:view',    'Odometer',    1, 1);

-- 系统管理子菜单
INSERT INTO sys_menu (id, menu_name, parent_id, menu_type, path, component, perms, icon, sort_order, status) VALUES
(20, '用户管理',     2, 'MENU',    '/system/user',   'system/UserManagement',   'sys:user:list',    'User',         1, 1),
(21, '角色管理',     2, 'MENU',    '/system/role',   'system/RoleManagement',   'sys:role:list',    'Avatar',       2, 1),
(22, '菜单管理',     2, 'MENU',    '/system/menu',   'system/MenuManagement',   'sys:menu:list',    'Menu',         3, 1),
(23, '部门管理',     2, 'MENU',    '/system/dept',   'system/DepartmentManagement', 'sys:dept:list', 'OfficeBuilding', 4, 1),
(24, '审计日志',     2, 'MENU',    '/system/audit-log', 'system/AuditLog',     'sys:audit:list',   'Document',     5, 1);

-- 用户管理按钮权限
INSERT INTO sys_menu (id, menu_name, parent_id, menu_type, perms, sort_order, status) VALUES
(201, '用户新增', 20, 'BUTTON', 'sys:user:add',    1, 1),
(202, '用户编辑', 20, 'BUTTON', 'sys:user:edit',   2, 1),
(203, '用户删除', 20, 'BUTTON', 'sys:user:delete', 3, 1),
(204, '重置密码', 20, 'BUTTON', 'sys:user:resetPwd', 4, 1);

-- 角色管理按钮权限
INSERT INTO sys_menu (id, menu_name, parent_id, menu_type, perms, sort_order, status) VALUES
(211, '角色新增', 21, 'BUTTON', 'sys:role:add',    1, 1),
(212, '角色编辑', 21, 'BUTTON', 'sys:role:edit',   2, 1),
(213, '角色删除', 21, 'BUTTON', 'sys:role:delete', 3, 1),
(214, '分配权限', 21, 'BUTTON', 'sys:role:assignMenu', 4, 1);

-- 菜单管理按钮权限
INSERT INTO sys_menu (id, menu_name, parent_id, menu_type, perms, sort_order, status) VALUES
(221, '菜单新增', 22, 'BUTTON', 'sys:menu:add',    1, 1),
(222, '菜单编辑', 22, 'BUTTON', 'sys:menu:edit',   2, 1),
(223, '菜单删除', 22, 'BUTTON', 'sys:menu:delete', 3, 1);

-- 部门管理按钮权限
INSERT INTO sys_menu (id, menu_name, parent_id, menu_type, perms, sort_order, status) VALUES
(231, '部门新增', 23, 'BUTTON', 'sys:dept:add',    1, 1),
(232, '部门编辑', 23, 'BUTTON', 'sys:dept:edit',   2, 1),
(233, '部门删除', 23, 'BUTTON', 'sys:dept:delete', 3, 1);

-- 农田管理子菜单
INSERT INTO sys_menu (id, menu_name, parent_id, menu_type, path, component, perms, icon, sort_order, status) VALUES
(30, '地块管理',     3, 'MENU',    '/farmland/list',  'farmland/FarmlandList',   'farmland:list',    'Grid',       1, 1),
(31, '地块地图',     3, 'MENU',    '/farmland/map',   'farmland/FarmlandMap',    'farmland:map',     'MapView',    2, 1);

-- 地块管理按钮权限
INSERT INTO sys_menu (id, menu_name, parent_id, menu_type, perms, sort_order, status) VALUES
(301, '地块新增', 30, 'BUTTON', 'farmland:add',    1, 1),
(302, '地块编辑', 30, 'BUTTON', 'farmland:edit',   2, 1),
(303, '地块删除', 30, 'BUTTON', 'farmland:delete', 3, 1);

-- 设备管理子菜单
INSERT INTO sys_menu (id, menu_name, parent_id, menu_type, path, component, perms, icon, sort_order, status) VALUES
(40, '设备列表',     4, 'MENU',    '/device/list',    'device/DeviceList',       'device:list',      'Cpu',        1, 1),
(41, '设备告警',     4, 'MENU',    '/device/alert',   'device/DeviceAlert',      'device:alert:list', 'WarningFilled', 2, 1);

-- 设备管理按钮权限
INSERT INTO sys_menu (id, menu_name, parent_id, menu_type, perms, sort_order, status) VALUES
(401, '设备新增', 40, 'BUTTON', 'device:add',    1, 1),
(402, '设备编辑', 40, 'BUTTON', 'device:edit',   2, 1),
(403, '设备删除', 40, 'BUTTON', 'device:delete', 3, 1);

-- --------------------------------------------
-- 4.4 角色数据 (5个角色)
-- --------------------------------------------
INSERT INTO sys_role (id, role_name, role_code, description) VALUES
(1, '系统管理员',  'SYSTEM_ADMIN', '拥有系统全部权限，管理用户/角色/菜单/系统配置'),
(2, '市级管理员',  'CITY_ADMIN',   '查看全市数据，管理市级农情，进行决策分析'),
(3, '乡镇管理员',  'TOWN_ADMIN',   '管理本乡镇农田/农户/设备，上报农情数据'),
(4, '农技人员',    'TECHNICIAN',   '提供农技指导，确认病虫害诊断，推荐种植方案'),
(5, '农户',        'FARMER',       '查看自家地块信息，上报农事记录，使用AI问答');

-- --------------------------------------------
-- 4.5 角色菜单分配
-- --------------------------------------------
-- 系统管理员: 拥有所有菜单 (menu ID 1-403)
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE status = 1;

-- 市级管理员: 仪表盘 + 农田管理 + 设备管理 (无系统管理按钮)
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 1), (2, 10),   -- 首页
(2, 3), (2, 30), (2, 31), (2, 301), (2, 302), (2, 303),  -- 农田管理
(2, 4), (2, 40), (2, 41), (2, 401), (2, 402), (2, 403); -- 设备管理

-- 乡镇管理员: 仪表盘 + 农田管理(查看) + 设备管理(查看)
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3, 1), (3, 10),   -- 首页
(3, 3), (3, 30), (3, 31),  -- 农田管理(无按钮权限)
(3, 4), (3, 40), (3, 41); -- 设备管理(无按钮权限)

-- 农技人员: 仪表盘 + 农田管理(查看+编辑)
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(4, 1), (4, 10),   -- 首页
(4, 3), (4, 30), (4, 301), (4, 302),  -- 农田管理(含新增编辑)
(4, 4), (4, 40);   -- 设备查看

-- 农户: 仅仪表盘
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(5, 1), (5, 10);

-- --------------------------------------------
-- 4.6 测试用户数据 (密码: 123456, BCrypt加密)
-- BCrypt hash for "123456": $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
-- --------------------------------------------
INSERT INTO sys_user (id, username, password, real_name, phone, email, dept_id, district_code, status, is_admin) VALUES
(1, 'admin',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '系统管理员', '13800000001', 'admin@sqagri.gov.cn',   1,  '411400', 1, 1),
(2, 'city1',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '张建国',     '13800000002', 'zhangjg@sqagri.gov.cn', 1,  '411400', 1, 0),
(3, 'town1',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '马文才',     '13800000003', 'mawc@sqagri.gov.cn',    8,  '411402', 1, 0),
(4, 'tech1',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '刘永刚',     '13800000004', 'liuyg@sqagri.gov.cn',   5,  '411400', 1, 0),
(5, 'farmer1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '李大爷',     '13800000005', 'farmer1@example.com',   NULL, '411402001', 1, 0);

-- --------------------------------------------
-- 4.7 用户角色分配
-- --------------------------------------------
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),  -- admin → 系统管理员
(2, 2),  -- city1 → 市级管理员
(3, 3),  -- town1 → 乡镇管理员
(4, 4),  -- tech1 → 农技人员
(5, 5);  -- farmer1 → 农户

-- --------------------------------------------
-- 4.8 测试地块数据 (15条，覆盖各区县)
-- --------------------------------------------
INSERT INTO t_farmland (id, farmland_code, farmland_name, district_code, town_id, village_name, area_mu, land_type, soil_type, owner_type, owner_name, irrigation_type, is_high_std, lng, lat, status) VALUES
(1,  'SQ-LY-001', '梁园区平原街道1号田',   '411402', 1, '小李庄村',   120.50, 'CULTIVATED', '潮土',    'HOUSEHOLD',   '李大爷',     'SPRINKLER', 1, 115.654321, 34.432110, 'ACTIVE'),
(2,  'SQ-LY-002', '梁园区双八镇小麦田',     '411402', 2, '王庄村',     85.30,  'CULTIVATED', '两合土',  'COLLECTIVE',  '双八镇农业合作社', 'DRIP', 1, 115.673210, 34.451230, 'ACTIVE'),
(3,  'SQ-LY-003', '梁园区谢集蔬菜基地',     '411402', 3, '谢集村',     45.00,  'GREENHOUSE', '潮土',    'TRANSFERRED', '绿源农业公司', 'DRIP', 1, 115.689100, 34.425670, 'ACTIVE'),
(4,  'SQ-SY-001', '睢阳区古城街道高标准田', '411403', 4, '东关村',     200.00, 'CULTIVATED', '潮土',    'COLLECTIVE',  '古城农业合作社', 'SPRINKLER', 1, 115.612340, 34.389120, 'ACTIVE'),
(5,  'SQ-SY-002', '睢阳区宋集镇示范田',     '411403', 5, '宋集村',     150.80, 'CULTIVATED', '砂姜黑土','HOUSEHOLD',   '张德福',     'FLOOD', 0, 115.591230, 34.356780, 'ACTIVE'),
(6,  'SQ-YC-001', '永城市演集镇高产田',     '411481', 7, '演集村',     300.00, 'CULTIVATED', '潮土',    'COLLECTIVE',  '演集农业公司', 'SPRINKLER', 1, 116.373210, 33.928910, 'ACTIVE'),
(7,  'SQ-YC-002', '永城市芒山镇小麦基地',   '411481', 8, '芒山村',     180.00, 'CULTIVATED', '两合土',  'HOUSEHOLD',   '王永强',     'SPRINKLER', 1, 116.412340, 33.967890, 'ACTIVE'),
(8,  'SQ-YC-003', '永城市薛湖镇玉米田',     '411481', 9, '薛湖村',     95.60,  'CULTIVATED', '潮土',    'HOUSEHOLD',   '赵志刚',     'FLOOD', 0, 116.398760, 33.951230, 'ACTIVE'),
(9,  'SQ-XY-001', '夏邑县城关镇棉花田',     '411426', 10, '北关村',    75.00,  'CULTIVATED', '潮土',    'HOUSEHOLD',   '陈光明',     'DRIP', 0, 116.123450, 34.234560, 'ACTIVE'),
(10, 'SQ-XY-002', '夏邑县会亭镇花生基地',   '411426', 11, '会亭村',    110.00, 'CULTIVATED', '砂土',    'TRANSFERRED', '夏邑花生合作社', 'DRIP', 1, 116.156780, 34.212340, 'ACTIVE'),
(11, 'SQ-YU-001', '虞城县城关镇小麦田',     '411425', 12, '南关村',    135.00, 'CULTIVATED', '潮土',    'HOUSEHOLD',   '刘明辉',     'SPRINKLER', 1, 115.845670, 34.398760, 'ACTIVE'),
(12, 'SQ-ZC-001', '柘城县城关镇玉米田',     '411424', 14, '东街村',    88.00,  'CULTIVATED', '潮土',    'HOUSEHOLD',   '孙建国',     'FLOOD', 0, 115.298760, 34.076540, 'ACTIVE'),
(13, 'SQ-NL-001', '宁陵县城关镇生态田',     '411423', 16, '西关村',    160.00, 'CULTIVATED', '两合土',  'COLLECTIVE',  '宁陵县农业合作社', 'SPRINKLER', 1, 115.318760, 34.451230, 'ACTIVE'),
(14, 'SQ-SX-001', '睢县城关镇高标准田',     '411422', 18, '南门村',    140.00, 'CULTIVATED', '潮土',    'COLLECTIVE',  '睢县粮丰合作社', 'DRIP', 1, 115.067890, 34.417890, 'ACTIVE'),
(15, 'SQ-MQ-001', '民权县城关镇花生田',     '411421', 20, '北关村',    92.50,  'CULTIVATED', '砂土',    'HOUSEHOLD',   '吴建国',     'DRIP', 0, 115.138760, 34.652340, 'ACTIVE');

-- --------------------------------------------
-- 4.9 测试土壤数据
-- --------------------------------------------
INSERT INTO t_soil_profile (farmland_id, sample_year, ph, organic_matter, total_n, avail_p, avail_k, soil_texture, sampling_depth) VALUES
(1, 2025, 7.2, 18.50, 1.25, 25.30, 180.00, '壤土',   '0-20cm'),
(1, 2024, 7.1, 17.80, 1.20, 23.10, 175.00, '壤土',   '0-20cm'),
(4, 2025, 7.5, 20.10, 1.35, 28.50, 195.00, '壤土',   '0-20cm'),
(6, 2025, 7.0, 22.30, 1.50, 30.20, 210.00, '壤土',   '0-20cm'),
(7, 2025, 6.8, 16.70, 1.10, 20.50, 160.00, '砂壤土', '0-20cm'),
(10, 2025, 6.5, 15.30, 0.95, 18.30, 145.00, '砂土',   '0-20cm'),
(11, 2025, 7.3, 19.20, 1.28, 26.80, 188.00, '壤土',   '0-20cm'),
(13, 2025, 7.4, 21.50, 1.42, 29.10, 200.00, '壤土',   '0-20cm'),
(14, 2025, 7.1, 18.90, 1.22, 24.70, 182.00, '壤土',   '0-20cm');

-- --------------------------------------------
-- 4.10 测试作物记录 (当前种植季)
-- --------------------------------------------
INSERT INTO t_crop_record (farmland_id, crop_type, variety, season, sow_date, density, expected_yield, status) VALUES
(1,  'WHEAT',  '济麦22',   'WINTER', '2025-10-15', 25000.00, 550.00, 'GROWING'),
(2,  'WHEAT',  '郑麦9023', 'WINTER', '2025-10-18', 26000.00, 520.00, 'GROWING'),
(4,  'WHEAT',  '周麦36',   'WINTER', '2025-10-12', 25500.00, 580.00, 'GROWING'),
(5,  'CORN',   '郑单958',  'SUMMER', '2026-06-05', 4500.00,  620.00, 'PLANTED'),
(6,  'WHEAT',  '济麦22',   'WINTER', '2025-10-20', 25000.00, 560.00, 'GROWING'),
(7,  'WHEAT',  '百农207',  'WINTER', '2025-10-16', 25500.00, 540.00, 'GROWING'),
(8,  'CORN',   '先玉335',  'SUMMER', '2026-06-08', 4600.00,  600.00, 'PLANTED'),
(9,  'COTTON', '鲁棉研28', 'SPRING', '2026-04-20', 3500.00,  280.00, 'GROWING'),
(10, 'PEANUT', '豫花37',   'SPRING', '2026-05-01', 9000.00,  350.00, 'GROWING'),
(11, 'WHEAT',  '济麦22',   'WINTER', '2025-10-14', 25000.00, 555.00, 'GROWING'),
(12, 'CORN',   '郑单958',  'SUMMER', '2026-06-03', 4400.00,  610.00, 'PLANTED'),
(13, 'WHEAT',  '周麦36',   'WINTER', '2025-10-17', 25500.00, 570.00, 'GROWING'),
(14, 'WHEAT',  '百农207',  'WINTER', '2025-10-19', 25000.00, 545.00, 'GROWING'),
(15, 'PEANUT', '豫花37',   'SPRING', '2026-05-05', 9200.00,  340.00, 'GROWING');

-- --------------------------------------------
-- 4.11 测试大棚数据
-- --------------------------------------------
INSERT INTO t_greenhouse (greenhouse_code, farmland_id, greenhouse_type, structure, area_mu, length_m, width_m, height_m, cover_material, is_heated, current_crop, status) VALUES
('GH-LY-001', 3, 'SOLAR',     '钢架结构',  3.50, 80.00,  29.00, 4.50, 'PE膜',  1, '番茄',   'ACTIVE'),
('GH-LY-002', 3, 'SOLAR',     '钢架结构',  4.00, 90.00,  29.00, 4.50, 'PE膜',  1, '黄瓜',   'ACTIVE'),
('GH-LY-003', 3, 'PLASTIC',   '竹木混合',  2.00, 60.00,  22.00, 3.00, 'PE膜',  0, '辣椒',   'ACTIVE'),
('GH-XY-001', 9, 'MULTI_SPAN','连栋钢架',  10.00,120.00, 55.00, 5.50, 'PC板',  1, '草莓',   'ACTIVE'),
('GH-SX-001', 14,'PLASTIC',   '钢架结构',  1.50, 50.00,  20.00, 3.20, 'PE膜',  0, '豆角',   'IDLE');

-- --------------------------------------------
-- 4.12 测试设备数据
-- --------------------------------------------
INSERT INTO t_device (device_code, device_name, device_type, farmland_id, district_code, lng, lat, protocol, status, last_heartbeat, battery_level, manufacturer, install_date) VALUES
('DEV-SOIL-001', '梁园区1号土壤传感器',    'SOIL_SENSOR',    1,  '411402', 115.654400, 34.432200, 'MQTT',  'ONLINE', NOW(), 85, '农芯科技',  '2025-12-01'),
('DEV-SOIL-002', '梁园区2号土壤传感器',    'SOIL_SENSOR',    2,  '411402', 115.673300, 34.451300, 'MQTT',  'ONLINE', NOW(), 72, '农芯科技',  '2025-12-05'),
('DEV-WS-001',   '梁园区气象站',           'WEATHER_STATION',NULL, '411402', 115.660000, 34.440000, 'MQTT',  'ONLINE', NOW(), 90, '华云气象',  '2025-10-15'),
('DEV-CAM-001',  '梁园区1号摄像头',        'CAMERA',         1,  '411402', 115.654500, 34.432300, 'HTTP',  'ONLINE', NOW(), 65, '海康威视',  '2025-12-10'),
('DEV-PUMP-001', '梁园区1号水泵控制器',    'PUMP',           1,  '411402', 115.654200, 34.432000, 'Modbus','ONLINE', NOW(), NULL, '中科灌溉',  '2025-11-20'),
('DEV-SOIL-003', '睢阳区1号土壤传感器',    'SOIL_SENSOR',    4,  '411403', 115.612500, 34.389200, 'MQTT',  'ONLINE', NOW(), 80, '农芯科技',  '2025-12-15'),
('DEV-SOIL-004', '永城1号土壤传感器',      'SOIL_SENSOR',    6,  '411481', 116.373300, 33.929000, 'MQTT',  'ONLINE', NOW(), 78, '农芯科技',  '2026-01-10'),
('DEV-WS-002',   '永城气象站',             'WEATHER_STATION',NULL, '411481', 116.380000, 33.935000, 'MQTT',  'ONLINE', NOW(), 88, '华云气象',  '2025-11-01'),
('DEV-SOIL-005', '夏邑1号土壤传感器',      'SOIL_SENSOR',    9,  '411426', 116.123600, 34.234700, 'MQTT',  'OFFLINE', '2026-06-20 08:30:00', 20, '农芯科技', '2026-02-01'),
('DEV-CAM-002',  '夏邑1号摄像头',          'CAMERA',         10, '411426', 116.156900, 34.212500, 'HTTP',  'ONLINE', NOW(), 55, '海康威视', '2026-02-10'),
('DEV-SOIL-006', '虞城1号土壤传感器',      'SOIL_SENSOR',    11, '411425', 115.845800, 34.398900, 'MQTT',  'FAULT', '2026-06-22 14:15:00', 15, '农芯科技', '2026-03-01'),
('DEV-GW-001',   '虞城边缘网关',           'GATEWAY',        NULL,'411425', 115.846000, 34.399000, 'MQTT',  'ONLINE', NOW(), NULL, '华为技术', '2026-03-01'),
('DEV-SOIL-007', '柘城1号土壤传感器',      'SOIL_SENSOR',    12, '411424', 115.298900, 34.076700, 'MQTT',  'ONLINE', NOW(), 68, '农芯科技',  '2026-03-15'),
('DEV-SOIL-008', '宁陵1号土壤传感器',      'SOIL_SENSOR',    13, '411423', 115.318900, 34.451400, 'MQTT',  'ONLINE', NOW(), 75, '农芯科技',  '2026-04-01'),
('DEV-SOIL-009', '民权1号土壤传感器',      'SOIL_SENSOR',    15, '411421', 115.138900, 34.652500, 'MQTT',  'ONLINE', NOW(), 82, '农芯科技',  '2026-04-10');

-- --------------------------------------------
-- 4.13 测试设备告警数据
-- --------------------------------------------
INSERT INTO t_device_alert (device_id, alert_type, alert_level, metric_name, metric_value, threshold_value, message, is_resolved, create_time) VALUES
(9,  'OFFLINE',     'WARNING',  'heartbeat',   0,      1,    '夏邑1号土壤传感器离线超过48小时', 0, '2026-06-22 08:30:00'),
(9,  'BATTERY_LOW', 'WARNING',  'battery',     20.00,  20.00,'夏邑1号土壤传感器电量过低', 0, '2026-06-21 08:30:00'),
(11, 'FAULT',       'CRITICAL', 'soil_moisture',-99.00, 0,   '虞城1号土壤传感器数据异常，疑似硬件故障', 0, '2026-06-22 14:15:00'),
(1,  'THRESHOLD',   'INFO',     'soil_moisture',15.30,  15.00,'梁园区1号田土壤湿度低于灌溉阈值', 1, '2026-06-20 10:00:00'),
(5,  'THRESHOLD',   'INFO',     'flow_rate',    0,      0.50, '梁园区1号水泵流量异常，可能堵塞', 0, '2026-06-24 09:00:00'),
(10, 'SIGNAL_WEAK', 'WARNING',  'signal',       -85.00, -80.00,'夏邑1号摄像头信号弱，图片传输延迟', 0, '2026-06-23 16:30:00');

-- ============================================================
-- 第五部分: 农事管理相关表 (Phase 2)
-- ============================================================

-- 15. 农事任务表
DROP TABLE IF EXISTS t_farming_task;
CREATE TABLE t_farming_task (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    farmland_id     BIGINT          NOT NULL                    COMMENT '关联地块ID',
    task_type       VARCHAR(30)     NOT NULL                    COMMENT '任务类型: SOW=播种, FERTILIZE=施肥, SPRAY=施药, IRRIGATE=灌溉, HARVEST=收获, TILLAGE=耕作',
    task_name       VARCHAR(100)    NOT NULL                    COMMENT '任务名称',
    planned_date    DATE                                        COMMENT '计划日期',
    actual_date     DATE                                        COMMENT '实际执行日期',
    status          VARCHAR(20)     DEFAULT 'PENDING'           COMMENT '状态: PENDING=待执行, IN_PROGRESS=进行中, COMPLETED=已完成, CANCELLED=已取消',
    operator_name   VARCHAR(50)                                 COMMENT '执行人',
    detail          TEXT                                        COMMENT '任务详情 (JSON)',
    weather_cond    VARCHAR(50)                                 COMMENT '天气条件',
    temperature     DECIMAL(5,1)                                COMMENT '温度(℃)',
    humidity        DECIMAL(5,1)                                COMMENT '湿度(%)',
    cost_yuan       DECIMAL(10,2)                               COMMENT '费用(元)',
    remark          TEXT                                        COMMENT '备注',
    create_by       BIGINT                                      COMMENT '创建人ID',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_farmland_id (farmland_id),
    KEY idx_task_type (task_type),
    KEY idx_status (status),
    KEY idx_planned_date (planned_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农事任务表';

-- 16. 施肥记录表
DROP TABLE IF EXISTS t_fertilizer_log;
CREATE TABLE t_fertilizer_log (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    farmland_id     BIGINT          NOT NULL                    COMMENT '关联地块ID',
    task_id         BIGINT                                      COMMENT '关联任务ID',
    fertilizer_name VARCHAR(100)    NOT NULL                    COMMENT '肥料名称',
    category        VARCHAR(30)                                 COMMENT '类别: NITROGEN=氮肥, PHOSPHATE=磷肥, POTASH=钾肥, COMPOUND=复合肥, ORGANIC=有机肥',
    dosage_kg_mu    DECIMAL(10,2)                               COMMENT '用量(公斤/亩)',
    total_amount_kg DECIMAL(10,2)                               COMMENT '总用量(公斤)',
    method          VARCHAR(50)                                 COMMENT '施肥方式: BROADCAST=撒施, FURROW=沟施, FOLIAR=叶面喷施, DRIP=滴灌施肥',
    apply_date      DATE                                        COMMENT '施肥日期',
    operator_name   VARCHAR(50)                                 COMMENT '操作人',
    cost_yuan       DECIMAL(10,2)                               COMMENT '费用(元)',
    remark          TEXT                                        COMMENT '备注',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    KEY idx_farmland_id (farmland_id),
    KEY idx_apply_date (apply_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='施肥记录表';

-- 17. 施药记录表
DROP TABLE IF EXISTS t_pesticide_log;
CREATE TABLE t_pesticide_log (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    farmland_id     BIGINT          NOT NULL                    COMMENT '关联地块ID',
    task_id         BIGINT                                      COMMENT '关联任务ID',
    pesticide_name  VARCHAR(100)    NOT NULL                    COMMENT '农药名称',
    category        VARCHAR(30)                                 COMMENT '类别: INSECTICIDE=杀虫剂, FUNGICIDE=杀菌剂, HERBICIDE=除草剂, GROWTH_REG=生长调节剂',
    active_ingredient VARCHAR(200)                              COMMENT '有效成分',
    concentration   VARCHAR(100)                                COMMENT '浓度/稀释倍数',
    dosage_ml_mu    DECIMAL(10,2)                               COMMENT '用量(毫升/亩)',
    total_amount    DECIMAL(10,2)                               COMMENT '总用量',
    method          VARCHAR(50)                                 COMMENT '施药方式: SPRAY=喷雾, DUST=喷粉, SOIL_TREAT=土壤处理',
    apply_date      DATE                                        COMMENT '施药日期',
    safety_interval INT                                         COMMENT '安全间隔期(天)',
    operator_name   VARCHAR(50)                                 COMMENT '操作人',
    cost_yuan       DECIMAL(10,2)                               COMMENT '费用(元)',
    remark          TEXT                                        COMMENT '备注',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    KEY idx_farmland_id (farmland_id),
    KEY idx_apply_date (apply_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='施药记录表';

-- 18. 灌溉记录表
DROP TABLE IF EXISTS t_irrigation_log;
CREATE TABLE t_irrigation_log (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    farmland_id     BIGINT          NOT NULL                    COMMENT '关联地块ID',
    task_id         BIGINT                                      COMMENT '关联任务ID',
    water_volume_m3 DECIMAL(10,2)   NOT NULL                    COMMENT '用水量(立方米)',
    method          VARCHAR(50)                                 COMMENT '灌溉方式: SPRINKLER=喷灌, DRIP=滴灌, FLOOD=漫灌, SEEPAGE=渗灌',
    duration_min    INT                                         COMMENT '灌溉时长(分钟)',
    start_time      DATETIME                                    COMMENT '开始时间',
    end_time        DATETIME                                    COMMENT '结束时间',
    soil_moisture_before DECIMAL(4,1)                           COMMENT '灌溉前土壤湿度(%)',
    soil_moisture_after  DECIMAL(4,1)                           COMMENT '灌溉后土壤湿度(%)',
    rainfall_mm     DECIMAL(5,1)                                COMMENT '同期降雨量(mm)',
    operator_name   VARCHAR(50)                                 COMMENT '操作人',
    cost_yuan       DECIMAL(10,2)                               COMMENT '水费(元)',
    remark          TEXT                                        COMMENT '备注',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    KEY idx_farmland_id (farmland_id),
    KEY idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='灌溉记录表';

-- ============================================================
-- 第六部分: 病虫害监测相关表 (Phase 2)
-- ============================================================

-- 19. 病虫害监测记录表
DROP TABLE IF EXISTS t_pest_detect;
CREATE TABLE t_pest_detect (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    farmland_id     BIGINT          NOT NULL                    COMMENT '关联地块ID',
    pest_name       VARCHAR(100)    NOT NULL                    COMMENT '病虫害名称',
    pest_type       VARCHAR(30)                                 COMMENT '类型: DISEASE=病害, INSECT=虫害, WEED=草害',
    crop_type       VARCHAR(50)                                 COMMENT '受害作物',
    detect_method   VARCHAR(50)                                 COMMENT '监测方式: MANUAL=人工巡查, TRAP=诱捕器, IMAGE=图像识别, DRONE=无人机',
    severity_level  VARCHAR(20)     DEFAULT 'LOW'               COMMENT '严重程度: LOW=轻度, MEDIUM=中度, HIGH=重度, CRITICAL=严重',
    affected_area_mu DECIMAL(8,2)                               COMMENT '受害面积(亩)',
    detect_date     DATE                                        COMMENT '发现日期',
    location_desc   VARCHAR(200)                                COMMENT '位置描述',
    symptom         TEXT                                        COMMENT '症状描述',
    image_url       VARCHAR(500)                                COMMENT '现场图片URL',
    is_confirmed    TINYINT         DEFAULT 0                   COMMENT '是否已确认: 1=是, 0=否',
    confirmed_by    BIGINT                                      COMMENT '确认人ID',
    confirmed_time  DATETIME                                    COMMENT '确认时间',
    lng             DECIMAL(10,7)                               COMMENT '经度',
    lat             DECIMAL(10,7)                               COMMENT '纬度',
    create_by       BIGINT                                      COMMENT '上报人ID',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '上报时间',
    KEY idx_farmland_id (farmland_id),
    KEY idx_pest_type (pest_type),
    KEY idx_severity_level (severity_level),
    KEY idx_detect_date (detect_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='病虫害监测记录表';

-- 20. 病虫害预警表
DROP TABLE IF EXISTS t_pest_warning;
CREATE TABLE t_pest_warning (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    pest_name       VARCHAR(100)    NOT NULL                    COMMENT '病虫害名称',
    warning_level   VARCHAR(20)     NOT NULL                    COMMENT '预警级别: INFO=信息, WARNING=警告, CRITICAL=严重',
    warning_scope   VARCHAR(50)                                 COMMENT '预警范围: DISTRICT=区县级, TOWN=乡镇级, FARMLAND=地块级',
    scope_code      VARCHAR(12)                                 COMMENT '范围编码 (行政区划编码)',
    title           VARCHAR(200)    NOT NULL                    COMMENT '预警标题',
    content         TEXT                                        COMMENT '预警内容',
    suggestion      TEXT                                        COMMENT '防治建议',
    publish_time    DATETIME                                    COMMENT '发布时间',
    expire_time     DATETIME                                    COMMENT '过期时间',
    status          VARCHAR(20)     DEFAULT 'ACTIVE'            COMMENT '状态: ACTIVE=生效中, EXPIRED=已过期, CANCELLED=已取消',
    publish_by      BIGINT                                      COMMENT '发布人ID',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    KEY idx_warning_level (warning_level),
    KEY idx_status (status),
    KEY idx_publish_time (publish_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='病虫害预警表';

-- 21. 病虫害知识库表
DROP TABLE IF EXISTS t_pest_knowledge;
CREATE TABLE t_pest_knowledge (
    id                  BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    pest_name           VARCHAR(100)    NOT NULL                    COMMENT '病虫害名称',
    pest_type           VARCHAR(30)                                 COMMENT '类型',
    scientific_name     VARCHAR(200)                                COMMENT '学名',
    affected_crops      VARCHAR(500)                                COMMENT '受害作物 (逗号分隔)',
    symptom             TEXT                                        COMMENT '症状特征',
    occurrence_rule     TEXT                                        COMMENT '发生规律',
    control_method      TEXT                                        COMMENT '防治方法',
    recommended_pesticide TEXT                                     COMMENT '推荐药剂',
    safety_interval     INT                                         COMMENT '安全间隔期(天)',
    image_url           VARCHAR(500)                                COMMENT '示例图片URL',
    severity_index      INT             DEFAULT 1                   COMMENT '严重程度指数 (1-10)',
    create_time         DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time         DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FULLTEXT idx_pest_name (pest_name),
    KEY idx_pest_type (pest_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='病虫害知识库表';

-- ============================================================
-- 第七部分: Phase 2 测试数据
-- ============================================================

-- 农事任务测试数据
INSERT INTO t_farming_task (farmland_id, task_type, task_name, planned_date, actual_date, status, operator_name, detail, weather_cond, temperature) VALUES
(1, 'SOW',       '冬小麦播种',    '2025-10-15', '2025-10-16', 'COMPLETED', '张大爷', '{"variety":"济麦22","density":35}', '晴', 18.5),
(1, 'FERTILIZE', '小麦返青追肥',  '2026-02-20', '2026-02-20', 'COMPLETED', '张大爷', '{"type":"尿素","amount":15}', '多云', 8.0),
(1, 'SPRAY',     '小麦蚜虫防治',  '2026-04-10', '2026-04-10', 'COMPLETED', '张大爷', '{"pesticide":"吡虫啉","concentration":"1:1000"}', '晴', 22.0),
(1, 'IRRIGATE',  '拔节期灌溉',    '2026-04-01', '2026-04-02', 'COMPLETED', '张大爷', '{"water_amount":60}', '阴', 16.0),
(1, 'HARVEST',   '小麦收获',      '2026-06-10', NULL,         'PENDING',   '张大爷', '{"expected_yield":550}', NULL, NULL),
(2, 'SOW',       '夏玉米播种',    '2026-06-15', NULL,         'PENDING',   '李大叔', '{"variety":"郑单958","density":5}', NULL, NULL),
(2, 'IRRIGATE',  '出苗水',        '2026-06-15', NULL,         'PENDING',   '李大叔', '{"water_amount":30}', NULL, NULL);

-- 施肥记录
INSERT INTO t_fertilizer_log (farmland_id, fertilizer_name, category, dosage_kg_mu, total_amount_kg, method, apply_date, operator_name) VALUES
(1, '尿素',          'NITROGEN',  15.0, 350.0,  'BROADCAST', '2026-02-20', '张大爷'),
(1, '磷酸二铵',      'COMPOUND',  25.0, 580.0,  'FURROW',    '2025-10-15', '张大爷'),
(2, '复合肥(15-15-15)', 'COMPOUND', 40.0, 480.0,  'BROADCAST', '2025-10-20', '李大叔');

-- 施药记录
INSERT INTO t_pesticide_log (farmland_id, pesticide_name, category, concentration, apply_date, safety_interval, operator_name) VALUES
(1, '吡虫啉',    'INSECTICIDE', '1:1000', '2026-04-10', 14, '张大爷'),
(1, '三唑酮',    'FUNGICIDE',   '1:800',  '2026-04-25', 21, '张大爷'),
(2, '烟嘧磺隆',  'HERBICIDE',   '1:500',  '2026-05-01', 30, '李大叔');

-- 灌溉记录
INSERT INTO t_irrigation_log (farmland_id, water_volume_m3, method, duration_min, start_time, end_time, soil_moisture_before, soil_moisture_after, operator_name) VALUES
(1, 60.0, 'SPRINKLER', 120, '2026-04-02 06:00:00', '2026-04-02 08:00:00', 28.5, 65.0, '张大爷'),
(2, 45.0, 'DRIP',      180, '2026-03-15 05:00:00', '2026-03-15 08:00:00', 32.0, 70.0, '李大叔');

-- 病虫害监测记录
INSERT INTO t_pest_detect (farmland_id, pest_name, pest_type, crop_type, detect_method, severity_level, affected_area_mu, detect_date, symptom, is_confirmed) VALUES
(1, '小麦蚜虫',   'INSECT',   'WHEAT', 'MANUAL', 'MEDIUM',  15.5, '2026-04-08', '叶片背面可见蚜虫密集，部分叶片发黄', 1),
(1, '小麦白粉病', 'DISEASE',  'WHEAT', 'IMAGE',  'LOW',      5.0, '2026-04-20', '叶片出现白色粉状物', 0),
(2, '玉米螟',     'INSECT',   'CORN',  'TRAP',   'LOW',      3.0, '2026-05-15', '诱捕器捕获成虫3只', 1);

-- 病虫害预警
INSERT INTO t_pest_warning (pest_name, warning_level, warning_scope, scope_code, title, content, suggestion, publish_time, expire_time, status) VALUES
('小麦蚜虫', 'WARNING', 'TOWN', '411402002', '双八镇小麦蚜虫预警', '近期气温回升，蚜虫繁殖加快。双八镇部分麦田蚜虫密度已达防治指标。', '建议立即喷施吡虫啉或啶虫脒，每亩用量按说明书稀释。注意交替用药避免抗性。', '2026-04-08 10:00:00', '2026-04-18 10:00:00', 'ACTIVE');

-- 病虫害知识库
INSERT INTO t_pest_knowledge (pest_name, pest_type, scientific_name, affected_crops, symptom, occurrence_rule, control_method, recommended_pesticide, safety_interval, severity_index) VALUES
('小麦蚜虫', 'INSECT',  'Sitobion avenae',           '小麦,大麦', '叶片和穗部聚集大量蚜虫，分泌蜜露导致煤污病，影响光合作用', '气温16-25℃最适繁殖，相对湿度40%-80%。商丘地区4月中旬-5月上旬为盛发期。', '1.农业防治：清除田间杂草；2.生物防治：保护瓢虫等天敌；3.化学防治：达防治指标时喷药。', '吡虫啉、啶虫脒、高效氯氟氰菊酯', 14, 7),
('小麦白粉病', 'DISEASE', 'Blumeria graminis f.sp. tritici', '小麦', '叶片和茎秆出现白色粉状霉层，严重时叶片枯黄', '气温15-20℃、相对湿度>70%易发生。密度过大、氮肥过多加重发病。', '1.选用抗病品种；2.合理密植；3.发病初期喷施三唑酮或戊唑醇。', '三唑酮、戊唑醇、嘧菌酯', 21, 5),
('玉米螟',    'INSECT',  'Ostrinia furnacalis',      '玉米,高粱,棉花', '幼虫钻蛀茎秆和果穗，造成折茎和烂穗', '一年2-3代，以老熟幼虫越冬。6月中下旬为一代幼虫为害盛期。', '1.处理越冬寄主；2.释放赤眼蜂；3.大喇叭口期施药。', '辛硫磷颗粒剂、Bt制剂、氯虫苯甲酰胺', 30, 6);

-- ============================================================
-- 初始化完成
-- ============================================================
SELECT '数据库初始化完成！' AS message;
SELECT CONCAT('共创建 ', COUNT(*), ' 张表') AS summary FROM information_schema.tables WHERE table_schema = 'agri_farmland';
