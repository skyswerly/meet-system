# 遇见系统 (Meet System)

> 💕 私人情侣专属回忆记录平台 — 为每一对恋人打造的独立私密空间

![](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen) ![](https://img.shields.io/badge/Vue-3.5-blue) ![](https://img.shields.io/badge/JDK-17%2B-orange) ![](https://img.shields.io/badge/MySQL-8.0-blue)

---

## 项目简介

**遇见系统**是一套面向多对情侣的私密回忆记录平台。每对情侣拥有完全隔离的独立空间，支持日记、相册、纪念日、愿望清单、约会规划等功能，配合恋爱天数实时展示、时光轴总览和纪念日邮件提醒，强化亲密关系的仪式感。

### 核心价值

- 🔒 **私密性** — 每对情侣拥有完全隔离的数据空间
- 💝 **仪式感** — 恋爱天数实时展示、纪念日倒计时、时光轴总览
- 🎨 **温柔治愈** — 玫瑰金浪漫配色、柔和动画、浅色/夜间双主题
- 📱 **全终端适配** — PC / 平板 / 手机浏览器响应式访问

---

## 技术栈

### 后端

| 层级 | 技术 |
|------|------|
| 语言 | Java 17+ |
| 框架 | Spring Boot 3.3.5 |
| 安全 | Spring Security + JWT (jjwt 0.12) |
| ORM | MyBatis-Plus 3.5.7 |
| 数据库 | MySQL 8.0 (InnoDB / utf8mb4) |
| 存储 | Aliyun OSS |
| 缓存 | Redis (可选) |
| 邮件 | Spring Mail (QQ SMTP) |

### 前端

| 层级 | 技术 |
|------|------|
| 框架 | Vue 3 (Composition API) |
| 构建 | Vite 6 |
| UI 库 | Element Plus 2.9 |
| 状态管理 | Pinia 3 |
| 路由 | Vue Router 4 |
| HTTP | Axios |
| 样式 | SCSS + CSS Variables |
| 图片预览 | Viewer.js |
| 安全 | DOMPurify |

---

## 功能模块

### 已实现

| 模块 | 功能 |
|------|------|
| 认证 | 邮箱注册/登录、JWT 无状态认证、Token 刷新、邀请码绑定 |
| 情侣空间 | 创建空间、邀请码生成、角色选择、空间设置 |
| 纪念日 | CRUD、类型分类、即将到来提醒、每年重复、首页倒计时 |
| 日记 | 富文本编辑、私密/公开可见性、心情标签、配图上传、分页列表 |
| 相册 | 创建相册、瀑布流宫格、多选批量删除、图片点击放大预览 |
| 愿望清单 | CRUD、状态筛选、打卡上传多图、轮播查看 |
| 约会规划 | CRUD、状态流转、预算管理、待办清单 |
| 时光轴 | 日记/相册/纪念日/愿望按月聚合展示、图片缩略图 |
| 个人中心 | 资料编辑（静态/编辑双模式）、头像上传、密码修改、主题切换 |
| 文件上传 | OSS 后端中转上传、Presigned URL 访问、文件追踪 |
| 定时任务 | 纪念日邮件提醒、OSS 孤立文件清理 |
| 主题 | 浅色玫瑰金 / 深色玫瑰暗调双主题 |

---

## 项目结构

```
meet-system/
├── server/                          # Spring Boot 后端
│   ├── src/main/java/com/sky/meet/
│   │   ├── config/                  # 配置 (Security, OSS, Jackson, CORS)
│   │   ├── controller/              # 10 个 REST 控制器
│   │   ├── service/                 # 业务逻辑接口 + impl
│   │   ├── mapper/                  # MyBatis-Plus Mapper
│   │   ├── entity/                  # 10 个数据库实体
│   │   ├── dto/                     # 请求 DTO
│   │   ├── vo/                      # 响应 VO
│   │   ├── security/                # JWT + Security
│   │   ├── interceptor/             # DataScopeInterceptor
│   │   ├── schedule/                # 定时任务
│   │   └── utils/                   # 工具类 (OssUtil, DateUtil)
│   └── src/main/resources/
│       ├── application.yml
│       ├── application-dev.yml
│       └── db/migration/            # SQL 初始化脚本
├── client/                          # Vue 3 前端
│   ├── src/
│   │   ├── api/                     # Axios 封装 + API 模块
│   │   ├── components/              # 通用组件 + 布局
│   │   ├── views/                   # 12 个页面视图
│   │   ├── stores/                  # Pinia 状态管理
│   │   ├── router/                  # 路由守卫
│   │   ├── styles/                  # 主题变量 + 全局样式
│   │   └── utils/                   # 工具函数
│   └── vite.config.js
├── docs/                            # 项目文档
├── skills/                          # 开发规范文档
└── README.md
```

---

## 快速开始

### 前置条件

- JDK 17+
- MySQL 8.0+
- Node.js 18+
- Redis (可选)

### 1. 初始化数据库

```bash
mysql -u root -p < server/src/main/resources/db/migration/V1__init_schema.sql
```

### 2. 配置环境变量

编辑 `server/src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    username: root
    password: your-password
```

### 3. 启动后端

```bash
cd server
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 4. 启动前端

```bash
cd client
npm install
npm run dev
```

### 5. 访问

打开 `http://localhost:5173`，注册账号，创建情侣空间，开始使用。

---

## 部署

- **快速演示**: [ngrok 隧道方案](docs/quick-deploy.md) — 5 分钟公网访问
- **生产部署**: [完整部署指南](docs/deploy-guide.md) — Nginx + HTTPS + Systemd

---

## 文档索引

| 文档 | 说明 |
|------|------|
| [项目需求说明](docs/%E9%A1%B9%E7%9B%AE%E9%9C%80%E6%B1%82%E8%AF%B4%E6%98%8E.md) | 产品定位、功能规格、数据库设计 |
| [接口文档](docs/%E6%8E%A5%E5%8F%A3%E6%96%87%E6%A1%A3.md) | REST API 完整接口规范 |
| [调试问题与解决方案](docs/%E8%B0%83%E8%AF%95%E9%97%AE%E9%A2%98%E4%B8%8E%E8%A7%A3%E5%86%B3%E6%96%B9%E6%A1%88.md) | 开发中遇到的 Bug 及修复记录 |
| [快速部署](docs/quick-deploy.md) | ngrok / Railway 简易上线 |
| [生产部署](docs/deploy-guide.md) | ECS + Nginx + HTTPS 完整流程 |
| [数据库设计](docs/database-design.md) | 表结构 + 索引设计 |
| [Spring Boot 架构](docs/spring-boot-architecture.md) | 后端分层设计 |
| [前端开发规范](skills/vue-springboot-frontend.md) | Vue + Spring Boot 对接模式 |
| [联调手册](skills/fullstack-integration.md) | 前后端联调技巧 |

---

## License

MIT
