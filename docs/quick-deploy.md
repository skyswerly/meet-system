# 遇见系统 — 简易快速上线流程

> 目标：不购买 ECS 服务器，最快 10 分钟让其他人通过公网访问。

---

## 方案一：ngrok 隧道（最快速，适合演示/测试）

无需服务器、无需域名、无需备案。把本地服务暴露到公网。

### 1. 启动本地服务

```bash
# 终端 1 — 启动后端（确保 MySQL/Redis 已运行）
cd server
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 终端 2 — 启动前端
cd client
npm run dev
```

### 2. 安装 ngrok

1. 访问 https://ngrok.com 注册免费账号
2. 下载 ngrok 客户端
3. 获取 authtoken → 配置

```bash
ngrok config add-authtoken YOUR_TOKEN
```

### 3. 暴露服务

```bash
# 暴露前端 (Vite 端口 5173)
ngrok http 5173

# 输出示例:
# Forwarding  https://abc123.ngrok-free.app -> http://localhost:5173
```

### 4. 修改后端 CORS

临时在 `application-dev.yml` 中添加 ngrok 域名：

```yaml
cors:
  allowed-origins: http://localhost:5173,https://abc123.ngrok-free.app
```

### 5. 分享链接

将 `https://abc123.ngrok-free.app` 发给任何人即可访问。

> ⚠️ ngrok 免费版每次重启 URL 会变，适合临时演示。

---

## 方案二：Railway / Render 一键部署（免费额度）

无需手动管理服务器，连接 GitHub 自动部署。

### 后端 — Railway

1. 访问 https://railway.app → 用 GitHub 登录
2. New Project → Deploy from GitHub Repo
3. 选择 `meet-system` 仓库
4. Root Directory 设为 `server`
5. 添加环境变量：
   ```
   DB_HOST=xxx (Railway 提供的 MySQL 地址或自建)
   DB_PORT=3306
   DB_NAME=meet_system
   DB_USERNAME=xxx
   DB_PASSWORD=xxx
   JWT_SECRET=xxx
   SPRING_PROFILES_ACTIVE=prod
   ```
6. Deploy → 自动构建运行

### 前端 — Vercel

1. 访问 https://vercel.com → 用 GitHub 登录
2. Import Project → 选择 `meet-system` 仓库
3. Root Directory 设为 `client`
4. Framework Preset: `Vite`
5. 环境变量：
   ```
   VITE_API_BASE_URL=https://your-backend.railway.app/api/v1
   ```
6. Deploy → 自动构建

> 需修改前端 `request.js` 中 `baseURL` 为环境变量：
> ```js
> baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1'
> ```

---

## 方案三：一台轻量云服务器（最稳定）

使用阿里云 / 腾讯云轻量应用服务器（约 50 元/月，2C2G）。

### 1. 购买服务器

- 阿里云轻量应用服务器 → 2C2G / Ubuntu 22.04
- 获取公网 IP，如 `47.96.x.x`
- 防火墙开放端口：`22`, `80`, `443`, `8080`(可选)

### 2. 连上服务器

```bash
ssh root@47.96.x.x
```

### 3. 一键安装环境

```bash
# JDK 21
apt update && apt install -y openjdk-21-jdk

# MySQL 8.0
apt install -y mysql-server
# 安全配置 + 创建库
mysql -u root <<SQL
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'YourPassword123!';
CREATE DATABASE meet_system DEFAULT CHARACTER SET utf8mb4;
SQL

# Redis
apt install -y redis-server

# Nginx
apt install -y nginx
```

### 4. 本地数据库初始化

```bash
# 在本地导出开发环境数据库
mysqldump -u root -proot meet_system_dev > /tmp/meet_data.sql

# 上传到服务器
scp /tmp/meet_data.sql root@47.96.x.x:/tmp/
scp server/src/main/resources/db/migration/V1__init_schema.sql root@47.96.x.x:/tmp/

# 在服务器上执行（先建表，再导数据）
ssh root@47.96.x.x
mysql -u root -p meet_system < /tmp/V1__init_schema.sql
mysql -u root -p meet_system < /tmp/meet_data.sql
```

### 5. 构建 + 上传

```bash
# 本地构建后端
cd server
mvn clean package -DskipTests

# 上传
scp target/meet-system-server-1.0.0-SNAPSHOT.jar root@47.96.x.x:/opt/meet-system/
scp server/src/main/resources/application-dev.yml root@47.96.x.x:/opt/meet-system/application.yml

# 本地构建前端
cd client && npm run build
scp -r dist/* root@47.96.x.x:/var/www/meet-system/
```

### 6. 在服务器上启动后端

```bash
ssh root@47.96.x.x

# 创建环境变量
cat > /opt/meet-system/env.sh << 'EOF'
export DB_PASSWORD=YourPassword123!
export JWT_SECRET=$(openssl rand -base64 48)
export SPRING_PROFILES_ACTIVE=prod
EOF

source /opt/meet-system/env.sh

# 启动（先用 nohup 快速测试）
nohup java -jar /opt/meet-system/meet-system-server-1.0.0-SNAPSHOT.jar \
  --spring.config.location=/opt/meet-system/application.yml \
  > /opt/meet-system/app.log 2>&1 &

# 验证
curl http://localhost:8080/api/v1/auth/login -X POST \
  -H "Content-Type: application/json" -d '{}'
```

### 7. 配置 Nginx

```bash
cat > /etc/nginx/sites-available/meet << 'EOF'
server {
    listen 80;
    server_name 47.96.x.x;  # 暂时用 IP，后续换域名

    root /var/www/meet-system;
    index index.html;

    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        client_max_body_size 100m;
    }

    location / {
        try_files $uri $uri/ /index.html;
    }
}
EOF

ln -s /etc/nginx/sites-available/meet /etc/nginx/sites-enabled/
rm -f /etc/nginx/sites-enabled/default
nginx -t && systemctl reload nginx
```

### 8. 访问

浏览器打开 `http://47.96.x.x` → 注册登录 → 完成！

---

## 方案对比

| 方案 | 速度 | 费用 | 稳定性 | 适用 |
|------|------|------|--------|------|
| ngrok | ⚡ 5 分钟 | 免费 | ⭐ 低 | 临时演示 |
| Railway+Vercel | ⚡ 20 分钟 | 免费额度 | ⭐⭐ 中 | 小规模测试 |
| 轻量服务器 | 🔧 60 分钟 | ~50 元/月 | ⭐⭐⭐ 高 | 正式上线 |

---

## 推荐路径

```
1. 先用 ngrok 快速演示 → 确认功能 OK
2. 购买轻量服务器 → 正式部署
3. 后续绑定域名 + HTTPS + 自动化部署
```
