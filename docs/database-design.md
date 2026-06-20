# 遇见系统 — 数据库设计

> **版本**: 1.0.0 | **日期**: 2026-06-19 | **数据库**: MySQL 8.0+ / InnoDB / utf8mb4

---

## 一、设计原则

| 原则 | 说明 |
|------|------|
| **引擎** | 全部使用 InnoDB — 支持事务、行级锁、外键约束 |
| **字符集** | utf8mb4 + utf8mb4_unicode_ci — 完整 Unicode 支持（含 Emoji） |
| **主键** | 雪花 ID (BIGINT) — MyBatis-Plus `IdType.ASSIGN_ID` |
| **逻辑删除** | `deleted` TINYINT (0-正常 1-删除) — MyBatis-Plus `@TableLogic` |
| **时间字段** | `created_at` 插入时自动填充，`updated_at` 插入/更新自动填充 |
| **命名规范** | 表名/字段名全小写下划线分隔；索引 `uk_*` (唯一) / `idx_*` (普通) |
| **冗余策略** | 仅 `album_item` 冗余 `couple_id` 以加速跨相册查询；其余不冗余 |
| **JSON 字段** | `date_plan.todo_list` 使用 MySQL JSON 类型，其余用 TEXT |

---

## 二、实体关系图 (ER)

```
┌──────────┐       ┌──────────────┐
│ sys_user │───────│ couple_space │
│          │ N : 1 │              │
│  id (PK) │       │  id (PK)     │
│ couple_id├───────┤  invite_code │
│ username │       │  love_date   │
│  ...     │       │  ...         │
└────┬─────┘       └──────┬───────┘
     │                    │
     │ 1 : N              │ 1 : N
     │ (created_by)       │ (couple_id)
     │                    │
     ▼                    ▼
┌──────────┐   ┌──────────────┐   ┌──────────┐   ┌──────────────┐
│  diary   │   │ anniversary  │   │  album   │   │  date_plan   │
│          │   │              │   │          │   │              │
│ id (PK)  │   │ id (PK)      │   │ id (PK)  │   │ id (PK)      │
│couple_id │   │ couple_id    │   │couple_id │   │ couple_id    │
│created_by│   │ created_by   │   │created_by│   │ created_by   │
└────┬─────┘   └──────────────┘   └────┬─────┘   └──────────────┘
     │ 1 : N                          │ 1 : N
     │                                │
     ▼                                ▼
┌──────────────┐               ┌──────────────┐
│ diary_image  │               │ album_item   │
│              │               │              │
│ id (PK)      │               │ id (PK)      │
│ diary_id     │               │ album_id     │
└──────────────┘               │ couple_id    │
                               └──────────────┘
┌──────────┐   ┌──────────────┐
│  wish    │   │oss_file_record│
│          │   │              │
│ id (PK)  │   │ id (PK)      │
│couple_id │   │ oss_key (UK) │
│created_by│   │ couple_id    │
└──────────┘   └──────────────┘
```

### 关系说明

| 关系 | 类型 | 外键 |
|------|------|------|
| sys_user → couple_space | N:1 | `sys_user.couple_id` → `couple_space.id` |
| 所有业务表 → couple_space | N:1 | `*.couple_id` → `couple_space.id` |
| diary → diary_image | 1:N | `diary_image.diary_id` → `diary.id` |
| album → album_item | 1:N | `album_item.album_id` → `album.id` |
| 所有业务表 → sys_user (创建者) | N:1 | `*.created_by` → `sys_user.id` |

---

## 三、完整表结构设计

### 3.1 `sys_user` — 系统用户表

| # | 字段 | 类型 | 约束 | 默认值 | 说明 |
|---|------|------|------|--------|------|
| 1 | `id` | BIGINT | PK | — | 雪花 ID |
| 2 | `username` | VARCHAR(50) | NOT NULL, UNIQUE | — | 用户名，唯一不可重复 |
| 3 | `password` | VARCHAR(255) | NOT NULL | — | BCrypt 加密密文 |
| 4 | `nickname` | VARCHAR(50) | — | NULL | 展示昵称 |
| 5 | `avatar_url` | VARCHAR(500) | — | NULL | 头像 OSS URL |
| 6 | `gender` | TINYINT | — | 0 | 0-未知 1-男 2-女 |
| 7 | `bind_status` | TINYINT | NOT NULL | 0 | 0-未绑定 1-已绑定 |
| 8 | `couple_id` | BIGINT | FK, INDEX | NULL | 所属情侣空间 ID |
| 9 | `role_in_couple` | TINYINT | — | NULL | NULL-未绑定 1-男生 2-女生 |
| 10 | `email` | VARCHAR(100) | — | NULL | 邮箱（纪念日提醒用） |
| 11 | `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 注册时间 |
| 12 | `updated_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP ON UPDATE | 最后修改时间 |
| 13 | `deleted` | TINYINT | NOT NULL | 0 | 逻辑删除: 0-正常 1-删除 |

**索引**:
- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_username (username)`
- `KEY idx_couple_id (couple_id)`
- `KEY idx_bind_status (bind_status)` — 满员检查: 按空间查已绑定成员数

---

### 3.2 `couple_space` — 情侣空间表

| # | 字段 | 类型 | 约束 | 默认值 | 说明 |
|---|------|------|------|--------|------|
| 1 | `id` | BIGINT | PK | — | 雪花 ID |
| 2 | `name` | VARCHAR(100) | NOT NULL | — | 空间名称 |
| 3 | `love_date` | DATE | NOT NULL | — | 恋爱起始日 |
| 4 | `bg_image_url` | VARCHAR(500) | — | NULL | 空间背景图 OSS URL |
| 5 | `theme_color` | VARCHAR(20) | — | NULL | 自定义主题色 (#RRGGBB) |
| 6 | `slogan` | VARCHAR(200) | — | NULL | 情侣专属标语 |
| 7 | `invite_code` | VARCHAR(32) | UNIQUE | NULL | 当前有效邀请码 (8位随机) |
| 8 | `invite_code_expire` | DATETIME | — | NULL | 邀请码过期时间 (创建+7天) |
| 9 | `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 空间创建时间 |
| 10 | `updated_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP ON UPDATE | 最后修改时间 |
| 11 | `deleted` | TINYINT | NOT NULL | 0 | 逻辑删除 |

**索引**:
- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_invite_code (invite_code)`

---

### 3.3 `anniversary` — 纪念日表

| # | 字段 | 类型 | 约束 | 默认值 | 说明 |
|---|------|------|------|--------|------|
| 1 | `id` | BIGINT | PK | — | 雪花 ID |
| 2 | `couple_id` | BIGINT | NOT NULL, FK, INDEX | — | 所属情侣空间 |
| 3 | `title` | VARCHAR(100) | NOT NULL | — | 纪念日名称 |
| 4 | `date` | DATE | NOT NULL | — | 纪念日日期 |
| 5 | `type` | VARCHAR(20) | NOT NULL | 'CUSTOM' | LOVE_DATE / BIRTHDAY / FESTIVAL / MEET_DATE / CUSTOM |
| 6 | `repeat_yearly` | TINYINT | — | 1 | 是否每年重复: 0-否 1-是 |
| 7 | `remind_before_days` | INT | — | 0 | 提前 N 天提醒 |
| 8 | `remind_enabled` | TINYINT | — | 0 | 是否开启提醒: 0-否 1-是 |
| 9 | `notes` | VARCHAR(500) | — | NULL | 备注 |
| 10 | `created_by` | BIGINT | NOT NULL, FK | — | 创建者 |
| 11 | `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| 12 | `updated_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| 13 | `deleted` | TINYINT | NOT NULL | 0 | 逻辑删除 |

**索引**:
- `PRIMARY KEY (id)`
- `KEY idx_couple_id (couple_id)`
- `KEY idx_date (date)` — 定时任务按日期扫描提醒
- `KEY idx_couple_type (couple_id, type)` — 按类型筛选纪念日

---

### 3.4 `diary` — 回忆日记表

| # | 字段 | 类型 | 约束 | 默认值 | 说明 |
|---|------|------|------|--------|------|
| 1 | `id` | BIGINT | PK | — | 雪花 ID |
| 2 | `couple_id` | BIGINT | NOT NULL, FK, INDEX | — | 所属情侣空间 |
| 3 | `title` | VARCHAR(200) | NOT NULL | — | 日记标题 |
| 4 | `content` | LONGTEXT | — | NULL | 富文本正文 (Quill HTML) |
| 5 | `visibility` | TINYINT | NOT NULL | 1 | 0-私密 (仅创建者) 1-公开 (双人) |
| 6 | `mood` | VARCHAR(20) | — | NULL | 心情标签: 开心/感动/思念/日常/甜蜜 |
| 7 | `diary_date` | DATE | NOT NULL | — | 日记日期 (可补记) |
| 8 | `created_by` | BIGINT | NOT NULL, FK | — | 创建者 |
| 9 | `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| 10 | `updated_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| 11 | `deleted` | TINYINT | NOT NULL | 0 | 逻辑删除 |

**索引**:
- `PRIMARY KEY (id)`
- `KEY idx_couple_id (couple_id)`
- `KEY idx_diary_date (diary_date)` — 时光轴按时间排序
- `KEY idx_couple_visibility (couple_id, visibility)` — 联合索引加速隐私过滤
- `KEY idx_couple_created_by (couple_id, created_by)` — 私密日记查询: "我创建的 + 空间内 + 私密"

---

### 3.5 `diary_image` — 日记配图表

| # | 字段 | 类型 | 约束 | 默认值 | 说明 |
|---|------|------|------|--------|------|
| 1 | `id` | BIGINT | PK | — | 雪花 ID |
| 2 | `diary_id` | BIGINT | NOT NULL, FK, INDEX | — | 关联日记 |
| 3 | `oss_url` | VARCHAR(500) | NOT NULL | — | OSS 图片链接 |
| 4 | `sort_order` | INT | — | 0 | 排序序号 |
| 5 | `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |

**索引**:
- `PRIMARY KEY (id)`
- `KEY idx_diary_id (diary_id)`

> **设计说明**: 此表不继承 BaseEntity（无 updated_at / deleted），日记删除时级联删除配图。

---

### 3.6 `album` — 相册分类表

| # | 字段 | 类型 | 约束 | 默认值 | 说明 |
|---|------|------|------|--------|------|
| 1 | `id` | BIGINT | PK | — | 雪花 ID |
| 2 | `couple_id` | BIGINT | NOT NULL, FK, INDEX | — | 所属情侣空间 |
| 3 | `name` | VARCHAR(100) | NOT NULL | — | 相册名称 |
| 4 | `cover_url` | VARCHAR(500) | — | NULL | 封面图 OSS URL |
| 5 | `description` | VARCHAR(500) | — | NULL | 相册描述 |
| 6 | `sort_order` | INT | — | 0 | 排序 |
| 7 | `created_by` | BIGINT | NOT NULL, FK | — | 创建者 |
| 8 | `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| 9 | `updated_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| 10 | `deleted` | TINYINT | NOT NULL | 0 | 逻辑删除 |

**索引**:
- `PRIMARY KEY (id)`
- `KEY idx_couple_id (couple_id)`

---

### 3.7 `album_item` — 相册素材表

| # | 字段 | 类型 | 约束 | 默认值 | 说明 |
|---|------|------|------|--------|------|
| 1 | `id` | BIGINT | PK | — | 雪花 ID |
| 2 | `album_id` | BIGINT | NOT NULL, FK, INDEX | — | 所属相册 |
| 3 | `couple_id` | BIGINT | NOT NULL, FK, INDEX | — | 所属空间 (冗余，加速跨相册查询) |
| 4 | `type` | TINYINT | NOT NULL | — | 1-图片 2-短视频 |
| 5 | `oss_url` | VARCHAR(500) | NOT NULL | — | OSS 资源链接 |
| 6 | `thumbnail_url` | VARCHAR(500) | — | NULL | 缩略图 OSS URL (视频封面) |
| 7 | `description` | VARCHAR(500) | — | NULL | 文字描述 |
| 8 | `taken_at` | DATETIME | — | NULL | 拍摄/录制时间 |
| 9 | `created_by` | BIGINT | NOT NULL, FK | — | 上传者 |
| 10 | `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| 11 | `updated_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| 12 | `deleted` | TINYINT | NOT NULL | 0 | 逻辑删除 |

**索引**:
- `PRIMARY KEY (id)`
- `KEY idx_album_id (album_id)`
- `KEY idx_couple_id (couple_id)`
- `KEY idx_album_couple (album_id, couple_id)` — 联合索引: 相册内按空间查询素材

---

### 3.8 `wish` — 愿望清单表

| # | 字段 | 类型 | 约束 | 默认值 | 说明 |
|---|------|------|------|--------|------|
| 1 | `id` | BIGINT | PK | — | 雪花 ID |
| 2 | `couple_id` | BIGINT | NOT NULL, FK, INDEX | — | 所属情侣空间 |
| 3 | `title` | VARCHAR(200) | NOT NULL | — | 愿望标题 |
| 4 | `description` | VARCHAR(1000) | — | NULL | 详细描述 |
| 5 | `status` | TINYINT | NOT NULL | 0 | 0-待完成 1-已完成 |
| 6 | `completed_at` | DATETIME | — | NULL | 完成时间 |
| 7 | `completed_image_url` | VARCHAR(500) | — | NULL | 完成打卡 OSS 图片 |
| 8 | `completed_note` | VARCHAR(500) | — | NULL | 完成感言 |
| 9 | `created_by` | BIGINT | NOT NULL, FK | — | 创建者 |
| 10 | `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| 11 | `updated_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| 12 | `deleted` | TINYINT | NOT NULL | 0 | 逻辑删除 |

**索引**:
- `PRIMARY KEY (id)`
- `KEY idx_couple_id (couple_id)`
- `KEY idx_couple_status (couple_id, status)` — 按空间+状态联合筛选

---

### 3.9 `date_plan` — 约会规划表

| # | 字段 | 类型 | 约束 | 默认值 | 说明 |
|---|------|------|------|--------|------|
| 1 | `id` | BIGINT | PK | — | 雪花 ID |
| 2 | `couple_id` | BIGINT | NOT NULL, FK, INDEX | — | 所属情侣空间 |
| 3 | `title` | VARCHAR(200) | NOT NULL | — | 约会标题 |
| 4 | `location` | VARCHAR(300) | — | NULL | 约会地点 |
| 5 | `plan_date` | DATETIME | — | NULL | 计划约会时间 |
| 6 | `budget` | DECIMAL(10,2) | — | NULL | 预算金额 |
| 7 | `status` | TINYINT | NOT NULL | 0 | 0-待进行 1-已完成 2-已取消 |
| 8 | `todo_list` | JSON | — | NULL | 待办事项清单 `["订餐厅","买花"]` |
| 9 | `notes` | VARCHAR(500) | — | NULL | 备注 |
| 10 | `created_by` | BIGINT | NOT NULL, FK | — | 创建者 |
| 11 | `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| 12 | `updated_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| 13 | `deleted` | TINYINT | NOT NULL | 0 | 逻辑删除 |

**索引**:
- `PRIMARY KEY (id)`
- `KEY idx_couple_id (couple_id)`
- `KEY idx_couple_status (couple_id, status)` — 按空间+状态联合筛选
- `KEY idx_plan_date (plan_date)` — 即将到来的约会按时间排序

---

### 3.10 `oss_file_record` — OSS 文件追踪表

| # | 字段 | 类型 | 约束 | 默认值 | 说明 |
|---|------|------|------|--------|------|
| 1 | `id` | BIGINT | PK | — | 雪花 ID |
| 2 | `oss_key` | VARCHAR(500) | NOT NULL, UNIQUE | — | OSS 对象 Key |
| 3 | `oss_url` | VARCHAR(500) | NOT NULL | — | 完整访问 URL |
| 4 | `couple_id` | BIGINT | NOT NULL, FK, INDEX | — | 所属情侣空间 |
| 5 | `file_type` | VARCHAR(20) | NOT NULL | — | AVATAR / DIARY / ALBUM / WISH / BG_IMAGE |
| 6 | `file_size` | BIGINT | — | 0 | 文件大小 (字节) |
| 7 | `related_id` | BIGINT | — | NULL | 关联业务记录 ID |
| 8 | `uploaded_by` | BIGINT | NOT NULL, FK | — | 上传者 |
| 9 | `is_orphan` | TINYINT | NOT NULL | 0 | 0-关联 1-孤立 (待清理) |
| 10 | `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 上传时间 |

**索引**:
- `PRIMARY KEY (id)`
- `UNIQUE KEY uk_oss_key (oss_key)`
- `KEY idx_couple_id (couple_id)`
- `KEY idx_is_orphan (is_orphan)` — 清理任务扫描

---

## 四、索引设计总结

| 表 | 索引 | 类型 | 用途 |
|----|------|------|------|
| sys_user | `uk_username` | UNIQUE | 登录查询、用户名唯一校验 |
| sys_user | `idx_couple_id` | NORMAL | 按空间查成员 |
| sys_user | `idx_bind_status` | NORMAL | 满员检查: 按 bind_status 查已绑定用户 |
| couple_space | `uk_invite_code` | UNIQUE | 邀请码绑定查询 |
| anniversary | `idx_date` | NORMAL | 定时任务按日期扫描提醒 |
| anniversary | `idx_couple_type` | NORMAL | 按类型 (LOVE_DATE/BIRTHDAY/…) 筛选 |
| diary | `idx_diary_date` | NORMAL | 时光轴按时间排序 |
| diary | `idx_couple_visibility` | NORMAL | 隐私过滤 (couple_id + visibility 联合) |
| diary | `idx_couple_created_by` | NORMAL | 私密日记查询 (couple_id + created_by 联合) |
| album_item | `idx_album_id` | NORMAL | 相册内素材查询 |
| album_item | `idx_album_couple` | NORMAL | 相册+空间联合查询 |
| wish | `idx_couple_status` | NORMAL | 按空间+完成状态联合筛选 |
| date_plan | `idx_couple_status` | NORMAL | 按空间+约会状态联合筛选 |
| date_plan | `idx_plan_date` | NORMAL | 即将到来的约会按时间排序 |
| oss_file_record | `uk_oss_key` | UNIQUE | OSS Key 去重 |
| oss_file_record | `idx_is_orphan` | NORMAL | 孤立文件清理扫描 |
| **所有含 couple_id 表** | `idx_couple_id` | NORMAL | 数据隔离查询核心 |

---

## 五、N+1 查询风险与优化策略

> **本项目使用 MyBatis-Plus，非 JPA/Hibernate。N+1 风险来自 Service 层循环中逐条查询子表，而非 ORM 懒加载。**

### 5.1 高风险场景

| 场景 | 风险描述 | 优化方案 |
|------|----------|----------|
| **日记列表 + 配图** | 分页查 `diary` 后，循环每条 `diary.id` 查 `diary_image` | 先收集所有 `diary_id`，用 `IN (id1,id2,…)` 一次查出全部配图，再在内存中分组 |
| **相册列表 + 素材计数** | 分页查 `album` 后，逐相册 `selectCount` 统计素材数 | 用 `GROUP BY album_id` 一次查询得到所有相册的素材计数 |
| **时光轴聚合** | 分别查 diary、album_item、wish、date_plan 多表 | 按 `diary_date`/`taken_at`/`created_at` 统一排序需多表 UNION ALL + 索引优化 |
| **情侣空间 + 成员信息** | 查 `couple_space` 后，循环查 `sys_user` 获取双方信息 | 用 `IN` 一次查出所有空间成员 |

### 5.2 MyBatis-Plus 防 N+1 模式

```java
// ❌ N+1 反模式 — 日记列表 + 配图
Page<Diary> page = diaryMapper.selectPage(page, wrapper);
List<DiaryVO> vos = page.getRecords().stream().map(diary -> {
    List<DiaryImage> images = diaryImageMapper.selectList(
        new LambdaQueryWrapper<DiaryImage>().eq(DiaryImage::getDiaryId, diary.getId())
    );  // 每条日记一次 SQL → N+1!
    return toVO(diary, images);
}).toList();

// ✅ 批量查询模式 — 先收集 ID，再 IN 查询
Page<Diary> page = diaryMapper.selectPage(page, wrapper);
List<Long> diaryIds = page.getRecords().stream().map(Diary::getId).toList();
// 一次查询获取全部配图
List<DiaryImage> allImages = diaryImageMapper.selectList(
    new LambdaQueryWrapper<DiaryImage>().in(DiaryImage::getDiaryId, diaryIds)
);
// 按 diaryId 分组
Map<Long, List<DiaryImage>> imageMap = allImages.stream()
    .collect(Collectors.groupingBy(DiaryImage::getDiaryId));
// 组装 VO
List<DiaryVO> vos = page.getRecords().stream()
    .map(diary -> toVO(diary, imageMap.getOrDefault(diary.getId(), List.of())))
    .toList();
```

```java
// ❌ N+1 反模式 — 相册列表 + 素材计数
albums.forEach(album -> {
    long count = albumItemMapper.selectCount(
        new LambdaQueryWrapper<AlbumItem>().eq(AlbumItem::getAlbumId, album.getId())
    );  // 每个相册一次 COUNT → N+1!
});

// ✅ GROUP BY 一次查询
List<Map<String, Object>> counts = albumItemMapper.selectMaps(
    new QueryWrapper<AlbumItem>()
        .select("album_id, COUNT(*) as cnt")
        .in("album_id", albumIds)
        .groupBy("album_id")
);
```

### 5.3 检测方法

```yaml
# application-dev.yml — 开发环境启用 SQL 日志
mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl

logging:
  level:
    com.sky.meet.mapper: DEBUG
```

> **代码审查规则**: 任何在 `forEach` / `stream().map()` 中调用 `mapper.selectList()` / `mapper.selectCount()` 的代码都应标记为潜在 N+1 风险，需改为批量查询。

---

## 六、完整 DDL

> 见 `server/src/main/resources/db/migration/V1__init_schema.sql`，此文档不再重复粘贴。

---

*本文档与 `V1__init_schema.sql` 保持同步，为数据库设计的唯一真实来源。*
