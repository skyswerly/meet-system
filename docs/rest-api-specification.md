# 遇见系统 — REST API 规范

> **版本**: 1.0.0 | **日期**: 2026-06-19 | **Base URL**: `/api/v1`

---

## 一、API 设计规范 (RESTful 约定)

### 1.1 URL 命名规则

| 规则 | 示例 | 说明 |
|------|------|------|
| 资源名用复数名词 | `/diaries` | 不是 `/diary`、`/getDiary` |
| 层级关系用路径嵌套 | `/albums/{id}/items` | 表达"相册下的素材" |
| 动作用 HTTP 方法表达 | `DELETE /diaries/{id}` | 不是 `/diaries/{id}/delete` |
| 非 CRUD 操作用动词后缀 | `POST /auth/login`、`POST /oss/sts-token` | 登录、获取凭证等动作使用 POST + 动词路径，不在 GET 中触发副作用 |
| 版本号在路径中 | `/api/v1/users` | 为未来 breaking changes 预留 |

### 1.2 HTTP 方法语义

| 方法 | 语义 | 幂等性 | 安全 |
|------|------|--------|------|
| `GET` | 读取资源 | ✅ 幂等 | ✅ 安全 |
| `POST` | 创建资源 | ❌ 非幂等 | ❌ |
| `PUT` | 完整更新资源 | ✅ 幂等 | ❌ |
| `PATCH` | 部分更新资源 | ❌ 非幂等 | ❌ |
| `DELETE` | 删除资源 | ✅ 幂等 | ❌ |

### 1.3 状态码使用规范

| 状态码 | 场景 |
|--------|------|
| `200 OK` | GET / PUT / PATCH 成功 |
| `201 Created` | POST 创建资源成功 (可选，本项目统一 200 + Result 包装) |
| `204 No Content` | DELETE 成功 (可选，本项目统一 Result.ok()) |
| `400 Bad Request` | 参数校验失败 |
| `401 Unauthorized` | 未登录 / Token 过期 / 凭证无效 |
| `403 Forbidden` | 已认证但无权访问 (未绑定情侣空间 / 越权访问他人私密内容) |
| `404 Not Found` | 资源不存在 / 邀请码无效 |
| `409 Conflict` | 资源冲突 (用户名已存在 / 空间已满员 / 用户已绑定) |
| `410 Gone` | 资源已过期 (邀请码过期 / Token 已失效) |
| `413 Payload Too Large` | 上传文件超限 |
| `422 Unprocessable Entity` | 语义错误 — 参数格式正确但不满足业务规则 |
| `429 Too Many Requests` | 触发限流 |
| `500 Internal Server Error` | 服务器内部异常 |

> **通用规则**: 所有 `PUT /{id}`、`PATCH /{id}`、`DELETE /{id}` 端点，当 `{id}` 对应的资源不存在时，统一返回 `404 Not Found`。

### 1.4 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

```json
{
  "code": 400,
  "message": "用户名已被占用",
  "data": null
}
```

分页响应:

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [ ... ],
    "total": 128,
    "page": 1,
    "size": 10,
    "pages": 13,
    "hasNext": true
  }
}
```

### 1.5 认证方式

```
Authorization: Bearer <access_token>
```

- **Access Token**: 2 小时有效期，存储在请求头中
- **Refresh Token**: 7 天有效期，用于刷新 Access Token
- 所有非公开接口均需携带（除 `/auth/login`、`/auth/register`）

---

## 二、完整 API 端点列表

---

### 2.1 认证模块 — `/api/v1/auth`

#### `POST /api/v1/auth/register`

**说明**: 用户注册（公开接口，每分钟同 IP 限流 3 次）

**Request Body**:
```json
{
  "username": "xiaoming",                // 必填, 2-50位字母/数字/下划线
  "password": "abc123456",               // 必填, 6-100位
  "nickname": "小明",                    // 必填, 最长50位
  "email": "xiaoming@example.com"        // 可选, 邮箱格式
}
```

**Response** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1748000000001,
    "username": "xiaoming",
    "nickname": "小明",
    "avatarUrl": null,
    "gender": 0,
    "bindStatus": 0,
    "coupleId": null,
    "roleInCouple": null,
    "email": "xiaoming@example.com"
  }
}
```

**错误码**: `400` 用户名已被占用 → `409` | 参数校验失败 → `400` | 触发限流 → `429`

---

#### `POST /api/v1/auth/login`

**说明**: 用户登录（公开接口）

**Request Body**:
```json
{
  "username": "xiaoming",
  "password": "abc123456"
}
```

**Response** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
    "expiresIn": 7200,
    "userInfo": {
      "userId": 1748000000001,
      "username": "xiaoming",
      "nickname": "小明",
      "avatarUrl": null,
      "gender": 0,
      "bindStatus": 0,
      "coupleId": null,
      "roleInCouple": null,
      "email": "xiaoming@example.com"
    }
  }
}
```

**错误码**: `401` 用户名或密码错误

---

#### `POST /api/v1/auth/bind`

**说明**: 通过邀请码绑定情侣空间（需登录但无需已绑定）

**Headers**: `Authorization: Bearer <token>`

**Request Body**:
```json
{
  "inviteCode": "A1B2C3D4",              // 必填, 8位邀请码
  "roleInCouple": 2                       // 必填, 1-男生 2-女生
}
```

**Response** (200): `{ "code": 200, "message": "success", "data": null }`

**错误码**: `400` 邀请码格式错误 | `404` 邀请码对应的空间不存在 | `409` 用户已绑定 / 空间已满员 | `410` 邀请码已过期

---

#### `GET /api/v1/auth/me`

**说明**: 获取当前登录用户信息

**Response** (200): 同 `UserInfoVO`

---

#### `POST /api/v1/auth/refresh`

**说明**: 刷新 Access Token

**Request Body**:
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

**Response** (200): 同登录响应格式（不含 userInfo）

#### `POST /api/v1/auth/logout`

**说明**: 退出登录（将当前 Access Token 加入黑名单，适用于启用 Redis 的场景）

**Headers**: `Authorization: Bearer <token>`

**Response** (200): `{ "code": 200, "message": "已退出登录", "data": null }`

> **注意**: 若未启用 Redis 黑名单，此端点仅做客户端 Token 清除（前端删除 localStorage），后端无需额外逻辑。

---

### 2.2 情侣空间模块 — `/api/v1/couples`

#### `POST /api/v1/couples`

**说明**: 创建情侣空间（创建者自动绑定为男生角色）

**RequireAuth**: ✅ | **RequireBinding**: ❌ (未绑定才能创建)

**Request Body**:
```json
{
  "name": "小明&小红的窝",               // 必填, 最长100位
  "loveDate": "2024-06-01",               // 必填, 恋爱起始日
  "slogan": "和你在一起的每一天都值得记录"  // 可选, 最长200位
}
```

**Response** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1748000000100,
    "name": "小明&小红的窝",
    "loveDate": "2024-06-01",
    "loveDays": 749,
    "bgImageUrl": null,
    "themeColor": null,
    "slogan": "和你在一起的每一天都值得记录",
    "inviteCode": "K3M8P2R9",
    "inviteCodeExpire": "2026-06-26"
  }
}
```

---

#### `GET /api/v1/couples/me`

**说明**: 获取当前用户的情侣空间信息

**RequireAuth**: ✅ | **RequireBinding**: ✅

**Response** (200): 同 `CoupleSpaceVO` (含实时恋爱天数)

---

#### `PATCH /api/v1/couples/me`

**说明**: 部分更新情侣空间设置（仅传需要修改的字段）

**RequireAuth**: ✅ | **RequireBinding**: ✅

**Request Body** (全部可选):
```json
{
  "name": "新名字",
  "bgImageUrl": "https://oss.example.com/...",
  "themeColor": "#f0c8d8",
  "slogan": "新标语"
}
```

**Response** (200): `{ "code": 200, "message": "success", "data": null }`

---

#### `POST /api/v1/couples/me/invite-code`

**说明**: 重新生成邀请码（旧码立即失效）

**RequireAuth**: ✅ | **RequireBinding**: ✅

**Response** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "inviteCode": "N7X4W1Q6",
    "expireTime": "2026-06-26 12:00:00",
    "expired": false
  }
}
```

---

### 2.3 纪念日模块 — `/api/v1/anniversaries`

#### `GET /api/v1/anniversaries`

**说明**: 分页查询纪念日列表

**RequireAuth**: ✅ | **RequireBinding**: ✅

**Query Parameters**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `page` | int | 否 | 页码, 默认 1 |
| `size` | int | 否 | 每页条数, 默认 10 |
| `type` | string | 否 | 筛选类型: LOVE_DATE / BIRTHDAY / FESTIVAL / MEET_DATE / CUSTOM |
| `remindEnabled` | int | 否 | 1-仅查开启提醒的 |

**Response** (200): `PageVO<AnniversaryVO>`

---

#### `GET /api/v1/anniversaries/{id}`

**说明**: 获取纪念日详情

**Response** (200): `AnniversaryVO`

---

#### `POST /api/v1/anniversaries`

**说明**: 新增纪念日

**Request Body**:
```json
{
  "title": "第一次见面",                  // 必填
  "date": "2023-12-24",                   // 必填
  "type": "MEET_DATE",                    // LOVE_DATE/BIRTHDAY/FESTIVAL/MEET_DATE/CUSTOM
  "repeatYearly": 1,                      // 0-不重复 1-每年重复
  "remindBeforeDays": 3,                  // 提前3天提醒
  "remindEnabled": 1,                     // 0-关闭 1-开启
  "notes": "在星巴克门口"
}
```

**Response** (200): `AnniversaryVO`

---

#### `PUT /api/v1/anniversaries/{id}`

**说明**: 编辑纪念日（仅创建者可编辑）

**Request Body**: 同 POST

**Response** (200): `AnniversaryVO`

---

#### `DELETE /api/v1/anniversaries/{id}`

**说明**: 删除纪念日（仅创建者可删）

**Response** (200): `{ "code": 200, "message": "success", "data": null }`

---

#### `GET /api/v1/anniversaries/upcoming`

**说明**: 获取即将到来的纪念日（未来 30 天内，最多 5 条）

**Response** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "title": "恋爱纪念日",
      "date": "2026-06-01",
      "type": "LOVE_DATE",
      "daysUntil": 0,
      "daysLabel": "今天 🎉"
    }
  ]
}
```

---

### 2.4 回忆日记模块 — `/api/v1/diaries`

#### `GET /api/v1/diaries`

**说明**: 分页查询日记列表（自动按隐私过滤: 公开 + 本人的私密）

**RequireAuth**: ✅ | **RequireBinding**: ✅

**Query Parameters**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `page` | int | 否 | 页码, 默认 1 |
| `size` | int | 否 | 每页条数, 默认 10 |
| `mood` | string | 否 | 心情筛选: 开心/感动/思念/日常/甜蜜 |
| `year` | int | 否 | 年份筛选 |
| `month` | int | 否 | 月份筛选 |

**Response** (200): `PageVO<DiaryVO>`

---

#### `GET /api/v1/diaries/{id}`

**说明**: 获取日记详情（校验可见性: 私密日记仅创建者可看）

**Response** (200): `DiaryVO` (含日记配图列表)

**错误码**: `403` 无权查看此私密日记 | `404` 日记不存在

---

#### `POST /api/v1/diaries`

**说明**: 新增日记

**Request Body**:
```json
{
  "title": "今天和你去看海",              // 必填
  "content": "<p>海风吹过来的那一刻...</p>", // 富文本 HTML
  "visibility": 1,                       // 0-私密 1-公开
  "mood": "甜蜜",
  "diaryDate": "2026-06-19",
  "imageKeys": [                         // 可选, OSS对象Key列表
    "1001/DIARY/2026-06/abc123.jpg"
  ]
}
```

**Response** (200): `DiaryVO`

---

#### `PUT /api/v1/diaries/{id}`

**说明**: 编辑日记（仅创建者可编辑）

**Request Body**: 同 POST

**Response** (200): `DiaryVO`

---

#### `DELETE /api/v1/diaries/{id}`

**说明**: 删除日记（仅创建者可删，级联删除配图 + OSS 文件标记孤立）

**Response** (200): `{ "code": 200, "message": "success", "data": null }`

---

### 2.5 相册模块 — `/api/v1/albums`

#### `GET /api/v1/albums`

**说明**: 查询相册列表

**RequireAuth**: ✅ | **RequireBinding**: ✅

**Query**: `page` / `size`

**Response** (200): `PageVO<AlbumVO>` (含封面图 + 素材数量)

---

#### `POST /api/v1/albums`

**说明**: 新建相册

**Request Body**:
```json
{
  "name": "2026 海边旅行",                 // 必填
  "description": "我们的第一次旅行",
  "sortOrder": 1
}
```

**Response** (200): `AlbumVO`

---

#### `PUT /api/v1/albums/{id}`

**说明**: 编辑相册信息

**Response** (200): `AlbumVO`

---

#### `DELETE /api/v1/albums/{id}`

**说明**: 删除相册（级联删除所有素材 + OSS 文件标记孤立）

**Response** (200): `{ "code": 200, "message": "success", "data": null }`

---

### 2.6 相册素材模块 — `/api/v1/albums/{albumId}/items`

#### `GET /api/v1/albums/{albumId}/items`

**说明**: 分页查询相册内素材（支持瀑布流无限滚动）

**Query**: `page` / `size` / `type` (1-图片 2-视频)

**Response** (200): `PageVO<AlbumItemVO>`

---

#### `POST /api/v1/albums/{albumId}/items`

**说明**: 新增素材到相册（关联已上传的 OSS 文件）

**Request Body**:
```json
{
  "ossKey": "1001/ALBUM/2026-06/def456.jpg",
  "type": 1,                             // 1-图片 2-视频
  "description": "海边的日落",
  "takenAt": "2026-06-15 18:30:00"
}
```

**Response** (200): `AlbumItemVO`

---

#### `DELETE /api/v1/albums/{albumId}/items/{itemId}`

**说明**: 删除单个素材（标记 OSS 文件为孤立）

**Response** (200): `{ "code": 200, "message": "success", "data": null }`

---

### 2.7 愿望清单模块 — `/api/v1/wishes`

#### `GET /api/v1/wishes`

**说明**: 查询愿望清单

**RequireAuth**: ✅ | **RequireBinding**: ✅

**Query**: `page` / `size` / `status` (0-待完成 1-已完成)

**Response** (200): `PageVO<WishVO>`

---

#### `POST /api/v1/wishes`

**说明**: 添加愿望

**Request Body**:
```json
{
  "title": "一起看极光",
  "description": "去北欧看一次极光"
}
```

**Response** (200): `WishVO`

---

#### `PUT /api/v1/wishes/{id}`

**说明**: 编辑愿望

**Response** (200): `WishVO`

---

#### `DELETE /api/v1/wishes/{id}`

**说明**: 删除愿望

**Response** (200): `{ "code": 200, "message": "success", "data": null }`

---

#### `POST /api/v1/wishes/{id}/complete`

**说明**: 完成愿望打卡

**Request Body**:
```json
{
  "imageKey": "1001/WISH/2026-06/ghi789.jpg",
  "note": "终于实现了！2026年冬天在挪威看到了极光 ✨"
}
```

**Response** (200): `WishVO` (status 变为 1, completedAt 更新)

---

### 2.8 约会规划模块 — `/api/v1/date-plans`

#### `GET /api/v1/date-plans`

**说明**: 查询约会列表

**RequireAuth**: ✅ | **RequireBinding**: ✅

**Query**: `page` / `size` / `status` (0-待进行 1-已完成 2-已取消)

**Response** (200): `PageVO<DatePlanVO>`

---

#### `POST /api/v1/date-plans`

**说明**: 新增约会计划

**Request Body**:
```json
{
  "title": "周末电影之夜",
  "location": "万达影城",
  "planDate": "2026-06-22 19:00:00",
  "budget": 200.00,
  "todoList": ["提前买票", "买爆米花", "接她下班"],
  "notes": "她想看那部新上映的爱情片"
}
```

**Response** (200): `DatePlanVO`

---

#### `PUT /api/v1/date-plans/{id}`

**说明**: 编辑约会

**Response** (200): `DatePlanVO`

---

#### `PATCH /api/v1/date-plans/{id}/status`

**说明**: 变更约会状态

**Request Body**:
```json
{
  "status": 1                            // 0-待进行 1-已完成 2-已取消
}
```

**Response** (200): `DatePlanVO`

---

#### `DELETE /api/v1/date-plans/{id}`

**说明**: 删除约会

**Response** (200): `{ "code": 200, "message": "success", "data": null }`

---

### 2.9 时光轴模块 — `/api/v1/timeline`

#### `GET /api/v1/timeline`

**说明**: 聚合查询时光轴（整合日记、照片、纪念日、愿望完成、约会完成，按时间倒序）

**RequireAuth**: ✅ | **RequireBinding**: ✅

**Query Parameters**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `page` | int | 否 | 页码, 默认 1 |
| `size` | int | 否 | 每页条数, 默认 20 |
| `year` | int | 否 | 年份筛选 |
| `month` | int | 否 | 月份筛选 |
| `types` | string | 否 | 类型筛选, 逗号分隔: diary,photo,anniversary,wish,dateplan |

**Response** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "type": "diary",
        "date": "2026-06-19",
        "title": "今天和你去看海",
        "summary": "海风吹过来的那一刻...",
        "createdBy": 1748000000001,
        "createdByNickname": "小明",
        "relatedId": 1,
        "coverImage": null
      },
      {
        "type": "photo",
        "date": "2026-06-15",
        "title": "海边的日落",
        "coverImage": "https://...",
        "relatedId": 5,
        "albumName": "2026 海边旅行"
      },
      {
        "type": "anniversary",
        "date": "2026-06-01",
        "title": "恋爱 2 周年 🎉",
        "summary": "在一起的第730天"
      }
    ],
    "total": 45,
    "page": 1,
    "size": 20
  }
}
```

---

### 2.10 OSS 文件上传模块 — `/api/v1/oss`

#### `POST /api/v1/oss/sts-token`

**说明**: 获取 STS 临时上传凭证（前端直传 OSS 用）
> ⚠️ **设计要点**: 使用 POST 而非 GET，因为每次调用都会在阿里云 STS 服务端生成新的临时凭证，属于有副作用的操作。

**RequireAuth**: ✅ | **RequireBinding**: ✅

**Request Body**:
```json
{
  "fileType": "DIARY"                    // AVATAR / DIARY / ALBUM / WISH / BG_IMAGE
}
```

**Response** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "accessKeyId": "STS.xxxxxx",
    "accessKeySecret": "xxxxxx",
    "securityToken": "xxxxxx",
    "expiration": "2026-06-19T12:15:00Z",
    "region": "oss-cn-hangzhou",
    "bucket": "meet-system-prod",
    "uploadPath": "1001/DIARY/2026-06/"
  }
}
```

> **后端逻辑**: STS 策略限定上传目录 `{coupleId}/{fileType}/{yyyy-MM}/`，单文件 ≤ 100MB，仅允许 `image/*` `video/*` MIME。

---

#### `POST /api/v1/oss/confirm`

**说明**: 前端 OSS 直传成功后的回调确认（记录到 `oss_file_record`）

**RequireAuth**: ✅ | **RequireBinding**: ✅

**Request Body**:
```json
{
  "ossKey": "1001/DIARY/2026-06/abc123.jpg",
  "fileSize": 2048576,
  "fileType": "DIARY"
}
```

**Response** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "ossUrl": "https://meet-system-prod.oss-cn-hangzhou.aliyuncs.com/1001/DIARY/2026-06/abc123.jpg?sign=..."
  }
}
```

---

#### `GET /api/v1/oss/object-url`

**说明**: 获取 OSS 对象的签名访问 URL（私有 Bucket 必需）

**RequireAuth**: ✅ | **RequireBinding**: ✅

**Query Parameters**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `ossKey` | string | 是 | OSS 对象 Key |
| `expireSeconds` | int | 否 | 签名有效期 (秒), 默认 3600 |

**Response** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "signedUrl": "https://...?Expires=...&OSSAccessKeyId=...&Signature=..."
  }
}
```

---

### 2.11 个人中心模块 — `/api/v1/profile`

#### `GET /api/v1/profile`

**说明**: 获取当前登录用户的个人资料

**RequireAuth**: ✅

**Response** (200): `UserInfoVO`

---

#### `PATCH /api/v1/profile`

**说明**: 部分更新个人资料（仅传需要修改的字段）

**Request Body**:
```json
{
  "nickname": "小明 (已改)",               // 可选
  "avatarUrl": "https://...",             // 可选
  "email": "newemail@example.com"         // 可选
}
```

**Response** (200): `UserInfoVO`

---

#### `PUT /api/v1/profile/password`

**说明**: 修改登录密码

**Request Body**:
```json
{
  "oldPassword": "abc123456",
  "newPassword": "def654321"              // 6-100位
}
```

**Response** (200): `{ "code": 200, "message": "success", "data": null }`

**错误码**: `400` 原密码错误

---

### 2.12 后台管理模块 — `/api/v1/admin` (P2 阶段)

#### `GET /api/v1/admin/stats`

**说明**: 系统统计数据（日记数 / 照片数 / 活跃情侣空间数等）

**Response** (200): 统计指标 JSON

#### `GET /api/v1/admin/export`

**说明**: 导出指定情侣空间的所有回忆数据

**Query**: `coupleId`

**Response** (200): ZIP 文件流

---

### 2.13 邮件验证通知 — `/api/v1/notifications`

#### `GET /api/v1/notifications/email-test`

**说明**: 发送测试邮件（开发调试用，P4 阶段生产环境关闭）

---

## 三、鉴权标记汇总

| API 路径 | 公开 | 需登录 | 需绑定 |
|----------|------|--------|--------|
| `POST /auth/login` | ✅ | — | — |
| `POST /auth/register` | ✅ | — | — |
| `POST /auth/refresh` | ✅ (refreshToken) | — | — |
| `POST /auth/logout` | — | ✅ | ❌ |
| `POST /auth/bind` | — | ✅ | ❌ |
| `GET /auth/me` | — | ✅ | ❌ |
| `POST /couples` | — | ✅ | ❌ |
| `GET /couples/me` | — | ✅ | ✅ |
| 其余 `/couples/*` | — | ✅ | ✅ |
| 全部 `/anniversaries/*` | — | ✅ | ✅ |
| 全部 `/diaries/*` | — | ✅ | ✅ |
| 全部 `/albums/*` | — | ✅ | ✅ |
| 全部 `/wishes/*` | — | ✅ | ✅ |
| 全部 `/date-plans/*` | — | ✅ | ✅ |
| 全部 `/timeline/*` | — | ✅ | ✅ |
| 全部 `/oss/*` | — | ✅ | ✅ |
| `/profile` `GET`/`PATCH` | — | ✅ | ❌ |
| `/profile/password` | — | ✅ | ❌ |
| `/admin/*` | — | ✅ (管理员) | ✅ |

---

## 四、跨模块数据交互约定

### 4.1 情侣空间 ID 传递规则

> **严禁前端在请求参数中传递 `coupleId`。** 后端从 JWT Token 中解析。

```java
// ✅ 后端从 SecurityContext 获取
Long coupleId = SecurityContextHolder.getCoupleId();

// ❌ 禁止从请求体读取
dto.getCoupleId(); // 忽略此字段
```

### 4.2 文件上传流程

```
┌─────────┐    ① POST /oss/sts-token    ┌─────────┐
│ 前端    │ ──────────────────────────► │ 后端    │
│         │ ◄────── STS 凭证 ────────── │         │
│         │                              │         │
│         │    ② 前端直接上传            │         │
│         │ ──────────────────────────► │ OSS     │
│         │ ◄────── 上传成功 ────────── │         │
│         │                              │         │
│         │    ③ POST /oss/confirm      │         │
│         │ ──────────────────────────► │ 后端    │
│         │ ◄────── 记录成功 ────────── │         │
└─────────┘                              └─────────┘
```

---

## 五、API 端点实现进度对照

| 模块 | 端点数 | Phase 1 | Phase 2 | Phase 3 | Phase 4+ |
|------|--------|---------|---------|---------|----------|
| Auth | 6 | ✅ 桩 | ✅ 完整 | — | — |
| Couples | 4 | ✅ 桩 | ✅ 完整 | — | — |
| Anniversaries | 6 | — | ✅ 完整 | — | — |
| Diaries | 5 | — | ✅ 完整 | — | — |
| Albums | 4 | — | ✅ 完整 | — | — |
| AlbumItems | 3 | — | ✅ 完整 | — | — |
| Wishes | 5 | — | — | ✅ | — |
| DatePlans | 5 | — | — | ✅ | — |
| Timeline | 1 | — | — | ✅ | — |
| OSS | 3 | — | ✅ 完整 | — | — |
| Profile | 3 | — | — | — | ✅ |
| Admin | 2 | — | — | — | ✅ |
| **合计** | **47** | | | | |

---

*本文档为 REST API 规范的唯一真实来源，前后端对接以此为准。端点变更时优先更新此文档。*
