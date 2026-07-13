# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

商丘市农业农村局智能农田管理系统 — 企业级智能农田综合管理平台，覆盖商丘全市约 700 万亩耕地（2区6县1市），集成物联网、卫星遥感、AI 大模型技术。

- **作物类型**: 小麦、玉米大田作物 + 棉花、花生经济作物 + 设施蔬菜大棚
- **用户角色**: 农户 / 农技人员 / 乡镇管理员 / 市级管理员 / 系统管理员
- **数据来源**: 物联网设备 + 哨兵2号卫星遥感 + 气象局API + 人工录入
- **完整需求文档**: `docs/商丘市农业农村局智能农田管理系统-需求设计文档.md`

## 当前代码库状态

项目处于 **Phase 1 后期**（基础平台已基本完成）。已实现：

- `server/` — Spring Boot 单体应用（端口 9090，H2 内存数据库开发模式），含认证授权、系统管理、农田管理、IoT设备、农事管理、病虫害监测、参考数据、**天气服务** 8大业务模块
- `client/` — Vue 3 + Vite 8 前端，20+页面，含数据大屏、GIS地图、7个参考数据视图、系统管理全套CRUD
- `docs/data/` — 10个JSON数据文件（行政区划、农业统计、气候、土壤、作物品种、病虫害、地理标志产品、设施农业、价格、高标准农田）

**尚未实现：** 微服务拆分、AI 引擎、真实数据库（当前H2内存库）、移动端

## 技术栈

### 前端
- Vue 3 (Composition API) + Vite 8
- Element Plus（UI组件库）、ECharts + vue-echarts（图表）、高德地图JSAPI（GIS）
- Pinia（状态管理）、Vue Router 4（路由）、Axios（HTTP）

### 后端
- Spring Boot 4.1.0, Java 21, Maven
- Spring Data JPA + Hibernate Spatial（数据持久化）
- Spring Security + JWT 0.12.6（认证授权）
- Spring AI + DeepSeek（AI集成，已引入依赖）
- H2 Database（开发环境，MySQL兼容模式）

### 数据与中间件（规划）
- MySQL 8.4 + PostGIS, Redis 7, InfluxDB 3, MinIO, RocketMQ 5, EMQX 5, Milvus

### AI（规划）
- Spring AI + DeepSeek V3（已引入依赖）
- Python 3.12 + FastAPI + PyTorch（独立 AI 推理引擎）

## 当前可用的命令

### 前端
```bash
cd client
npm install        # 安装依赖
npm run dev        # 启动开发服务器 (Vite, 默认5173, 代理API到9090)
npm run build      # 生产构建
npm run preview    # 预览生产构建
```

### 后端
```bash
cd server
./mvnw spring-boot:run                    # 启动 Spring Boot (端口9090)
./mvnw test                               # 运行测试
./mvnw clean package -DskipTests          # 构建 JAR
```

### 测试
```bash
# 后端测试
cd server
./mvnw test -pl . -Dtest=ServerApplicationTests

# 前端暂无测试配置
```

### 测试账号
| 账号 | 密码 | 角色 |
|------|------|------|
| admin | 123456 | 系统管理员 |
| city | 123456 | 市级管理员 |
| town | 123456 | 乡镇管理员 |
| tech | 123456 | 农技人员 |
| farmer | 123456 | 农户 |

## 项目结构（当前实际）

```
项目二/
├── CLAUDE.md                     # 本文件
├── docs/
│   ├── 商丘市农业农村局智能农田管理系统-需求设计文档.md
│   └── data/                     # 基础参考数据（10个JSON文件）
│       ├── 行政区划数据.json / 农业统计数据.json / 气候数据.json
│       ├── 土壤数据.json / 作物品种数据.json / 病虫害数据.json
│       ├── 地理标志农产品.json / 设施农业数据.json / 农产品价格数据.json
│       └── 高标准农田数据.json
├── client/                       # Vue 3 + Vite 前端
│   ├── package.json              # vue 3.5, vite 8, element-plus, echarts, pinia
│   ├── vite.config.js            # API代理 → localhost:9090
│   └── src/
│       ├── main.js / App.vue / style.css
│       ├── router/index.js       # 20+路由，含路由守卫
│       ├── stores/user.js        # Pinia 用户状态
│       ├── api/                  # API 封装
│       │   ├── request.js        # Axios 实例 + 拦截器
│       │   ├── auth.js           # 登录/注册
│       │   ├── dashboard.js      # 大屏数据
│       │   ├── farmland.js       # 农田管理
│       │   ├── device.js         # 设备管理
│       │   ├── farming.js        # 农事管理
│       │   ├── pest.js           # 病虫害
│       │   ├── reference.js      # 参考数据 + 天气API
│       │   └── system.js         # 系统管理
│       ├── components/
│       │   ├── HelloWorld.vue    # 示例组件
│       │   └── map/AmapView.vue  # 高德地图组件
│       ├── views/
│       │   ├── login/index.vue       # 登录页
│       │   ├── layout/index.vue      # 主布局（侧边栏+顶栏）
│       │   ├── dashboard/index.vue   # 数据大屏
│       │   ├── farmland/             # 农田管理（列表+详情）
│       │   ├── farming/index.vue     # 农事管理
│       │   ├── pest/index.vue        # 病虫害监测
│       │   ├── iot/index.vue         # 设备管理
│       │   ├── map/MapView.vue       # GIS地图（高德）
│       │   ├── system/               # 系统管理（6个页面）
│       │   │   ├── user.vue / role.vue / menu.vue
│       │   │   ├── district.vue / dept.vue / audit.vue
│       │   └── reference/            # 参考数据（7个视图）
│       │       ├── AgriStatsView.vue     # 农业统计
│       │       ├── CropVarietiesView.vue # 作物品种
│       │       ├── GeoProductsView.vue   # 地理标志产品
│       │       ├── PestKnowledgeView.vue # 病虫害知识库
│       │       ├── ClimateView.vue       # 🌤️ 天气与气候（实时+历史+参考）
│       │       ├── PriceView.vue         # 农产品价格
│       │       └── FacilityAgriView.vue  # 设施农业
│       └── data/                  # 前端本地数据副本（10个JSON文件）
└── server/                       # Spring Boot 后端（单体）
    ├── pom.xml                   # Spring Boot 4.1.0, spring-ai 2.0.0-RC2
    ├── mvnw / mvnw.cmd
    └── src/main/
        ├── resources/application.properties  # 端口9090, H2, JWT配置
        └── java/com/sqnu/server/
            ├── ServerApplication.java        # 主入口（@EnableScheduling）
            ├── common/          # R<T>, PageResult, BaseEntity
            ├── exception/       # BusinessException, GlobalExceptionHandler
            ├── config/          # SecurityConfig, WebMvcConfig, AppConfig
            │                   # JpaAuditingConfig, FileUploadConfig, JacksonConfig
            │                   # DataInitializer, ReferenceDataInitializer, WeatherDataInitializer
            ├── security/        # JWT认证过滤器链（5个类）
            ├── auth/            # 认证授权（controller/service/dto）
            ├── system/          # 系统管理（用户/角色/菜单/区划/部门/审计日志）
            │                   # entity×6, repository×8, service×6, controller×7, dto×5
            ├── farmland/        # 农田管理（地块/土壤/温室/作物记录）
            │                   # entity×4, repository×4, service, controller
            ├── iot/             # IoT设备（设备/告警）
            │                   # entity×2, repository×2, service, controller
            ├── farming/         # 农事管理（任务/施肥/农药/灌溉）
            │                   # entity×4, repository×4, controller
            ├── pest/            # 病虫害（检测/预警/知识库）
            │                   # entity×3, repository×3, controller
            ├── reference/       # 参考数据（统计/品种/地理标志/气候/价格/设施）
            │                   # entity×6, repository×6, controller
            └── weather/         # 🆕 天气服务（实时+历史）
                                # entity×1, repository×1, service, controller
```

## 天气模块 (`weather/`)

### 功能
- **实时天气**: 对接高德天气API获取商丘市实时天气（温度/湿度/风向/风力/降水）
- **历史记录**: 所有天气快照自动入库，支持按天数查询（7/14/30天）
- **定时抓取**: 后台每小时自动抓取一次（需配置高德API Key）
- **气候参考**: 复用 `reference/` 模块的商丘市历史气候指标数据

### API 端点
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/v1/weather/realtime?city=商丘市` | 获取最新实时天气 |
| GET | `/api/v1/weather/history?city=商丘市&days=7` | 获取历史天气记录 |
| POST | `/api/v1/weather/fetch?city=商丘市` | 手动触发天气抓取 |
| GET | `/api/v1/weather/climate` | 获取气候参考数据 |

### 配置
```properties
# application.properties
amap.api.key=你的高德Web服务API Key
```
未配置Key时，系统使用本地种子数据（模拟近30天天气），不影响前端展示。

### 数据库表
- `t_weather_record` — 天气记录（city, adcode, weather, temperature, humidity, wind_direction, wind_power, rainfall, source, report_time）

## 目标微服务架构

系统规划为 15 个微服务模块（在 `server/` 下建立 Maven 多模块）：

| 模块 | 职责 |
|------|------|
| `agri-gateway` | Spring Cloud Gateway 统一网关 |
| `agri-common` | 公共模块（实体/DTO/工具/异常/注解） |
| `agri-auth` | 认证授权（OAuth2 + RBAC 五角色 + 区划数据隔离） |
| `agri-system` | 系统管理（用户/部门/角色/菜单/日志） |
| `agri-farmland` | 农田管理（地块/土壤/作物台账/PostGIS） |
| `agri-iot` | 物联网服务（MQTT/设备管理/InfluxDB 时序） |
| `agri-irrigation` | 智能灌溉（墒情/ET₀/灌溉决策） |
| `agri-pest` | 病虫害服务（监测/图像识别/预警） |
| `agri-remote-sensing` | 遥感服务（哨兵2号/NDVI/长势评估） |
| `agri-farming` | 农事管理（日历/农资/农机/补贴） |
| `agri-ai` | AI 服务中心（RAG/LLM 调度/知识库） |
| `agri-forecast` | 产量预测（XGBoost + LSTM 混合模型） |
| `agri-disaster` | 灾害预警（多源融合/分级应急） |
| `agri-market` | 市场信息（价格/供需/驾驶舱） |
| `agri-file` | 文件服务（MinIO 统一管理） |
| `agri-ai-engine` | Python AI 推理引擎 (FastAPI + PyTorch) |

## 开发计划

| 阶段 | 周期 | 内容 |
|------|------|------|
| Phase 1 | W1-W6 | 基础平台：多模块脚手架 → 认证授权 → 地块管理 → IoT 底座 → 前端框架 |
| Phase 2 | W7-W16 | 核心业务：农事管理 → 智能灌溉 → 病虫害基础 → 遥感基础 |
| Phase 3 | W17-W26 | AI 模块：病虫害识别 → AI 农技助手（DeepSeek+RAG）→ 产量预测 → 灾害预警 |
| Phase 4 | W27-W30 | 系统集成：驾驶舱大屏 → 市场信息 → 联调优化 → 安全加固 |
| Phase 5 | W31-W34 | 试运行：试点部署（永城/夏邑）→ 培训 → 全市推广 |

## API 设计规范

```
基础路径:   /api/v1/{service}/
认证:       Bearer JWT
统一响应:   { "code": 200, "message": "success", "data": {...}, "timestamp": "..." }
分页:       { "records": [...], "total": 1520, "page": 1, "size": 20, "pages": 76 }
错误码:     200/400/401/403/404/429/500
```

## 环境变量（规划）

| 变量 | 说明 |
|------|------|
| `SPRING_PROFILES_ACTIVE` | 环境 (dev/test/prod) |
| `MYSQL_HOST` / `MYSQL_PORT` | MySQL 连接 |
| `REDIS_HOST` | Redis 连接 |
| `INFLUXDB_URL` | InfluxDB 地址 |
| `MINIO_ENDPOINT` | MinIO 地址 |
| `EMQX_HOST` | MQTT Broker 地址 |
| `DEEPSEEK_API_KEY` | DeepSeek API Key |
| `NACOS_SERVER` | Nacos 服务地址 |

## 编码规范

### 后端
- 包结构: `com.sqnu.{module}.{分层}`，分层为 `controller / service / repository / entity / dto / config`
- API 路径: `/api/v1/{module}/{resource}`
- 数据库表: `t_{table_name}` 前缀
- 统一使用项目公共模块中的 `R<T>` 响应包装类

### 前端
- 组件目录: `src/components/`（公共）、`src/views/{module}/`（页面）
- API 封装: `src/api/{module}.js`
- 状态管理: `src/stores/{module}.js` (Pinia)
