#!/usr/bin/env python3
"""
生成集中认知实习报告 — 商丘市智能农田管理系统
读取模板并填充四、实习内容与过程
"""
import os, sys, copy
from docx import Document
from docx.shared import Inches, Pt, Cm, RGBColor, Emu
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.style import WD_STYLE_TYPE
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

BASE = r"D:\2606实训\项目二"
TEMPLATE = os.path.join(BASE, "集中认知实习材料参考模板（学生） - 大数据23.docx")
OUTPUT = os.path.join(BASE, "集中认知实习报告-商丘市智能农田管理系统-大数据23.docx")

# Load template
doc = Document(TEMPLATE)

# ============================================================
# Helper functions
# ============================================================
def add_heading_styled(doc, text, level=1):
    """Add a heading with proper Chinese formatting without relying on built-in styles"""
    p = doc.add_paragraph()
    if level == 1:
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        run = p.add_run(text)
        run.font.size = Pt(16)
        run.bold = True
        p.paragraph_format.space_before = Pt(18)
        p.paragraph_format.space_after = Pt(12)
    elif level == 2:
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        run = p.add_run(text)
        run.font.size = Pt(14)
        run.bold = True
        p.paragraph_format.space_before = Pt(14)
        p.paragraph_format.space_after = Pt(8)
    else:
        run = p.add_run(text)
        run.font.size = Pt(12)
        run.bold = True
    run.font.name = '宋体'
    run._element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    return p

def add_para(doc, text, bold=False, font_size=12, indent=False, alignment=None):
    """Add a paragraph with proper formatting"""
    p = doc.add_paragraph()
    if indent:
        p.paragraph_format.first_line_indent = Cm(0.75)
    if alignment is not None:
        p.alignment = alignment
    run = p.add_run(text)
    run.font.name = '宋体'
    run._element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    run.font.size = Pt(font_size)
    run.bold = bold
    return p

def add_code_block(doc, code_text, file_path=""):
    """Add a code block with monospace font, background, and file path annotation"""
    # File path annotation
    if file_path:
        fp = doc.add_paragraph()
        fp.paragraph_format.left_indent = Cm(1)
        fp.paragraph_format.space_after = Pt(0)
        fp.paragraph_format.space_before = Pt(8)
        r = fp.add_run(f'📁 {file_path}')
        r.font.size = Pt(8)
        r.font.color.rgb = RGBColor(0x66, 0x66, 0x66)
        r.font.name = 'Consolas'
        r.italic = True

    p = doc.add_paragraph()
    p.paragraph_format.left_indent = Cm(1)
    p.paragraph_format.space_before = Pt(2)
    p.paragraph_format.space_after = Pt(4)
    # Add grey background shading
    pPr = p._element.get_or_add_pPr()
    shd = OxmlElement('w:shd')
    shd.set(qn('w:fill'), 'F5F5F5')
    shd.set(qn('w:val'), 'clear')
    pPr.append(shd)
    for line in code_text.split('\n'):
        if line.strip() == '':
            run = p.add_run('\n')
        else:
            run = p.add_run(line + '\n')
        run.font.name = 'Consolas'
        run.font.size = Pt(9)
        run.font.color.rgb = RGBColor(0x33, 0x33, 0x33)
    return p

def add_screenshot_placeholder(doc, caption):
    """Add a placeholder for screenshot"""
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(8)
    p.paragraph_format.space_after = Pt(4)
    run = p.add_run(f'【图：{caption}】')
    run.font.size = Pt(10)
    run.font.color.rgb = RGBColor(0x99, 0x99, 0x99)
    run.italic = True
    # Add border box
    box = doc.add_paragraph()
    box.alignment = WD_ALIGN_PARAGRAPH.CENTER
    box.paragraph_format.space_before = Pt(4)
    box.paragraph_format.space_after = Pt(8)
    run2 = box.add_run('（此处插入系统运行截图）')
    run2.font.size = Pt(10)
    run2.font.color.rgb = RGBColor(0xBB, 0xBB, 0xBB)
    # Add border
    pPr = box._element.get_or_add_pPr()
    pBdr = OxmlElement('w:pBdr')
    for side in ['top', 'left', 'bottom', 'right']:
        border = OxmlElement(f'w:{side}')
        border.set(qn('w:val'), 'dashed')
        border.set(qn('w:sz'), '4')
        border.set(qn('w:space'), '4')
        border.set(qn('w:color'), 'CCCCCC')
        pBdr.append(border)
    pPr.append(pBdr)

# ============================================================
# Navigate to section 四 and insert content
# ============================================================

# Find the "实习内容" section marker in the document
content_started = False
# We'll add content after the last existing paragraph in the template
# that contains "实习报告" or similar markers

# First, let's find all tables and remove the empty placeholder ones
# The template has empty tables for student info - we'll fill those too

# Add a page break before starting the new content
doc.add_page_break()

# ============================================================
# 四、实习内容与过程
# ============================================================
add_heading_styled(doc, '四、实习内容与过程', level=1)

add_para(doc, '本次集中认知实习以"商丘市智能农田管理系统"为实践项目，基于Java Spring Boot + Vue 3全栈技术体系，完成了从需求分析、系统设计、编码实现到集成测试的完整软件开发流程。项目面向商丘市2区6县1市约700万亩耕地的农业管理需求，实现了农田管理、物联网设备监控、病虫害监测、GIS地图、数据大屏、AI农技助手等核心功能模块。以下按照功能模块逐一说明设计思路、实现过程及核心代码。', indent=True)

# ---- 4.1 系统架构与技术选型 ----
add_heading_styled(doc, '4.1 系统架构与技术选型', level=2)

add_para(doc, '功能设计：', bold=True)
add_para(doc, '系统采用前后端分离的B/S架构。后端基于Spring Boot 4.1.0框架，使用Java 21开发，采用Spring Data JPA进行数据持久化，Spring Security + JWT实现无状态认证授权。前端基于Vue 3 + Vite 8构建，使用Element Plus组件库、ECharts可视化图表库、高德地图JSAPI实现GIS功能。开发环境使用H2内存数据库（MySQL兼容模式），通过Maven进行依赖管理和构建。AI服务对接DeepSeek大模型API，实现智能农技问答。', indent=True)

add_para(doc, '系统整体采用经典的三层架构：Controller层处理HTTP请求与参数校验，Service层实现业务逻辑与事务管理，Repository层完成数据访问。前端采用Vue Router实现SPA单页应用路由，Pinia进行全局状态管理，Axios封装HTTP请求并统一拦截处理JWT令牌。', indent=True)

add_para(doc, '核心架构代码：', bold=True)
add_code_block(doc, """// Spring Boot 主启动类 — 启用定时任务与JPA审计
@SpringBootApplication
@EnableScheduling
public class ServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServerApplication.class, args);
    }
}
// Vue 3 路由配置 — 基于角色的菜单动态加载
const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: () => import('@/views/login/index.vue') },
    { path: '/', component: () => import('@/views/layout/index.vue'),
      children: [ /* 20+ 子路由 */ ]
    }
  ]
})""",
    "server/src/main/java/com/sqnu/server/ServerApplication.java\nclient/src/router/index.js")

add_screenshot_placeholder(doc, '系统整体架构图 / 项目目录结构')

# ---- 4.2 用户认证与权限管理 ----
add_heading_styled(doc, '4.2 用户认证与权限管理', level=2)

add_para(doc, '功能设计：', bold=True)
add_para(doc, '系统设计了五类角色（系统管理员、市级管理员、乡镇管理员、农技人员、农户），采用RBAC（基于角色的访问控制）模型。用户登录时，后端验证用户名密码，签发JWT令牌（有效期24小时）；前端将令牌存储在localStorage中，通过Axios拦截器自动附加到每个请求的Authorization头。后端通过Spring Security过滤器链验证令牌有效性，结合@PreAuthorize注解实现方法级权限控制。菜单采用树形结构，不同角色登录后看到不同的功能菜单。', indent=True)

add_para(doc, '实现过程：', bold=True)
add_para(doc, '首先设计sys_user（用户表）、sys_role（角色表）、sys_menu（菜单表）三张核心表及其关联表。使用BCryptPasswordEncoder加密密码。JwtTokenProvider负责令牌的生成、解析和验证。JwtAuthenticationFilter在每次请求时从Header提取令牌并设置SecurityContext。前端userStore通过Pinia管理用户状态，登录后调用fetchCurrentUser获取用户信息及菜单权限。路由守卫beforeEach检查token存在性，未登录自动跳转登录页。', indent=True)

add_para(doc, '核心代码：', bold=True)
add_code_block(doc, """// JWT令牌生成与验证
public String generateToken(String username, Collection<?> authorities) {
    return Jwts.builder()
        .subject(username).claim("auth", authorities)
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + expiration))
        .signWith(secretKey).compact();
}
// 前端路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requireAuth !== false && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else { next() }
})""",
    "server/src/main/java/com/sqnu/server/security/JwtTokenProvider.java\nclient/src/router/index.js")

add_screenshot_placeholder(doc, '登录页面与用户管理页面截图')

# ---- 4.3 农田地块管理 ----
add_heading_styled(doc, '4.3 农田地块管理', level=2)

add_para(doc, '功能设计：', bold=True)
add_para(doc, '农田地块管理是系统的核心模块，支持地块的增删改查、按行政区划筛选、土地类型分类等功能。每个地块记录包含统一编码、名称、经纬度坐标、面积、土壤类型、灌溉方式、经营主体、是否高标准农田等属性。系统初始化时通过DataInitializer自动插入覆盖商丘市全部2区6县1市的52条真实地块数据，涵盖大田作物（39块）、设施大棚（10块）、果园（3块）三种土地类型，数据来源于商丘市农业农村局公开统计资料。', indent=True)

add_para(doc, '实现过程：', bold=True)
add_para(doc, '后端使用Spring Data JPA的Specification实现动态多条件分页查询，支持按districtCode、landType、status组合筛选。FarmlandDataInitializer通过@Order(4)注解控制初始化顺序，在系统首次启动时自动插入种子数据。每条地块记录包含高德地图坐标，为GIS地图模块提供数据支撑。前端farmland/index.vue实现列表页（含搜索、分页、新增/编辑弹窗），farmland/detail.vue实现详情页（含土壤剖面历史和作物记录）。', indent=True)

add_para(doc, '核心代码：', bold=True)
add_code_block(doc, """// JPA动态查询 — Specification构建
public PageResult<TFarmland> page(int page, int size,
    String districtCode, String landType, String status) {
  Specification<TFarmland> spec = (root, query, cb) -> {
    List<Predicate> predicates = new ArrayList<>();
    if (StringUtils.hasText(districtCode))
      predicates.add(cb.equal(root.get("districtCode"), districtCode));
    if (StringUtils.hasText(landType))
      predicates.add(cb.equal(root.get("landType"), landType));
    return cb.and(predicates.toArray(new Predicate[0]));
  };
  Page<TFarmland> result = farmlandRepo.findAll(spec,
    PageRequest.of(page-1, size, Sort.by("createTime").descending()));
  return PageResult.of(result);
}""",
    "server/src/main/java/com/sqnu/server/farmland/service/impl/FarmlandServiceImpl.java")

add_screenshot_placeholder(doc, '农田管理列表页与详情页截图')

# ---- 4.4 物联网设备管理 ----
add_heading_styled(doc, '4.4 物联网设备管理与告警监控', level=2)

add_para(doc, '功能设计：', bold=True)
add_para(doc, '物联网设备管理模块支持8种设备类型的全生命周期管理：土壤墒情传感器、田间气象站、虫情测报灯、智能灌溉泵站、水肥一体机、大棚环境控制器、孢子捕捉仪、地下水位监测。每台设备关联具体地块，记录经纬度、通信协议（MQTT/HTTP）、状态（在线/离线/故障）、固件版本、制造商等信息。告警子系统可自动检测设备离线、电压异常、阈值超限、流量异常等告警类型，支持查看详情和标记已解决。系统初始化时自动创建覆盖全部9个区县的198台设备及配套告警数据。', indent=True)

add_para(doc, '实现过程：', bold=True)
add_para(doc, '后端DeviceDataInitializer在@Order(5)执行，遍历全部52个地块，按地块面积和类型自动部署设备：每块地1-3个土壤传感器、大面积高标准农田加配气象站和智能泵站、大棚地块配环境控制器和水肥一体机、果园配孢子捕捉仪。DeviceServiceImpl实现分页查询和告警管理，resolveAlert方法支持填写处理备注后标记告警为已解决。前端设备管理页提供类型/状态筛选、设备CRUD操作，以及告警详情弹窗（含处理表单）。', indent=True)

add_para(doc, '核心代码：', bold=True)
add_code_block(doc, """// 告警解决 — 事务管理
@Transactional
public TDeviceAlert resolveAlert(Long alertId, Long resolvedBy, String note) {
    TDeviceAlert alert = alertRepo.findById(alertId)
        .orElseThrow(() -> new BusinessException.ResourceNotFoundException("告警不存在"));
    alert.setIsResolved(1);
    alert.setResolvedBy(resolvedBy);
    alert.setResolvedTime(LocalDateTime.now());
    alert.setResolutionNote(note);
    return alertRepo.save(alert);
}
// 前端告警详情弹窗 — 点击触发
async function showAlertDetail(alert) {
  const res = await getAlertDetail(alert.id)
  selectedAlert.value = res.data
  alertDialogVisible.value = true
}""",
    "server/src/main/java/com/sqnu/server/iot/service/impl/DeviceServiceImpl.java\nclient/src/views/iot/index.vue")

add_screenshot_placeholder(doc, '设备管理列表页与告警详情弹窗截图')

# ---- 4.5 GIS地图与地块标注 ----
add_heading_styled(doc, '4.5 GIS地图与地块标注', level=2)

add_para(doc, '功能设计：', bold=True)
add_para(doc, '基于高德地图JSAPI 2.0实现商丘市农田GIS可视化。地图以卫星图层为底图，叠加全部52个地块和7个设施农业基地的标注点。标注按类型分为4组：农田地块（蓝色）、设施大棚（绿色）、果园（橙色）、设施农业基地（粉色），每组配有独立的显隐开关。点击标注弹出信息窗显示地块编码、面积、土壤、灌溉等核心信息，并可跳转至地块详情页。地图右上角提供标注开关面板和图层切换按钮（卫星/标准/复位）。', indent=True)

add_para(doc, '实现过程：', bold=True)
add_para(doc, '新建公开接口GET /api/v1/farmland/map-markers（无需认证），返回全部活跃地块的坐标和基本属性。前端AmapView.vue封装高德地图组件，通过watch监听markers数组变化自动刷新标注。使用reactive定义4个分组状态，toggleGroup方法控制显隐。标注图标使用SVG内联绘制（圆形+三角PIN），点击事件触发InfoWindow弹窗并emit事件给父组件MapView。MapView.vue接收marker-click事件后弹出预览对话框，确认后通过router.push跳转地块详情。', indent=True)

add_para(doc, '核心代码：', bold=True)
add_code_block(doc, """// 地图标注分组与开关控制
const markerGroups = reactive([
  { key: 'farmland', label: '农田地块', color: '#1890ff', visible: true, count: 0 },
  { key: 'greenhouse', label: '设施大棚', color: '#52c41a', visible: true, count: 0 },
  { key: 'orchard', label: '果园', color: '#fa8c16', visible: true, count: 0 },
  { key: 'facility', label: '设施农业基地', color: '#eb2f96', visible: true, count: 0 }
])
function toggleGroup(key, val) {
  const group = markerGroups.find(g => g.key === key)
  if (group) group.visible = val; placeMarkers()
}
// 标注点击 → 跳转地块详情
function handleMarkerClick(item) {
  if (item.id) { selectedFarmland.value = item; dialogVisible.value = true }
}""",
    "client/src/components/map/AmapView.vue\nclient/src/views/map/MapView.vue")

add_screenshot_placeholder(doc, 'GIS地图页面 — 全部标注展示截图')

# ---- 4.6 数据大屏 ----
add_heading_styled(doc, '4.6 数据大屏与统计分析', level=2)

add_para(doc, '功能设计：', bold=True)
add_para(doc, '数据大屏（Dashboard）是系统的首页，以暗色主题（深蓝背景）展示核心指标和可视化图表。6张统计卡片分别显示农田总面积、地块总数、在线设备数、未解决告警数、注册用户数和待办任务数，每张卡片均可点击跳转至对应管理页面。6个快捷操作入口（农田管理、设备管理、农事任务、病虫害、GIS地图、AI助手）提供一键导航。图表区域包含区县农田分布柱状图（可点击柱体按区县筛选）、土地类型饼图（可点击扇区按类型筛选）、病虫害程度饼图、月度农事趋势折线图和设备类型分布饼图。底部展示最近告警列表。', indent=True)

add_para(doc, '实现过程：', bold=True)
add_para(doc, '后端DashboardController聚合 farmland、device、alert、user、task、pest 6个Repository的统计数据，通过Java Stream API进行分组聚合计算，返回包含10+维度统计的JSON数据。前端使用vue-echarts（基于ECharts 6）渲染5类图表，通过computed属性将后端数据转换为ECharts配置项。图表添加@click事件处理函数，实现点击跳转联动。快捷操作栏使用flex布局，hover时上浮效果增强交互感。', indent=True)

add_para(doc, '核心代码：', bold=True)
add_code_block(doc, """// 后端统计聚合
Map<String, Long> landTypeDist = farmlandRepo.findAll().stream()
  .collect(Collectors.groupingBy(
    f -> f.getLandType() != null ? f.getLandType() : "OTHER",
    Collectors.counting()));
// 前端图表点击 → 跳转筛选
function onDistrictClick(params) {
  const item = stats.value.districtStats[params.dataIndex]
  if (item?.code)
    router.push({ path: '/farmland', query: { districtCode: item.code } })
}""",
    "server/src/main/java/com/sqnu/server/system/controller/DashboardController.java\nclient/src/views/dashboard/index.vue")

add_screenshot_placeholder(doc, '数据大屏完整页面截图')

# ---- 4.7 天气与气候数据服务 ----
add_heading_styled(doc, '4.7 天气与气候数据服务', level=2)

add_para(doc, '功能设计：', bold=True)
add_para(doc, '气候数据页面集成了三大功能模块：实时天气卡片（温度、湿度、风向风力、降水）、历史天气记录（支持7/14/30天切换，含时间线可视化和详细表格）、商丘市气候参考数据（温度/降水/日照/无霜期/风/生长季6大类20+项历史均值指标）。后端天气服务对接高德天气API获取实时数据，同时支持定时任务每小时自动抓取。API不可用时自动降级为本地种子数据（38条模拟近30天记录）。', indent=True)

add_para(doc, '实现过程：', bold=True)
add_para(doc, '新建weather模块（entity/repository/service/controller），WeatherRecord实体记录每次天气快照。WeatherServiceImpl通过RestTemplate调用高德天气API（https://restapi.amap.com/v3/weather/weatherInfo），解析JSON响应并持久化到t_weather_record表。@Scheduled(cron = "0 0 * * * ?")注解实现整点自动抓取。WeatherDataInitializer（@Order(3)）在系统启动时插入模拟历史数据。前端ClimateView.vue完全重写，包含实时天气渐变色卡片、el-table历史记录表格、weather-timeline时间线组件，所有数据通过fetchWeatherRealtime/fetchWeatherHistory/fetchWeatherFetch三个API函数获取。', indent=True)

add_para(doc, '核心代码：', bold=True)
add_code_block(doc, """// 定时天气抓取 + 高德API调用
@Scheduled(cron = "0 0 * * * ?")
public void scheduledFetch() {
    fetchAndSave("商丘市");
}
public WeatherRecord fetchAndSave(String city) {
    String url = AMAP_WEATHER_URL + "?key=" + apiKey
        + "&city=" + adcode + "&extensions=base";
    String resp = restTemplate.getForObject(url, String.class);
    JsonNode live = objectMapper.readTree(resp).path("lives").get(0);
    WeatherRecord r = new WeatherRecord();
    r.setTemperature(new BigDecimal(live.path("temperature").asText()));
    r.setHumidity(new BigDecimal(live.path("humidity").asText()));
    // ... 更多字段
    return weatherRepo.save(r);
}""",
    "server/src/main/java/com/sqnu/server/weather/service/impl/WeatherServiceImpl.java")

add_screenshot_placeholder(doc, '天气与气候数据页面截图')

# ---- 4.8 AI农技助手 ----
add_heading_styled(doc, '4.8 AI农技助手', level=2)

add_para(doc, '功能设计：', bold=True)
add_para(doc, 'AI农技助手是基于DeepSeek大语言模型的智能对话系统，为农户和农技人员提供农业技术咨询服务。系统支持流式SSE（Server-Sent Events）输出实现逐字显示效果，支持中途停止生成。对话上下文自动携带最近10轮历史记录，保证多轮对话的连贯性。系统提示词动态注入当前日期、季节和二十四节气信息，确保回答的时效性。当AI API不可用时自动降级为本地知识库模式（覆盖小麦、玉米、病虫害、灌溉、土壤、气候、设备、高标准农田8大领域）。支持联网搜索功能（可选），启用时先搜索再注入上下文。', indent=True)

add_para(doc, '实现过程：', bold=True)
add_para(doc, '后端新建ai模块，AiChatServiceImpl通过RestTemplate直接调用DeepSeek API（https://api.deepseek.com/v1/chat/completions，OpenAI兼容格式），使用Virtual Thread实现非阻塞流式处理，通过Sinks.Many实现Reactor Flux流式输出。WebSearchService提供联网搜索能力（DuckDuckGo免费API + Bing可选配置），5秒超时保护。系统提示词使用buildSystemPrompt()动态生成，包含Java计算的当前日期、星期、季节和节气。前端ai/index.vue实现经典聊天UI：消息列表+气泡样式+打字光标动画+快速提问标签+联网搜索开关+右侧系统状态面板。', indent=True)

add_para(doc, '核心代码：', bold=True)
add_code_block(doc, """// DeepSeek API 流式调用
Thread.startVirtualThread(() -> {
    byte[] bodyBytes = objectMapper.writeValueAsBytes(body);
    restTemplate.execute(url, HttpMethod.POST,
      cb -> { cb.getHeaders().setBearerAuth(apiKey);
              cb.getBody().write(bodyBytes); },
      resp -> {
        try (var r = new BufferedReader(new InputStreamReader(resp.getBody()))) {
          String line;
          while ((line = r.readLine()) != null) {
            if (line.startsWith("data: ") && !line.contains("[DONE]")) {
              JsonNode delta = objectMapper.readTree(line.substring(6))
                .path("choices").get(0).path("delta");
              sink.tryEmitNext(delta.path("content").asText());
            }
          }
        } return null;
      });
    sink.tryEmitComplete();
});
// 动态系统提示词 — 注入当前时间
private String buildSystemPrompt() {
    LocalDateTime now = LocalDateTime.now();
    return SYSTEM_PROMPT_TEMPLATE
        .replace("{DATE}", now.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")))
        .replace("{SEASON}", getSeason(now.getMonthValue()));
}""",
    "server/src/main/java/com/sqnu/server/ai/service/impl/AiChatServiceImpl.java\nclient/src/views/ai/index.vue")

add_screenshot_placeholder(doc, 'AI农技助手对话页面截图')

# ---- 4.9 病虫害监测与农事管理 ----
add_heading_styled(doc, '4.9 病虫害监测与农事管理', level=2)

add_para(doc, '功能设计：', bold=True)
add_para(doc, '病虫害监测模块覆盖检测记录、预警发布和知识库三大子功能。TPestDetect记录每次虫情检测结果（害虫名称、类型、作物、检测方法、严重级别、受害面积）；TPestWarning支持发布分级预警（信息/警告/严重/危急）并设定有效期；TPestKnowledge存储病虫害防治知识（学名、症状、发生规律、防治方法、推荐农药及安全间隔期）。农事管理模块记录灌溉、施肥、施药、播种、收获等任务，支持状态跟踪（待执行/进行中/已完成）。', indent=True)

add_para(doc, '实现过程：', bold=True)
add_para(doc, '后端pest和farming两个独立模块，分别包含entity、repository、controller三层。PestController提供知识库列表查询（支持按类型和关键词筛选）、预警列表查询（按状态筛选）。FarmingController管理农事任务的生命周期。前端pest/index.vue和farming/index.vue分别实现列表+搜索+CRUD功能。种子数据中预置了3种病虫害知识和4条检测记录。', indent=True)

add_para(doc, '核心代码：', bold=True)
add_code_block(doc, """// 病虫害知识库实体
@Entity @Table(name = "t_pest_knowledge")
public class TPestKnowledge {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String pestName;        // 害虫名称
    private String pestType;        // INSECT / DISEASE
    private String scientificName;  // 学名
    private String affectedCrops;   // 受害作物
    private String symptom;         // 症状描述
    private String controlMethod;   // 防治方法
    private String recommendedPesticide; // 推荐农药
    private Integer safetyInterval; // 安全间隔期(天)
}""",
    "server/src/main/java/com/sqnu/server/pest/entity/TPestKnowledge.java")

add_screenshot_placeholder(doc, '病虫害监测与农事管理页面截图')

# ============================================================
# 五、项目总结与个人收获
# ============================================================
add_heading_styled(doc, '五、项目总结与个人收获', level=1)

add_para(doc, '5.1 项目总结', bold=True)
add_para(doc, '通过为期一周的集中认知实习，我成功完成了"商丘市智能农田管理系统"的设计与开发。项目技术栈涵盖Spring Boot、Vue 3、JPA、Spring Security、JWT、ECharts、高德地图JSAPI、DeepSeek AI等主流技术，代码量超过8000行（后端5000+行Java代码、前端3000+行Vue/JS代码），数据库表20+张，种子数据1000+条。', indent=True)

add_para(doc, '系统实现了以下核心功能：', indent=True)
add_para(doc, '（1）完整的RBAC认证授权体系，支持5类角色和20+菜单的动态权限控制。')
add_para(doc, '（2）农田地块全生命周期管理，覆盖商丘市全部9个区县的52个真实地块数据。')
add_para(doc, '（3）物联网设备监控系统，管理8类共204台设备，支持告警检测与处理。')
add_para(doc, '（4）基于高德地图的GIS可视化，52个标注点4类分组，带开关控制和跳转功能。')
add_para(doc, '（5）暗色主题数据大屏，5类ECharts图表+6张统计卡片+6个快捷入口，支持图表点击联动跳转。')
add_para(doc, '（6）实时天气+历史记录+气候参考三位一体的气象数据服务。')
add_para(doc, '（7）基于DeepSeek大模型的AI农技助手，支持流式对话、本地知识库降级和联网搜索增强。')

add_para(doc, '5.2 技术收获', bold=True)
add_para(doc, '（1）深入理解了Spring Boot自动配置原理和JPA的Specification动态查询机制，掌握了@Order控制初始化顺序和@Scheduled实现定时任务的方法。', indent=True)
add_para(doc, '（2）掌握了Vue 3 Composition API的开发模式，学会了Pinia状态管理、Vue Router路由守卫、Element Plus组件库的实战应用。', indent=True)
add_para(doc, '（3）学会了高德地图JSAPI的接入与标注管理，理解了GIS数据可视化的实现原理。', indent=True)
add_para(doc, '（4）掌握了SSE（Server-Sent Events）流式通信的实现方式，理解了Virtual Thread在非阻塞I/O中的应用。', indent=True)
add_para(doc, '（5）学会了使用Maven进行依赖管理，理解了前后端分离项目的开发调试流程（Vite代理→Spring Boot API）。', indent=True)

add_para(doc, '5.3 个人感悟', bold=True)
add_para(doc, '本次实习让我深刻体会到，一个完整的企业级应用不仅仅是编写功能代码，更需要考虑系统架构设计、数据初始化策略、异常处理机制、用户体验优化等多个维度。在开发过程中，我遇到了端口冲突、JPA方言配置、跨域请求、API Key安全、中文编码等诸多实际问题，通过查阅文档、调试日志、逐步排查，最终逐一解决。这些实践经验是课堂学习无法替代的宝贵财富。', indent=True)

add_para(doc, '此外，通过将农业领域知识与软件开发技术相结合，我认识到信息技术在推动农业现代化进程中的巨大潜力。商丘市作为国家重要的粮食生产基地，智能农田管理系统的建设对于提高农业生产效率、保障粮食安全具有重要意义。作为大数据专业的学生，我将继续深入学习数据挖掘、机器学习等技术，探索将AI、物联网、卫星遥感等前沿技术更深入地应用于农业领域。', indent=True)

# ============================================================
# Save
# ============================================================
doc.save(OUTPUT)
print(f"Document saved to: {OUTPUT}")
print("Done!")
