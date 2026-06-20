# Vue + Spring Boot 前后端联调 Skill

> 基于「遇见系统」项目实战总结。覆盖联调环境、接口验证、常见 Bug 诊断、配置检查。

---

## 一、联调环境搭建

### 1.1 前置条件检查清单

```bash
# Java
java -version        # JDK 17+

# MySQL
mysql -u root -p -e "SELECT VERSION()"   # 8.0+

# Redis (可选)
redis-cli ping       # PONG

# Node.js
node -v              # 18+

# 端口占用检查
netstat -ano | grep -E ":8080|:5173"
```

### 1.2 启动顺序

```bash
# 1. 后端
cd server
mvn spring-boot:run -Dspring-boot.run.profiles=dev
# 等待 Started MeetApplication in X seconds

# 2. 前端
cd client
npm run dev
# VITE ready in X ms → http://localhost:5173
```

### 1.3 快速验证后端存活

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456","nickname":"Test"}'
# 预期: {"code":200,"message":"success",...}
```

---

## 二、后端接口验证方法

### 2.1 完整业务流程测试

```bash
# 1. 注册
curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"u1","password":"123456","nickname":"U1","email":"u1@test.com"}'

# 2. 登录 — 提取 Token
LOGIN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"u1@test.com","password":"123456"}')
TOKEN=$(echo "$LOGIN" | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)

# 3. 创建情侣空间
curl -s -X POST http://localhost:8080/api/v1/couples \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"name":"Space","loveDate":"2026-01-01","roleInCouple":1}'

# 4. 重新登录获取更新后的 Token
LOGIN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"u1@test.com","password":"123456"}')
TOKEN=$(echo "$LOGIN" | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)

# 5. 验证业务接口
curl -s http://localhost:8080/api/v1/anniversaries \
  -H "Authorization: Bearer $TOKEN" | grep -o '"code":[0-9]*'
```

### 2.2 通过 Vite 代理测试

```bash
# 直接走前端代理，模拟浏览器环境
curl -s -X POST http://localhost:5173/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"u1@test.com","password":"123456"}'
```

### 2.3 全面冒烟测试

```bash
for ep in "/profile" "/couples/me" "/anniversaries" "/wishes" \
          "/date-plans" "/timeline" "/diaries?page=1&size=5" "/albums?page=1&size=5"; do
  code=$(curl -s -o /dev/null -w "%{http_code}" "http://localhost:8080/api/v1${ep}" \
    -H "Authorization: Bearer $TOKEN")
  echo "[$code] $ep"
done
```

---

## 三、前后端 Bug 诊断手册

### 3.1 「服务器异常，请稍后重试」(500)

**排查顺序**：

```bash
# Step 1: 用 curl 排除前端干扰
curl -s -X POST http://localhost:8080/api/v1/... -H "..." -d '{...}'

# Step 2: 如果 curl 也 500 → 看后端日志
grep -A 5 "ERROR" [backend-output-file]
```

**常见后端 500 原因**：

| 错误 | 原因 | 修复 |
|------|------|------|
| `Unsupported character encoding 'utf8mb4'` | JDBC URL 使用了 MySQL 内部编码名 | `characterEncoding=utf8mb4` → `UTF-8` |
| `Invalid UTF-8 start byte` | curl 在 Git Bash 中发送中文 JSON 乱码 | 用纯 ASCII 英文测试或 `--data-binary` |
| `JSON parse error: ... LocalDateTime` | 日期格式错误，空格分隔而非 `T` | 前端 `replace(' ', 'T')` |
| `No static resource api/v1/xxx` | URL 路径拼写错误或 Controller 未注册 | 检查 `@RequestMapping` 路径 |
| `Unknown column 'couple_id'` | DataScopeInterceptor 给无此列的表加了过滤 | 跳过表名单添加该表 |

### 3.2 「xxx不存在」(404)

**Step 1**：curl 直接查后端，确认实体存在
```bash
curl -s http://localhost:8080/api/v1/anniversaries \
  -H "Authorization: Bearer $TOKEN"
```

**Step 2**：检查 ID 精度
```bash
# 如果后端返回的 ID > 9007199254740991（JS MAX_SAFE_INTEGER）
# 前端 JavaScript 会丢失精度！
# 修复：全局 Jackson Long → String 序列化
```
```java
@Bean
public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
    return builder -> builder.serializerByType(Long.class, ToStringSerializer.instance);
}
```

**Step 3**：检查 DataScopeInterceptor
```java
// 确认 `couple_id` 过滤条件是否匹配
// 如果用户 Token 中的 coupleId ≠ 实体的 couple_id → 查不到
```

### 3.3 「请先绑定情侣空间」(403)

**原因**：JWT Token 中 `bindStatus=0`，但已创建空间后没有刷新 Token。

**修复**：创建空间后前端自动调用 refresh 接口重新签发 Token。
```js
// stores/couple.js — createSpace 后
const authStore = useAuthStore()
await authStore.refreshAccessAndUserInfo()
```

```java
// AuthServiceImpl.refreshAccessToken() — 从 DB 读最新状态
SysUser user = sysUserMapper.selectById(context.getUserId());
return jwtTokenProvider.generateAccessToken(
    user.getId(), ..., user.getCoupleId(), ..., user.getBindStatus());
```

### 3.4 图片上传成功但不显示

**诊断步骤**：

1. **检查 imageUrl 是否为有效 HTTP URL**
```bash
curl -s http://localhost:8080/api/v1/diaries/{id} \
  -H "Authorization: Bearer $TOKEN" | grep -o '"images":\[.*\]'
# 应该是 http://oss-cn-beijing...?Expires=...&Signature=...
```

2. **如果显示 OSS Key（如 `123/DIARY/2026-06/abc.jpg`）** → 后端未调用 `ossUtil.getAccessibleUrl()`
3. **如果前端 `imageKeys` 全为 `undefined`** → `OssUpload` 中字段名不匹配（`result.ossUrl` vs `result.ossKey`）
4. **如果上传失败无报错** → 跨域问题，改用后端中转上传

### 3.5 Token 相关

| 现象 | 原因 | 修复 |
|------|------|------|
| Token 过期后无法刷新 | `/auth/refresh` 不在公开接口列表 | SecurityConfig `.permitAll()` 中添加 |
| 刷新后 bindStatus 仍为 0 | refresh 从旧 Token 取值 | 改为从 DB 重新读取用户 |
| logout 后直接回 login | `window.location.href` 全页刷新 | 正确行为，JWT 无状态 |

---

## 四、配置文件检查清单

### 4.1 application-dev.yml

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/meet_system_dev?...&characterEncoding=UTF-8&...
    username: root
    password: root
  data:
    redis:
      host: localhost
      port: 6379
  mail:
    host: smtp.qq.com
    port: 587
    username: ${MAIL_USERNAME:your@qq.com}
    password: ${MAIL_PASSWORD:授权码}

aliyun:
  oss:
    endpoint: oss-cn-beijing.aliyuncs.com
    access-key-id: ${OSS_ACCESS_KEY_ID}
    access-key-secret: ${OSS_ACCESS_KEY_SECRET}
    bucket-name: meet-system-dev

jwt:
  secret: ${JWT_SECRET:base64-encoded-secret-at-least-32-bytes}
  access-token-expiration: 7200

cors:
  allowed-origins: http://localhost:5173,http://localhost:3000
```

### 4.2 OSS 连通性验证

```bash
# 验证 AccessKey 和 Bucket 权限
# 直接写 Java 测试或使用 OSS SDK 测试
```

### 4.3 SMTP 连通性验证

```bash
echo "QUIT" | openssl s_client -starttls smtp -connect smtp.qq.com:587 2>&1 | head -5
# 看到 CONNECTED + 证书链 = 连通正常
```

---

## 五、MyBatis-Plus 数据隔离陷阱

### DataScopeInterceptor 全局影响

```java
// 对所有 SQL 追加 AND couple_id = ?
// 如果表没有 couple_id 列 → Unknown column 错误

// 跳过名单（同时匹配下划线和驼峰）
private static final Set<String> TABLES_WITHOUT_COUPLE_ID = Set.of(
    "couple_space", "couplespace",
    "diary_image", "diaryimage"
);
```

### selectById 也会被拦截

```java
// BaseMapper.selectById(id)
// → SELECT * FROM table WHERE id = ? AND couple_id = ?
// 如果实体的 couple_id ≠ Token 中的 coupleId → 返回 null → "不存在"
```

---

## 六、文件上传完整流程

### 后端中转上传（推荐，避跨域）

```
前端 FormData → POST /api/v1/oss/upload → OssUtil.upload() → OSS
                                           ↓
                                    ossService.confirmUpload()
                                           ↓
                                    oss_file_record 写入 DB
                                           ↓
                                    返回 {ossKey, url}
```

```js
// utils/upload.js
export async function uploadFileToOss(file, fileType, onProgress) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('fileType', fileType)

  const xhr = new XMLHttpRequest()
  xhr.open('POST', '/api/v1/oss/upload')
  xhr.setRequestHeader('Authorization', `Bearer ${token}`)

  // 进度回调
  xhr.upload.addEventListener('progress', (e) => {
    if (e.lengthComputable) onProgress(Math.round(e.loaded / e.total * 100))
  })

  xhr.send(formData)
  // ... 返回 {ossKey, url}
}
```

### OSS Key → 可访问 URL 转换

```java
// OssUtil.getAccessibleUrl()
public String getAccessibleUrl(String ossKeyOrUrl) {
    if (ossKeyOrUrl == null || ossKeyOrUrl.startsWith("http")) return ossKeyOrUrl;
    return generatePresignedUrl(ossKeyOrUrl, 86400); // 24h
}
```

**所有返回图片 URL 的服务层都必须调用此方法**。

---

## 七、后端构造模式速查

### Controller 模板

```java
@RestController
@RequestMapping("/api/v1/xxx")
@RequiredArgsConstructor
@RequireBinding  // 类级绑定校验
public class XxxController {
    private final XxxService xxxService;

    @GetMapping
    public Result<List<XxxVO>> list() {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(xxxService.listByCouple(coupleId));
    }

    @PostMapping
    public Result<XxxVO> create(@Valid @RequestBody XxxSaveDTO dto) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        Long userId = SecurityContextHolder.getUserId();
        return Result.ok(xxxService.create(coupleId, userId, dto));
    }

    @PutMapping("/{id}")
    public Result<XxxVO> update(@PathVariable Long id, @Valid @RequestBody XxxSaveDTO dto) {
        dto.setId(id);
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(xxxService.update(coupleId, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        xxxService.delete(coupleId, id);
        return Result.ok();
    }
}
```

### Service 模板

```java
@Service
@RequiredArgsConstructor
public class XxxServiceImpl implements XxxService {
    private final XxxMapper xxxMapper;
    private final OssUtil ossUtil;  // 涉及图片时注入

    public XxxVO create(Long coupleId, Long userId, XxxSaveDTO dto) {
        Xxx entity = new Xxx();
        entity.setCoupleId(coupleId);
        entity.setCreatedBy(userId);
        // ... copy dto fields
        xxxMapper.insert(entity);
        return toVO(entity);
    }

    public XxxVO update(Long coupleId, XxxSaveDTO dto) {
        Xxx entity = xxxMapper.selectById(dto.getId());
        if (entity == null || !entity.getCoupleId().equals(coupleId))
            throw BusinessException.notFound("资源");
        // ... copy dto fields
        xxxMapper.updateById(entity);
        return toVO(entity);
    }
}
```

### DTO + VO 模式

```java
// DTO — 接收前端请求
@Data
public class XxxSaveDTO {
    private Long id;
    @NotBlank private String title;
    @NotNull private LocalDate date;
    private String notes;
}

// VO — 返回给前端
@Data @Builder
public class XxxVO {
    private String id;     // 前端 JSON 中为字符串（Jackson 全局 Long→String）
    private String title;
    private String date;
    private String notes;
}
```

---

## 八、Spring Security + JWT 关键配置

```java
// SecurityConfig
.requestMatchers("/api/v1/auth/login",
                 "/api/v1/auth/register",
                 "/api/v1/auth/refresh").permitAll()  // ← refresh 必须公开！
.anyRequest().authenticated()
```

**`/auth/refresh` 必须是公开接口**，否则 Token 过期后无法刷新。

---

## 九、环境变量注入

```bash
# 敏感配置通过环境变量，不写入配置文件
export OSS_ACCESS_KEY_ID=LTAI5t...
export OSS_ACCESS_KEY_SECRET=...
export JWT_SECRET=...
export DB_PASSWORD=...
export MAIL_PASSWORD=...
```
