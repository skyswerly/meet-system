# 遇见系统 — Spring Boot 架构设计

> **版本**: 1.0.0 | **日期**: 2026-06-19 | **基准文档**: CLAUDE.md v1.0

---

## 一、架构总览

### 1.1 分层架构图

```
┌─────────────────────────────────────────────────────────┐
│                    表示层 (Controller)                     │
│  AuthController · CoupleController · DiaryController …   │
│  @RestController + @Valid 参数校验 → 统一返回 Result<T>    │
├─────────────────────────────────────────────────────────┤
│                    业务逻辑层 (Service)                     │
│  AuthService · CoupleSpaceService · DiaryService …       │
│  Interface + Impl · @Transactional · 业务异常抛出          │
├─────────────────────────────────────────────────────────┤
│                    数据访问层 (Mapper)                      │
│  SysUserMapper · CoupleSpaceMapper … (MyBatis-Plus)      │
│  BaseMapper<T> 继承 · Lambda QueryWrapper · 分页插件       │
├─────────────────────────────────────────────────────────┤
│                    基础设施层 (Infrastructure)               │
│  Security (JWT + Spring Security)                        │
│  DataScopeInterceptor (情侣空间数据隔离)                    │
│  @RateLimit · @RequireBinding (AOP 切面)                  │
│  OssUtil · DateUtil · GlobalExceptionHandler             │
├─────────────────────────────────────────────────────────┤
│                    数据层                                  │
│  MySQL 8.0 (InnoDB) · Redis (缓存/限流) · 阿里云 OSS      │
└─────────────────────────────────────────────────────────┘
```

### 1.2 技术栈速览

| 层级 | 技术 | 版本 |
|------|------|------|
| 框架 | Spring Boot | 3.3.5 |
| 语言 | Java | 17 (LTS) |
| 安全 | Spring Security + jjwt | 6.x + 0.12.6 |
| ORM | MyBatis-Plus | 3.5.7 |
| 数据库 | MySQL | 8.0+ |
| 缓存 | Redis (optional) | — |
| 对象存储 | Aliyun OSS SDK | 3.17.4 |
| 工具集 | Hutool | 5.8.29 |
| 校验 | Hibernate Validator | — |
| 简化 | Lombok | — |

---

## 二、完整包结构设计

```
com.sky.meet
├── MeetApplication.java                  # @SpringBootApplication 启动类
│
├── config/                               # ===== 配置层 =====
│   ├── SecurityConfig.java               # Spring Security 过滤器链 + BCrypt
│   ├── MyBatisPlusConfig.java            # 分页插件 + 数据隔离拦截器注册
│   ├── OssConfig.java                    # 阿里云 OSS 客户端 @ConfigurationProperties
│   ├── WebMvcConfig.java                 # CORS 跨域 + 拦截器注册
│   ├── MailConfig.java                   # JavaMailSender 配置 (可选)
│   ├── RedisConfig.java                  # RedisTemplate 序列化配置 (可选)
│   └── MetaObjectHandlerConfig.java      # MyBatis-Plus created_at/updated_at 自动填充
│
├── security/                             # ===== 安全认证层 =====
│   ├── JwtTokenProvider.java             # JWT 生成 / 解析 / 校验
│   ├── JwtAuthenticationFilter.java      # OncePerRequestFilter — Authorization 头提取
│   ├── MeetUserContext.java              # JWT 解析后的用户上下文 POJO
│   ├── SecurityContextHolder.java        # ThreadLocal 持有当前请求用户上下文
│   └── UserDetailsServiceImpl.java       # Spring Security UserDetailsService
│
├── controller/                           # ===== REST 控制器层 =====
│   ├── AuthController.java               # 注册 / 登录 / 邀请码绑定 (公开接口)
│   ├── CoupleController.java             # 情侣空间 CRUD + 邀请码管理
│   ├── AnniversaryController.java        # 纪念日 CRUD + 提醒设置
│   ├── DiaryController.java              # 日记 CRUD + 列表分页
│   ├── AlbumController.java              # 相册分类 CRUD
│   ├── AlbumItemController.java          # 相册素材上传 / 删除 / 列表
│   ├── WishController.java               # 愿望清单 CRUD + 完成打卡
│   ├── DatePlanController.java           # 约会规划 CRUD + 状态变更
│   ├── TimelineController.java           # 时光轴聚合查询
│   ├── ProfileController.java            # 个人中心 (资料 / 密码)
│   ├── OssController.java                # STS 临时凭证 / 上传回调确认
│   └── AdminController.java              # 后台: 数据导出 / 统计 (P2)
│
├── service/                              # ===== 业务逻辑接口 =====
│   ├── AuthService.java
│   ├── CoupleSpaceService.java
│   ├── AnniversaryService.java
│   ├── DiaryService.java
│   ├── AlbumService.java
│   ├── AlbumItemService.java
│   ├── WishService.java
│   ├── DatePlanService.java
│   ├── TimelineService.java
│   ├── ProfileService.java
│   ├── OssService.java
│   └── impl/                             # 实现类 (*ServiceImpl)
│       ├── AuthServiceImpl.java
│       ├── CoupleSpaceServiceImpl.java
│       └── ...
│
├── mapper/                               # ===== MyBatis-Plus Mapper =====
│   ├── SysUserMapper.java                # extends BaseMapper<SysUser>
│   ├── CoupleSpaceMapper.java
│   ├── AnniversaryMapper.java
│   ├── DiaryMapper.java
│   ├── DiaryImageMapper.java
│   ├── AlbumMapper.java
│   ├── AlbumItemMapper.java
│   ├── WishMapper.java
│   ├── DatePlanMapper.java
│   └── OssFileRecordMapper.java
│
├── entity/                               # ===== 数据库实体 (POJO) =====
│   ├── BaseEntity.java                   # 抽象基类: createdAt / updatedAt / deleted
│   ├── SysUser.java
│   ├── CoupleSpace.java
│   ├── Anniversary.java
│   ├── Diary.java
│   ├── DiaryImage.java
│   ├── Album.java
│   ├── AlbumItem.java
│   ├── Wish.java
│   ├── DatePlan.java
│   └── OssFileRecord.java
│
├── dto/                                  # ===== 请求数据传输对象 =====
│   ├── auth/
│   │   ├── LoginDTO.java
│   │   ├── RegisterDTO.java
│   │   └── BindCoupleDTO.java
│   ├── couple/
│   │   ├── CreateSpaceDTO.java
│   │   └── UpdateSpaceDTO.java
│   ├── diary/
│   │   └── DiarySaveDTO.java
│   ├── album/
│   │   ├── AlbumSaveDTO.java
│   │   └── AlbumItemSaveDTO.java
│   ├── anniversary/
│   │   └── AnniversarySaveDTO.java
│   ├── wish/
│   │   ├── WishSaveDTO.java
│   │   └── WishCompleteDTO.java
│   ├── dateplan/
│   │   └── DatePlanSaveDTO.java
│   ├── profile/
│   │   ├── ProfileUpdateDTO.java
│   │   └── PasswordChangeDTO.java
│   └── common/
│       └── PageQueryDTO.java             # page / size / sort 通用分页
│
├── vo/                                   # ===== 视图对象 (返回前端) =====
│   ├── Result.java                       # 统一响应体 { code, message, data }
│   ├── PageVO.java                       # 分页响应 { records, total, page, size }
│   ├── auth/
│   │   ├── LoginVO.java                  # accessToken + refreshToken + userInfo
│   │   └── UserInfoVO.java
│   ├── couple/
│   │   ├── CoupleSpaceVO.java
│   │   └── InviteCodeVO.java
│   ├── diary/
│   │   └── DiaryVO.java
│   ├── album/
│   │   ├── AlbumVO.java
│   │   └── AlbumItemVO.java
│   ├── anniversary/
│   │   └── AnniversaryVO.java
│   ├── wish/
│   │   └── WishVO.java
│   ├── dateplan/
│   │   └── DatePlanVO.java
│   └── timeline/
│       └── TimelineItemVO.java
│
├── enums/                                # ===== 枚举 =====
│   ├── BindStatus.java                   # UNBOUND(0) / BOUND(1)
│   ├── Gender.java                       # UNKNOWN(0) / MALE(1) / FEMALE(2)
│   ├── RoleInCouple.java                 # MALE(1) / FEMALE(2)
│   ├── Visibility.java                   # PRIVATE(0) / PUBLIC(1)
│   ├── AnniversaryType.java              # LOVE_DATE / BIRTHDAY / FESTIVAL / MEET_DATE / CUSTOM
│   ├── MaterialType.java                 # IMAGE(1) / VIDEO(2)
│   ├── WishStatus.java                   # PENDING(0) / COMPLETED(1)
│   ├── DatePlanStatus.java               # PENDING(0) / COMPLETED(1) / CANCELLED(2)
│   └── FileType.java                     # AVATAR / DIARY / ALBUM / WISH / BG_IMAGE
│
├── exception/                            # ===== 异常处理 =====
│   ├── BusinessException.java            # 业务异常 (code + message)
│   └── GlobalExceptionHandler.java       # @RestControllerAdvice 全局异常处理
│
├── interceptor/                          # ===== 拦截器 / 切面 =====
│   ├── DataScopeInterceptor.java         # MyBatis-Plus 数据权限拦截器
│   └── RequireBindingAspect.java         # @RequireBinding AOP 切面
│
├── annotation/                           # ===== 自定义注解 =====
│   ├── RateLimit.java                    # 接口限流 (key + limit + window)
│   └── RequireBinding.java               # 要求已绑定情侣空间
│
├── aspect/                               # ===== AOP 切面实现 =====
│   └── RateLimitAspect.java              # @RateLimit 基于 Redis/Guava 的限流逻辑
│
├── schedule/                             # ===== 定时任务 =====
│   ├── AnniversaryReminder.java          # 纪念日邮件提醒 (每天 9:00)
│   └── OssCleanupJob.java                # OSS 孤立文件清理 (每天 3:00)
│
└── utils/                                # ===== 工具类 =====
    ├── DateUtil.java                     # 日期计算 (恋爱天数 / 倒计时)
    └── OssUtil.java                      # OSS 上传 / 签名URL / 删除
```

### 2.1 包结构设计原则 (Spring Boot 最佳实践)

| 原则 | 说明 |
|------|------|
| **按功能分包** | controller / service / mapper / entity 水平分层，每层一个包 |
| **DTO 与 Entity 分离** | 请求对象 (dto) 和响应对象 (vo) 独立于数据库实体，避免内部字段泄露 |
| **Interface + Impl** | Service 层接口与实现分离，便于单元测试 Mock |
| **枚举统一管理** | 所有数据库枚举字段对应 Java enum，使用 `@EnumValue` 标注 MyBatis-Plus 序列化值 |
| **异常集中处理** | 业务层抛出 `BusinessException`，由 `GlobalExceptionHandler` 统一转换为 `Result<T>` |
| **AOP 横切关注点** | 限流 (`@RateLimit`)、绑定校验 (`@RequireBinding`) 使用 AOP 实现，不侵入业务代码 |
| **配置外部化** | 敏感信息 (`JWT_SECRET`, `DB_PASSWORD`, OSS 密钥) 通过环境变量注入，不写死在配置文件 |

---

## 三、Spring Boot 最佳实践落地指南

### 3.1 Controller 层规范

```java
// ✅ 推荐写法
@RestController
@RequestMapping("/api/v1/diary")
@RequiredArgsConstructor
public class DiaryController {

    private final DiaryService diaryService;

    @GetMapping
    public Result<PageVO<DiaryVO>> page(@Valid PageQueryDTO query) {
        return Result.ok(diaryService.page(query));
    }

    @GetMapping("/{id}")
    public Result<DiaryVO> getById(@PathVariable Long id) {
        return Result.ok(diaryService.findById(id));
    }

    @PostMapping
    public Result<DiaryVO> create(@Valid @RequestBody DiarySaveDTO dto) {
        return Result.ok(diaryService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<DiaryVO> update(@PathVariable Long id, @Valid @RequestBody DiarySaveDTO dto) {
        return Result.ok(diaryService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        diaryService.delete(id);
        return Result.ok();
    }
}
```

```java
// ❌ 反模式 — 禁止事项
// 1. Controller 中直接操作 Mapper — 必须在 Service 层
// 2. 返回 Entity 给前端 — 必须使用 VO
// 3. HTTP 方法语义混乱 — POST 不用于幂等更新，PUT 不用于创建
```

### 3.2 Service 层规范

```java
// ✅ 接口定义
public interface DiaryService {
    PageVO<DiaryVO> page(PageQueryDTO query);
    DiaryVO findById(Long id);
    DiaryVO create(DiarySaveDTO dto);
    DiaryVO update(Long id, DiarySaveDTO dto);
    void delete(Long id);
}

// ✅ 实现类
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)   // 类级别默认只读事务
public class DiaryServiceImpl implements DiaryService {

    private final DiaryMapper diaryMapper;
    private final DiaryImageMapper diaryImageMapper;

    @Override
    public PageVO<DiaryVO> page(PageQueryDTO query) {
        Page<Diary> page = new Page<>(query.getPage(), query.getSize());
        // 数据隔离: 从 SecurityContextHolder 获取 coupleId
        Long coupleId = SecurityContextHolder.getCoupleId();
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<Diary>()
            .eq(Diary::getCoupleId, coupleId)
            .orderByDesc(Diary::getDiaryDate);
        diaryMapper.selectPage(page, wrapper);
        // Entity → VO 转换
        return PageVO.from(page, this::toVO);
    }

    @Override
    @Transactional   // 写操作显式声明
    public DiaryVO create(DiarySaveDTO dto) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        Long userId = SecurityContextHolder.getUserId();
        Diary diary = new Diary();
        BeanUtil.copyProperties(dto, diary);
        diary.setCoupleId(coupleId);       // ⚠️ 从 Token 获取，不相信前端传参
        diary.setCreatedBy(userId);
        diaryMapper.insert(diary);
        return toVO(diary);
    }

    // 私有转换方法
    private DiaryVO toVO(Diary entity) { /* Entity → VO */ }
}
```

### 3.3 数据隔离核心策略

> **最高优先级原则**：所有业务数据必须按情侣空间隔离，禁止跨空间访问。

```
请求流程:
  HTTP Request (Authorization Header: Bearer <JWT>)
    │
    ▼
  JwtAuthenticationFilter
    ├── 解析 Token → MeetUserContext { userId, coupleId, bindStatus }
    └── 存入 SecurityContextHolder (ThreadLocal)
    │
    ▼
  业务查询 (Service / Mapper)
    ├── SecurityContextHolder.getCoupleId()   ← 获取当前用户空间ID
    ├── QueryWrapper.eq("couple_id", coupleId) ← 强制注入查询条件
    └── 写操作时：entity.setCoupleId(coupleId) ← 忽略请求体中的 coupleId
    │
    ▼
  DataScopeInterceptor (MyBatis-Plus 拦截器)
    └── 全局自动在 WHERE 条件追加 couple_id = ?
```

### 3.4 异常处理策略

```
异常层次:
  RuntimeException
    ├── BusinessException(code, message)    ← 业务层抛出
    │     ├── 400: 参数错误
    │     ├── 401: 未登录
    │     ├── 403: 无权限 / 未绑定
    │     ├── 404: 资源不存在
    │     └── 409: 冲突 (如用户名已存在)
    └── 其他 Exception → GlobalExceptionHandler 兜底 500

处理链:
  Controller → Service (throw BusinessException)
    → GlobalExceptionHandler (@RestControllerAdvice)
      → Result.fail(code, message) JSON 响应
```

### 3.5 配置管理策略

| 配置类别 | 管理方式 |
|----------|----------|
| **非敏感配置** | `application.yml` 主配置 + `application-{profile}.yml` 环境覆盖 |
| **敏感配置** | 环境变量 `JWT_SECRET`, `DB_PASSWORD`, `OSS_ACCESS_KEY_ID`, `OSS_ACCESS_KEY_SECRET`, `MAIL_PASSWORD` |
| **业务常量** | `@ConfigurationProperties` 绑定到强类型 Java 类 (如 `OssConfig`, `JwtProperties`) |
| **生产部署** | 禁止在配置文件中写死密钥；通过 Docker env / K8s Secret / 系统环境变量注入 |

### 3.6 事务管理

| 场景 | 策略 |
|------|------|
| **Service 类级别** | `@Transactional(readOnly = true)` — 查询默认只读 |
| **写操作** | 方法级 `@Transactional` — 覆盖类级别只读 |
| **多表操作** | 如 `createSpace(创建空间+更新用户绑定)` 使用 `@Transactional` 确保原子性 |
| **事务传播** | 默认 `REQUIRED`，无需自定义 |
| **超时控制** | `@Transactional(timeout = 30)` — OSS 上传相关长事务设置合理超时 |

---

## 四、关键技术决策记录

| 决策点 | 选择 | 理由 |
|--------|------|------|
| **认证方案** | JWT 无状态 Token | 无需服务端 Session，天然支持水平扩展 |
| **ORM 框架** | MyBatis-Plus (非 JPA) | 复杂查询灵活，Lambda QueryWrapper 防字段名硬编码 |
| **逻辑删除** | `@TableLogic` | 情侣数据具备"回收站"语义，暂不需要物理删除 |
| **主键策略** | 雪花 ID (`ASSIGN_ID`) | 分布式唯一，趋势递增，比自增 ID 更安全 |
| **API 版本** | 路径版本 `/api/v1/` | 显式清晰，为未来 breaking changes 留空间 |
| **DTO 校验** | `@Valid` + Hibernate Validator | 声明式校验，减少 if-else 样板代码 |
| **构造注入** | Lombok `@RequiredArgsConstructor` | 更安全（final 字段不可变），测试更简单 |
| **对象映射** | Hutool `BeanUtil` / 手动 setter | MapStruct 可备选，初期避免额外依赖 |

---

## 五、分阶段实施对照

| 阶段 | 涉及包 | 交付物 |
|------|--------|--------|
| **Phase 1** | config, security, exception, utils, entity, mapper, dto/auth, vo, enums | 项目骨架、JWT 认证、全局异常处理、建表 SQL |
| **Phase 2** | controller (Auth/Couple/Diary/Album/Oss), service/impl | 注册登录、情侣空间、日记 CRUD、OSS 上传 |
| **Phase 3** | controller (Anniversary/Wish/DatePlan/Timeline), schedule | 纪念日、愿望清单、约会、时光轴、邮件提醒 |
| **Phase 4** | aspect, interceptor, annotation | 限流、数据隔离、前端主题、动画 |
| **Phase 5** | controller (Admin), schedule (OssCleanupJob) | 导出、统计、OSS 清理、HTTPS 部署 |
| **Phase 6** | — | 统计仪表盘、年度报告、更多纪念日类型 |

---

*本文档为 Spring Boot 后端架构的唯一真实来源，开发时以此为准。*
