# CLAUDE.md — 遇见系统 (Meet System) 项目档案

> **最后更新**: 2026-06-19
> **项目阶段**: 设计完成，待开发
> **维护者**: skyswerly

---

## 一、项目标识

| 属性 | 值 |
|------|-----|
| **项目名称** | 遇见系统 (Meet System) |
| **项目类型** | 全栈单体 Web 应用 |
| **代码仓库** | `git@github.com:skyswerly/mybatis-gen-java.git`（分支 `feature/mapperXML-gen`） |
| **项目目录** | `meet-system/` |
| **核心文档** | `项目概述.md` — 完整产品需求与技术设计规格 |

---

## 二、产品定位

**遇见系统**是一套**私人情侣专属回忆记录系统**，面向多对情侣提供完全隔离的独立私密空间。核心价值主张：

- **私密性**：每对情侣拥有完全隔离的数据空间，互不互通
- **仪式感**：恋爱天数实时展示、纪念日倒计时、时光轴总览，强化亲密关系的仪式感
- **温柔治愈**：低饱和配色、柔和动画、轻量装饰元素，营造温暖视觉氛围
- **全终端适配**：PC / 平板 / 手机浏览器响应式访问

**用户角色**（系统内）：
- **未绑定用户**：可注册，可使用个人私密记录功能，但不可使用双人协作功能
- **已绑定用户**：归属某一情侣空间，解锁全部双人功能，区分男生/女生身份

---

## 三、完整技术栈清单

### 3.1 后端

| 层级 | 技术选型 | 版本说明 |
|------|----------|----------|
| **语言** | Java | JDK 17+（推荐 21 LTS） |
| **主框架** | Spring Boot | 3.x |
| **安全认证** | Spring Security + JWT（jjwt） | 无状态 Token 认证 |
| **数据持久层** | MyBatis-Plus | 3.5.x，Lambda QueryWrapper 增强 |
| **数据库** | MySQL | 8.0+，InnoDB 引擎，utf8mb4 字符集 |
| **定时任务** | Spring `@Scheduled` / Quartz | 邮件提醒、OSS 清理 |
| **邮件发送** | Spring Mail（JavaMailSender） | 纪念日提醒邮件 |
| **校验** | Hibernate Validator | `@Valid` 参数校验 |
| **JSON** | Jackson | Spring Boot 内置 |
| **密码加密** | BCrypt（Spring Security） | 禁止明文存储 |
| **限流** | 自定义注解 + Redis / Guava RateLimiter | 注册接口防刷 |
| **打包** | Maven Wrapper + `spring-boot-maven-plugin` | 独立可执行 Jar |

### 3.2 前端

| 层级 | 技术选型 | 说明 |
|------|----------|------|
| **框架** | Vue 3（Composition API） | `<script setup>` 风格 |
| **构建工具** | Vite | 快速 HMR |
| **UI 组件库** | Element Plus（主题定制） | 低饱和温柔主题覆盖 |
| **状态管理** | Pinia | 登录状态 & 情侣空间上下文 |
| **路由** | Vue Router 4 | 路由守卫校验登录态 |
| **HTTP 客户端** | Axios（统一封装） | 拦截器注入 JWT + 统一错误处理 |
| **富文本编辑器** | Quill / Tiptap | 日记模块 |
| **CSS 方案** | SCSS + CSS Variables | 浅色/夜间双主题 |
| **动画** | CSS Transition + Animate.css | 天数滚动、淡入加载 |
| **图片预览** | Viewer.js / 自定义 Lightbox | 相册放大预览 |
| **响应式** | 媒体查询 + Element Plus 栅格 | 三端适配 |

### 3.3 存储与中间件

| 组件 | 用途 |
|------|------|
| **MySQL 8.0** | 全量业务数据持久化 |
| **阿里云 OSS** | 图片、短视频、头像、背景图统一存储 |
| **Redis**（可选） | 邀请码缓存（7天TTL）、接口限流计数、会话黑名单 |

### 3.4 部署与运维

| 组件 | 用途 |
|------|------|
| **Nginx** | 反向代理 + 前端静态资源托管 + HTTPS 终端 |
| **Docker**（可选） | 容器化部署 |
| **阿里云 ECS** | 推荐生产服务器 |

---

## 四、项目目录分层说明

```
meet-system/
├── server/                          # 后端 Spring Boot 模块
│   ├── src/main/java/com/sky/meet/
│   │   ├── MeetApplication.java     # 启动类
│   │   ├── config/                  # 配置类
│   │   │   ├── SecurityConfig.java          # Spring Security + JWT 过滤器链
│   │   │   ├── MyBatisPlusConfig.java       # MyBatis-Plus 分页插件
│   │   │   ├── OssConfig.java               # 阿里云 OSS 客户端配置
│   │   │   ├── WebMvcConfig.java            # CORS、拦截器注册
│   │   │   ├── ScheduleConfig.java          # 定时任务线程池
│   │   │   └── MailConfig.java              # 邮件发送配置
│   │   ├── security/                # 安全认证
│   │   │   ├── JwtTokenProvider.java        # JWT 生成/解析/校验
│   │   │   ├── JwtAuthenticationFilter.java # 请求级 Token 拦截
│   │   │   ├── UserDetailsServiceImpl.java  # 用户加载
│   │   │   └── SecurityContextHolder.java   # 当前用户上下文工具
│   │   ├── controller/              # REST 控制器（按模块分包）
│   │   │   ├── AuthController.java          # 注册/登录/邀请码绑定
│   │   │   ├── CoupleController.java        # 情侣空间管理
│   │   │   ├── AnniversaryController.java   # 纪念日 CRUD
│   │   │   ├── DiaryController.java         # 回忆日记
│   │   │   ├── AlbumController.java         # 相册 & 素材上传
│   │   │   ├── WishController.java          # 愿望清单
│   │   │   ├── DatePlanController.java      # 约会规划
│   │   │   ├── TimelineController.java      # 时光轴总览
│   │   │   ├── ProfileController.java       # 个人中心
│   │   │   ├── OssController.java           # OSS 上传凭证
│   │   │   └── AdminController.java         # 后台: 导出、统计
│   │   ├── service/                 # 业务逻辑层
│   │   │   ├── impl/                        # 实现类，命名 `*ServiceImpl`
│   │   │   └── ...Service.java              # 接口
│   │   ├── mapper/                  # MyBatis-Plus BaseMapper
│   │   ├── entity/                  # 数据库实体（对应表）
│   │   ├── dto/                     # 请求/响应数据传输对象
│   │   ├── vo/                      # 视图对象（返回前端）
│   │   ├── enums/                   # 枚举（性别、状态、素材类型等）
│   │   ├── exception/               # 全局异常处理
│   │   │   ├── BusinessException.java
│   │   │   └── GlobalExceptionHandler.java
│   │   ├── interceptor/             # 自定义拦截器
│   │   │   └── DataScopeInterceptor.java    # 情侣空间 ID 强制注入
│   │   ├── annotation/              # 自定义注解
│   │   │   ├── @RateLimit.java              # 接口限流
│   │   │   └── @RequireBinding.java         # 要求已绑定情侣空间
│   │   ├── schedule/                # 定时任务
│   │   │   ├── AnniversaryReminder.java     # 纪念日邮件提醒
│   │   │   └── OssCleanupJob.java           # OSS 孤立文件清理
│   │   └── utils/                   # 工具类
│   │       ├── OssUtil.java                 # OSS 上传/删除/签名URL
│   │       └── DateUtil.java                # 日期计算（恋爱天数等）
│   ├── src/main/resources/
│   │   ├── application.yml                  # 主配置
│   │   ├── application-dev.yml              # 开发环境
│   │   ├── application-prod.yml             # 生产环境
│   │   └── db/migration/                    # SQL 初始化脚本
│   └── pom.xml
│
├── client/                          # 前端 Vue 3 模块
│   ├── src/
│   │   ├── main.js                          # 入口，注册 Pinia/Router/全局组件
│   │   ├── App.vue                          # 根组件 + 主题类切换
│   │   ├── router/
│   │   │   └── index.js                     # 路由表 + beforeEach 守卫
│   │   ├── stores/
│   │   │   ├── auth.js                      # 登录状态 + JWT 管理
│   │   │   └── couple.js                    # 情侣空间上下文
│   │   ├── api/
│   │   │   ├── request.js                   # Axios 实例 + 拦截器封装
│   │   │   └── modules/                     # 按模块拆分的 API 调用
│   │   ├── components/
│   │   │   ├── common/                      # 全局通用组件
│   │   │   │   ├── OssUpload.vue            # 统一文件上传组件
│   │   │   │   ├── ImagePreview.vue         # 图片放大预览
│   │   │   │   └── DayCounter.vue           # 恋爱天数滚动动画
│   │   │   └── layout/                      # 布局组件
│   │   ├── views/                           # 页面视图（按模块）
│   │   ├── composables/                     # 组合式函数（hooks）
│   │   ├── styles/
│   │   │   ├── variables.scss               # 主题 CSS 变量
│   │   │   ├── light.scss                   # 浅色主题
│   │   │   └── dark.scss                    # 夜间主题
│   │   └── utils/
│   │       ├── date.js                      # 日期格式化工具
│   │       └── validate.js                  # 前端校验规则
│   ├── vite.config.js
│   └── package.json
│
├── docs/                            # 项目文档
│   ├── 项目概述.md                           # 产品需求规格（已存在）
│   ├── CLAUDE.md                             # 本文档 — 项目档案
│   ├── database-design.md                    # 数据库表结构设计
│   ├── oss-design.md                         # OSS 存储方案
│   └── deploy-guide.md                       # 部署指南
│
└── README.md                        # 项目门面说明
```

---

## 五、第三方依赖与中间件用途说明

### 5.1 后端 Maven 核心依赖（按用途）

| 依赖 | 用途 | 必要性 |
|------|------|--------|
| `spring-boot-starter-web` | REST 接口、嵌入式 Tomcat | **必须** |
| `spring-boot-starter-security` | 认证授权框架，JWT 过滤器集成 | **必须** |
| `spring-boot-starter-validation` | `@Valid` 请求体校验 | **必须** |
| `spring-boot-starter-mail` | 纪念日邮件提醒发送 | **必须** |
| `mybatis-plus-boot-starter` | 增强 MyBatis ORM，Lambda 查询 | **必须** |
| `mysql-connector-j` | MySQL 8.0 JDBC 驱动 | **必须** |
| `jjwt-api` / `jjwt-impl` / `jjwt-jackson` | JWT Token 的签发与解析 | **必须** |
| `aliyun-sdk-oss` | 阿里云 OSS Java SDK | **必须** |
| `spring-boot-starter-data-redis`（可选） | 邀请码缓存、限流计数 | 推荐 |
| `spring-boot-starter-quartz`（可选） | 替代 `@Scheduled`，支持持久化调度 | 可选 |
| `spring-boot-configuration-processor` | `@ConfigurationProperties` 元数据生成 | 推荐 |
| `lombok` | 减少样板代码 | 推荐 |
| `hutool-all` | 通用工具集 | 推荐 |

### 5.2 前端 npm 核心依赖

| 依赖 | 用途 | 必要性 |
|------|------|--------|
| `vue` | Vue 3 运行时 | **必须** |
| `vue-router` | SPA 路由 | **必须** |
| `pinia` | 全局状态管理 | **必须** |
| `axios` | HTTP 请求库 | **必须** |
| `element-plus` | UI 组件库（可深度定制主题） | **必须** |
| `@vueup/vue-quill` | 富文本编辑器（日记模块） | **必须** |
| `viewerjs` | 图片放大预览 | **必须** |
| `dayjs` | 日期处理 | **必须** |
| `animate.css` | CSS 动画库（淡入、滚动等） | 推荐 |
| `sass` | SCSS 预处理 | 推荐 |
| `vite-plugin-compression` | 构建 Gzip 压缩 | 推荐 |

### 5.3 中间件用途详解

**阿里云 OSS**：
- 存储所有用户上传的图片、短视频、头像、背景图
- 数据库仅保存 OSS 对象访问 URL，不落盘到服务器
- 按 `/{coupleId}/{materialType}/{yyyy-MM}/{uuid}.{ext}` 分层归档
- 支持私有 Bucket 签名 URL 时效访问控制

**Redis**（推荐启用）：
- 情侣邀请码缓存（`invite_code:{code}` → `{coupleId, expireTime}`），配合 7 天 TTL
- 注册接口限流计数器（`rate:register:{ip}`），滑动窗口或固定窗口
- 已失效 JWT 黑名单（可选，配合短期 Token 可省略）

---

## 六、数据库表结构文字设计

### 6.1 核心业务表（共 10 张）

#### 1. `sys_user` — 系统用户表

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK | 雪花 ID |
| `username` | VARCHAR(50) UNIQUE | 用户名，唯一不可重复 |
| `password` | VARCHAR(255) | BCrypt 加密密文 |
| `nickname` | VARCHAR(50) | 展示昵称 |
| `avatar_url` | VARCHAR(500) | 头像 OSS URL |
| `gender` | TINYINT | 0-未知 1-男 2-女 |
| `bind_status` | TINYINT | 0-未绑定 1-已绑定 |
| `couple_id` | BIGINT FK | 所属情侣空间 ID，未绑定时为 NULL |
| `role_in_couple` | TINYINT | NULL-未绑定 1-男生 2-女生 |
| `email` | VARCHAR(100) | 邮箱（纪念日提醒用） |
| `created_at` | DATETIME | 注册时间 |
| `updated_at` | DATETIME | 最后修改时间 |
| `deleted` | TINYINT | 逻辑删除标记 0-正常 1-删除 |

#### 2. `couple_space` — 情侣空间表

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK | 雪花 ID |
| `name` | VARCHAR(100) | 空间名称（如"小明&小红的窝"） |
| `love_date` | DATE | 恋爱起始日（计算天数用） |
| `bg_image_url` | VARCHAR(500) | 空间背景图 OSS URL |
| `theme_color` | VARCHAR(20) | 自定义主题色 |
| `slogan` | VARCHAR(200) | 情侣专属标语 |
| `invite_code` | VARCHAR(32) UNIQUE | 当前有效邀请码 |
| `invite_code_expire` | DATETIME | 邀请码过期时间（创建时 +7 天） |
| `created_at` | DATETIME | 空间创建时间 |
| `updated_at` | DATETIME | 最后修改时间 |
| `deleted` | TINYINT | 逻辑删除 |

#### 3. `anniversary` — 纪念日表

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK | 雪花 ID |
| `couple_id` | BIGINT FK | 所属情侣空间 |
| `title` | VARCHAR(100) | 纪念日名称 |
| `date` | DATE | 纪念日日期（MM-DD 部分每年提醒） |
| `type` | VARCHAR(20) | 类型: LOVE_DATE/BIRTHDAY/FESTIVAL/MEET_DATE/CUSTOM |
| `repeat_yearly` | TINYINT | 是否每年重复提醒 0-否 1-是 |
| `remind_before_days` | INT | 提前 N 天提醒 |
| `remind_enabled` | TINYINT | 是否开启提醒 |
| `notes` | VARCHAR(500) | 备注 |
| `created_by` | BIGINT FK | 创建者 |
| `created_at` | DATETIME | 创建时间 |
| `deleted` | TINYINT | 逻辑删除 |

#### 4. `diary` — 回忆日记表

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK | 雪花 ID |
| `couple_id` | BIGINT FK | 所属情侣空间 |
| `title` | VARCHAR(200) | 日记标题 |
| `content` | LONGTEXT | 富文本正文 |
| `visibility` | TINYINT | 0-私密（仅创建者可见）1-公开（双人可见） |
| `mood` | VARCHAR(20) | 心情标签（开心/感动/思念/日常） |
| `diary_date` | DATE | 日记日期（可补记） |
| `created_by` | BIGINT FK | 创建者 |
| `created_at` | DATETIME | 创建时间 |
| `updated_at` | DATETIME | 更新时间 |
| `deleted` | TINYINT | 逻辑删除 |

#### 5. `diary_image` — 日记配图表

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK | 雪花 ID |
| `diary_id` | BIGINT FK | 关联日记 |
| `oss_url` | VARCHAR(500) | OSS 图片链接 |
| `sort_order` | INT | 排序序号 |
| `created_at` | DATETIME | 创建时间 |

#### 6. `album` — 相册分类表

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK | 雪花 ID |
| `couple_id` | BIGINT FK | 所属情侣空间 |
| `name` | VARCHAR(100) | 相册名称 |
| `cover_url` | VARCHAR(500) | 封面图 OSS URL |
| `description` | VARCHAR(500) | 相册描述 |
| `sort_order` | INT | 排序 |
| `created_by` | BIGINT FK | 创建者 |
| `created_at` | DATETIME | 创建时间 |
| `deleted` | TINYINT | 逻辑删除 |

#### 7. `album_item` — 相册素材表

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK | 雪花 ID |
| `album_id` | BIGINT FK | 所属相册 |
| `couple_id` | BIGINT FK | 所属情侣空间（冗余加速查询） |
| `type` | TINYINT | 1-图片 2-短视频 |
| `oss_url` | VARCHAR(500) | OSS 资源链接 |
| `thumbnail_url` | VARCHAR(500) | 缩略图 OSS URL（视频封面） |
| `description` | VARCHAR(500) | 文字描述 |
| `taken_at` | DATETIME | 拍摄/录制时间 |
| `created_by` | BIGINT FK | 上传者 |
| `created_at` | DATETIME | 创建时间 |
| `deleted` | TINYINT | 逻辑删除 |

#### 8. `wish` — 愿望清单表

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK | 雪花 ID |
| `couple_id` | BIGINT FK | 所属情侣空间 |
| `title` | VARCHAR(200) | 愿望标题 |
| `description` | VARCHAR(1000) | 详细描述 |
| `status` | TINYINT | 0-待完成 1-已完成 |
| `completed_at` | DATETIME | 完成时间 |
| `completed_image_url` | VARCHAR(500) | 完成打卡 OSS 图片 |
| `completed_note` | VARCHAR(500) | 完成感言 |
| `created_by` | BIGINT FK | 创建者 |
| `created_at` | DATETIME | 创建时间 |
| `deleted` | TINYINT | 逻辑删除 |

#### 9. `date_plan` — 约会规划表

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK | 雪花 ID |
| `couple_id` | BIGINT FK | 所属情侣空间 |
| `title` | VARCHAR(200) | 约会标题 |
| `location` | VARCHAR(300) | 约会地点 |
| `plan_date` | DATETIME | 计划约会时间 |
| `budget` | DECIMAL(10,2) | 预算金额 |
| `status` | TINYINT | 0-待进行 1-已完成 2-已取消 |
| `todo_list` | JSON/TEXT | 待办事项清单（JSON 数组） |
| `notes` | VARCHAR(500) | 备注 |
| `created_by` | BIGINT FK | 创建者 |
| `created_at` | DATETIME | 创建时间 |
| `deleted` | TINYINT | 逻辑删除 |

#### 10. `oss_file_record` — OSS 文件追踪表

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK | 雪花 ID |
| `oss_key` | VARCHAR(500) UNIQUE | OSS 对象 Key |
| `oss_url` | VARCHAR(500) | 完整访问 URL |
| `couple_id` | BIGINT FK | 所属情侣空间 |
| `file_type` | VARCHAR(20) | 素材类型: AVATAR/DIARY/ALBUM/WISH/BG_IMAGE |
| `file_size` | BIGINT | 文件大小（字节） |
| `related_id` | BIGINT | 关联业务记录 ID |
| `uploaded_by` | BIGINT FK | 上传者 |
| `is_orphan` | TINYINT | 是否孤立文件 0-关联 1-孤立（待清理） |
| `created_at` | DATETIME | 上传时间 |

### 6.2 索引设计要点

- `sys_user.username` — 唯一索引（登录查询）
- `sys_user.couple_id` — 普通索引（按空间查用户）
- 所有 `couple_id` 外键字段 — 普通索引（数据隔离查询核心）
- `anniversary.date` — 普通索引（定时任务按日期扫描提醒）
- `diary.diary_date` — 普通索引（时光轴按时间排序）
- `album_item.album_id` — 普通索引（相册内素材查询）
- `oss_file_record.is_orphan` — 普通索引（清理任务扫描）

---

## 七、部署环境规范

### 7.1 运行环境

| 项目 | 规范 |
|------|------|
| **JDK** | OpenJDK 17+（推荐 Eclipse Temurin 21 LTS） |
| **MySQL** | 8.0.33+，InnoDB 引擎，utf8mb4_unicode_ci 排序规则 |
| **Nginx** | 1.24+，作为反向代理 + 静态资源 + HTTPS 终端 |
| **OS** | Linux（推荐 Ubuntu 22.04 LTS / Alibaba Cloud Linux 3） |
| **JVM 参数** | `-Xms512m -Xmx1g -XX:+UseG1GC`（2C4G 标准配置） |

### 7.2 部署拓扑

```
浏览器 (HTTPS)
    │
    ▼
Nginx (端口 443)
    ├── /api/*        ──► 后端 Spring Boot (127.0.0.1:8080)
    ├── /             ──► 前端静态文件 (/usr/share/nginx/html)
    └── 静态资源缓存、Gzip 压缩
```

### 7.3 环境划分

| 环境 | 配置文件 | 说明 |
|------|----------|------|
| **dev** | `application-dev.yml` | 本地开发，MySQL 本地实例，OSS 测试 Bucket |
| **prod** | `application-prod.yml` | 生产环境，敏感信息通过环境变量注入 |
| **敏感配置** | 环境变量 `OSS_ACCESS_KEY`、`OSS_SECRET_KEY`、`JWT_SECRET`、`DB_PASSWORD`、`MAIL_PASSWORD` | 禁止出现在配置文件中提交到仓库 |

### 7.4 前端部署

- `npm run build` → 产出 `dist/` 静态资源
- Nginx `root` 指向 `dist/` 目录
- SPA 路由兜底：`try_files $uri $uri/ /index.html`
- 静态资源启用长缓存（`immutable`）+ 版本化文件名

---

## 八、存储方案：阿里云 OSS 完整设计

### 8.1 Bucket 配置

| 配置项 | 值 |
|--------|-----|
| **Bucket 名称** | `meet-system-prod` |
| **区域** | `cn-hangzhou`（按实际选择） |
| **访问权限** | **私有**（默认拒绝公开访问） |
| **存储类型** | 标准存储（热数据），历史归档可转低频/归档 |
| **CORS 规则** | 允许来源 `https://meet.example.com`，允许方法 `GET PUT POST`，允许 Headers `*`，暴露 Headers `ETag` |

### 8.2 OSS 对象存储路径规范

```
/{coupleId}/{materialType}/{yyyy-MM}/{uuid}.{ext}

示例:
/1001/AVATAR/2026-06/uuid-abc123.jpg          # 用户头像
/1001/BG_IMAGE/2026-06/uuid-def456.jpg         # 情侣空间背景
/1001/DIARY/2026-06/uuid-ghi789.jpg            # 日记配图
/1001/ALBUM/2026-06/uuid-jkl012.mp4            # 相册视频
/1001/WISH/2026-06/uuid-mno345.jpg             # 愿望打卡图
```

### 8.3 两种上传方案对比

| 维度 | 后端中转上传 | 前端直传 OSS |
|------|-------------|-------------|
| **流程** | 前端→后端→OSS | 前端→STS Token→OSS |
| **适用场景** | 小文件、敏感文件、需后端二次处理 | 大文件（视频）、高频上传、减轻服务器带宽 |
| **优点** | 安全可控、可校验、可转码 | 速度快、不占用服务器带宽 |
| **缺点** | 占用服务器带宽和内存 | 需管理 STS 临时凭证、前端暴露部分 OSS 操作 |
| **推荐** | 头像、日记配图（<5MB） | 视频、大量相册图片 |

**前端直传流程**：
1. 前端调用 `POST /api/oss/sts-token` 获取临时上传凭证
2. 后端通过 STS 服务生成限时 Token（15 分钟有效），限定上传目录为 `/{coupleId}/{type}/{yyyy-MM}/`
3. 前端使用 STS Token 直接上传至 OSS
4. 上传成功后前端回调 `POST /api/oss/confirm` 通知后端记录 `oss_file_record`

### 8.4 OSS 安全策略

- **私有 Bucket**：所有访问通过后端生成**签名 URL**（默认 1 小时有效）
- **防盗链**：配置 Referer 白名单，仅允许自家域名
- **上传限制**：后端 STS Token 策略限制单文件 ≤ 100MB，仅允许 `image/*` 和 `video/*` MIME 类型
- **生命周期规则**：标记 `is_orphan=1` 的文件 30 天后自动删除（兜底策略）

### 8.5 无效文件清理定时任务

- **执行频率**：每天凌晨 3:00
- **逻辑**：
  1. 查询 `oss_file_record.is_orphan = 1 AND created_at < NOW() - INTERVAL 7 DAY` 的记录
  2. 调用 OSS SDK 批量删除对应 `oss_key`
  3. 删除 `oss_file_record` 中的对应记录
- **孤立判定**：关联业务记录（diary/album_item等）被删除或引用断裂时，标记为孤立

---

## 九、系统全局约束规则

### 9.1 数据隔离规则（最高优先级）

> **原则：所有业务数据必须按情侣空间隔离，用户只能访问自己所属空间的数据。**

1. **情侣空间 ID 来源**：后端从 JWT Token 中解析当前用户 `couple_id`，**禁止前端在请求参数中传递 `coupleId`**
2. **MyBatis-Plus 拦截器**：全局 `DataScopeInterceptor` 拦截所有查询，自动在 WHERE 条件中追加 `couple_id = ?`，从 SecurityContext 获取当前用户的空间 ID
3. **写操作校验**：INSERT / UPDATE 时，强制将 `couple_id` 设置为当前用户所属空间，忽略请求体中的任何 `coupleId` 字段
4. **未绑定用户**：`couple_id = NULL`，仅可操作个人数据（`created_by = 自身ID`），不可访问任何情侣空间数据

### 9.2 隐私权限规则

| 内容类型 | 可见范围 |
|----------|----------|
| **公开内容**（`visibility=1`） | 情侣空间内双方均可查看、编辑 |
| **私密内容**（`visibility=0`） | **仅创建者本人可见**，另一半无权访问 |
| **情侣空间设置** | 双方均可修改（名称、背景、标语、主题色） |
| **个人设置** | 仅本人可修改（密码、头像、昵称、邮箱） |

**实现方式**：
- 查询时：公开内容按 `couple_id` 过滤；私密内容额外追加 `created_by = currentUserId`
- 编辑/删除时：校验 `created_by = currentUserId` 或 `visibility=1 AND couple_id = currentCoupleId`

### 9.3 注册与情侣绑定规则

```
[用户A注册] → 未绑定状态 → 创建情侣空间 → 生成邀请码(7天有效)
                                              │
[用户B注册] → 未绑定状态 → 输入邀请码 ─────────┘
                                              │
                                    ┌─────────┘
                                    ▼
                            绑定完成，双方归属同一空间
                            用户A: role_in_couple = 1 (男生)
                            用户B: role_in_couple = 2 (女生)
```

**硬性约束**：
1. 用户名全局唯一，注册时校验
2. 邀请码 7 天有效，过期自动失效，需重新生成
3. 一个账号仅可绑定一个情侣空间，已绑定用户不可再次输入邀请码
4. 情侣空间最多容纳 2 人，满员后邀请码自动失效
5. 邀请码绑定后，双方自动获得对应性别角色
6. 解除绑定：不支持自主解绑（需管理员后台操作或走申诉流程）

### 9.4 文件上传规范

| 约束项 | 规范 |
|--------|------|
| **允许格式（图片）** | `image/jpeg` `image/png` `image/gif` `image/webp` |
| **允许格式（视频）** | `video/mp4` `video/webm` |
| **图片大小上限** | 10MB（头像 2MB） |
| **视频大小上限** | 100MB |
| **后端校验** | 校验文件 Magic Number（文件头魔数），不信任 Content-Type |
| **前端校验** | 文件选择时过滤扩展名 + MIME 类型 |
| **上传频率** | 单用户每分钟最多 20 次上传（防滥用） |
| **存储路径** | 强制按 `/{coupleId}/{materialType}/{yyyy-MM}/{uuid}.{ext}` 归档 |
| **数据库存储** | 仅保存 OSS URL，不存储 Base64 或本地路径 |

### 9.5 安全全局约束

| 约束 | 说明 |
|------|------|
| **密码存储** | BCrypt 加密，禁止明文或弱哈希（MD5/SHA1） |
| **传输加密** | 生产环境强制 HTTPS，禁止 HTTP 明文传输 |
| **JWT 过期** | Access Token 2 小时，Refresh Token 7 天 |
| **注册限流** | 同 IP 每分钟最多 3 次注册请求 |
| **登录限流** | 同账号 5 分钟内最多 5 次失败尝试，超限锁定 15 分钟 |
| **请求体大小** | 全局限制 `spring.servlet.multipart.max-file-size: 100MB` |
| **SQL 注入** | MyBatis-Plus 参数化查询，禁止 `${}` 拼接 |

### 9.6 前端全局约束

| 约束 | 说明 |
|------|------|
| **Token 管理** | JWT 存储在 `localStorage`，Axios 拦截器自动附带 `Authorization: Bearer <token>` |
| **路由守卫** | 未登录用户跳转登录页；未绑定用户访问情侣功能时提示先绑定 |
| **响应式断点** | 手机 < 768px < 平板 < 1024px < 桌面 |
| **主题切换** | `<html class="theme-light|theme-dark">` 切换 CSS 变量，持久化到 `localStorage` |
| **图片懒加载** | 相册瀑布流、时光轴均启用懒加载 |
| **错误统一处理** | Axios 响应拦截器处理 401（跳登录）、403（无权限提示）、5xx（网络异常提示） |

---

## 十、分阶段开发落地规划

| 阶段 | 内容 | 优先级 |
|------|------|--------|
| **Phase 1 — 基础骨架** | 项目初始化、数据库建表、Spring Security+JWT 集成、前端项目脚手架、登录注册页面 | P0 |
| **Phase 2 — 核心业务** | 情侣空间创建/邀请码绑定、纪念日 CRUD、日记模块（含富文本和配图）、相册模块（含 OSS 上传） | P0 |
| **Phase 3 — 扩展功能** | 愿望清单、约会规划、时光轴总览、恋爱天数实时展示 | P1 |
| **Phase 4 — 体验增强** | 浅色/夜间主题切换、响应式适配、动画效果、邮件提醒定时任务 | P1 |
| **Phase 5 — 运维与安全** | OSS 清理定时任务、限流、HTTPS部署、数据导出、可视化统计图表 | P2 |
| **Phase 6 — 增值功能** | 恋爱数据可视化统计图表、年度回忆报告、自定义主题色、更多纪念日类型 | P3 |

---

*本文档为项目唯一真实档案，所有开发决策需以此为准。需求变更时优先更新此文档。*
