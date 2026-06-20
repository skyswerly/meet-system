# 遇见系统 — 生产环境部署指南

> 适用环境：Alibaba Cloud ECS (CentOS 7 / Ubuntu 22.04) + Nginx + MySQL 8.0 + JDK 21

---

## 一、部署拓扑

```
用户浏览器 (HTTPS)
    │
    ▼
Nginx (端口 443)
    ├── /api/*        ──► Spring Boot (127.0.0.1:8080)
    ├── /             ──► Vue 静态文件 (/opt/meet-system/client/dist)
    └── 静态资源缓存、Gzip 压缩
```

---

## 二、服务器环境准备

### 2.1 安装 JDK 21

```bash
# Ubuntu
sudo apt update && sudo apt install -y openjdk-21-jdk

# CentOS
sudo yum install -y java-21-openjdk-devel

# 验证
java -version
```

### 2.2 安装 MySQL 8.0

```bash
# Ubuntu
sudo apt install -y mysql-server

# 安全配置
sudo mysql_secure_installation

# 创建数据库
mysql -u root -p
```

```sql
CREATE DATABASE meet_system
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

CREATE USER 'meet'@'localhost' IDENTIFIED BY 'your-strong-password';
GRANT ALL PRIVILEGES ON meet_system.* TO 'meet'@'localhost';
FLUSH PRIVILEGES;
```

### 2.3 初始化表结构

```bash
# 将 SQL 文件上传到服务器
scp server/src/main/resources/db/migration/V1__init_schema.sql root@server:/tmp/

# 执行
mysql -u meet -p meet_system < /tmp/V1__init_schema.sql
```

> ⚠️ 修改脚本中的 `CREATE DATABASE meet_system_dev` → 手动创建库后注释掉该行

### 2.4 安装 Nginx

```bash
# Ubuntu
sudo apt install -y nginx

# CentOS
sudo yum install -y nginx

sudo systemctl enable nginx
```

### 2.5 安装 Redis（限流、邀请码缓存）

```bash
sudo apt install -y redis-server
sudo systemctl enable redis

# 设置密码
sudo sed -i 's/# requirepass .*/requirepass your-redis-password/' /etc/redis/redis.conf
sudo systemctl restart redis
```

---

## 三、后端部署

### 3.1 准备生产配置

创建 `server/src/main/resources/application-prod.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/meet_system?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai
    username: meet
    password: ${DB_PASSWORD}
    hikari:
      minimum-idle: 10
      maximum-pool-size: 50

  data:
    redis:
      host: localhost
      port: 6379
      password: ${REDIS_PASSWORD}

  mail:
    host: smtp.qq.com
    port: 587
    username: ${MAIL_USERNAME}
    password: ${MAIL_PASSWORD}

  servlet:
    multipart:
      max-file-size: 100MB
      max-request-size: 100MB

mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.nologging.NoLoggingImpl

aliyun:
  oss:
    endpoint: ${OSS_ENDPOINT}
    access-key-id: ${OSS_ACCESS_KEY_ID}
    access-key-secret: ${OSS_ACCESS_KEY_SECRET}
    bucket-name: ${OSS_BUCKET_NAME}

jwt:
  secret: ${JWT_SECRET}

cors:
  allowed-origins: https://your-domain.com

server:
  port: 8080
```

### 3.2 设置环境变量

```bash
# /etc/environment 或 systemd service 文件

export DB_PASSWORD="your-mysql-password"
export REDIS_PASSWORD="your-redis-password"
export MAIL_USERNAME="your-qq-email@qq.com"
export MAIL_PASSWORD="your-smtp-auth-code"
export OSS_ENDPOINT="oss-cn-beijing.aliyuncs.com"
export OSS_ACCESS_KEY_ID="LTAI5t..."
export OSS_ACCESS_KEY_SECRET="..."
export OSS_BUCKET_NAME="meet-system-prod"
export JWT_SECRET="$(openssl rand -base64 48)"  # 生成强随机密钥
export SPRING_PROFILES_ACTIVE="prod"
```

> ⚠️ **绝不要**将密钥明文写入配置文件！全部使用环境变量。

### 3.3 打包

```bash
cd server
mvn clean package -DskipTests -Pprod
# 产出: target/meet-system-server-1.0.0-SNAPSHOT.jar
```

### 3.4 上传并启动

```bash
# 上传 JAR
scp target/meet-system-server-1.0.0-SNAPSHOT.jar root@server:/opt/meet-system/server/

# 创建 systemd 服务
sudo tee /etc/systemd/system/meet-system.service << 'EOF'
[Unit]
Description=Meet System Server
After=network.target mysql.service redis.service

[Service]
Type=simple
User=meet
WorkingDirectory=/opt/meet-system/server
EnvironmentFile=/opt/meet-system/server/env.conf
ExecStart=/usr/bin/java -jar -Xms512m -Xmx1g -XX:+UseG1GC /opt/meet-system/server/meet-system-server-1.0.0-SNAPSHOT.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

# 创建环境变量文件
sudo tee /opt/meet-system/server/env.conf << 'ENVEOF'
DB_PASSWORD=xxx
REDIS_PASSWORD=xxx
MAIL_USERNAME=xxx
MAIL_PASSWORD=xxx
OSS_ENDPOINT=oss-cn-beijing.aliyuncs.com
OSS_ACCESS_KEY_ID=xxx
OSS_ACCESS_KEY_SECRET=xxx
OSS_BUCKET_NAME=meet-system-prod
JWT_SECRET=xxx
SPRING_PROFILES_ACTIVE=prod
ENVEOF

sudo chmod 600 /opt/meet-system/server/env.conf

# 启动
sudo systemctl daemon-reload
sudo systemctl enable meet-system
sudo systemctl start meet-system

# 查看日志
sudo journalctl -u meet-system -f
```

---

## 四、前端部署

### 4.1 构建

```bash
cd client
npm run build
# 产出: dist/
```

### 4.2 上传静态文件

```bash
scp -r dist/* root@server:/opt/meet-system/client/dist/
```

### 4.3 Nginx 配置

```bash
sudo tee /etc/nginx/sites-available/meet-system << 'EOF'
server {
    listen 80;
    server_name your-domain.com;
    return 301 https://$host$request_uri;
}

server {
    listen 443 ssl http2;
    server_name your-domain.com;

    ssl_certificate     /etc/ssl/certs/your-domain.pem;
    ssl_certificate_key /etc/ssl/private/your-domain.key;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;

    # 前端静态文件
    root /opt/meet-system/client/dist;
    index index.html;

    # Gzip 压缩
    gzip on;
    gzip_types text/css application/javascript application/json image/svg+xml;
    gzip_min_length 1024;

    # API 反向代理
    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        client_max_body_size 100m;
    }

    # SPA 路由兜底
    location / {
        try_files $uri $uri/ /index.html;
    }

    # 静态资源长缓存
    location /assets/ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
}
EOF

sudo ln -s /etc/nginx/sites-available/meet-system /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

---

## 五、HTTPS 证书

### 5.1 使用 Let's Encrypt（免费）

```bash
sudo apt install -y certbot python3-certbot-nginx
sudo certbot --nginx -d your-domain.com
```

### 5.2 使用阿里云 SSL（推荐国内）

1. 阿里云控制台 → SSL 证书 → 免费证书
2. 下载 Nginx 格式证书
3. 上传到 `/etc/ssl/`
4. 配置 Nginx `ssl_certificate` + `ssl_certificate_key`

### 5.3 证书自动续期

```bash
# Let's Encrypt
sudo certbot renew --dry-run
# 添加定时任务
echo "0 3 * * * certbot renew --quiet" | sudo crontab -
```

---

## 六、OSS 配置

### 6.1 创建生产 Bucket

1. 阿里云 OSS 控制台 → 创建 Bucket
   - **名称**: `meet-system-prod`
   - **区域**: 选择离服务器最近的区域
   - **存储类型**: 标准存储
   - **读写权限**: **私有**

2. 配置 CORS 规则（跨域访问）:
```
来源: https://your-domain.com
方法: GET PUT POST
允许 Headers: *
暴露 Headers: ETag
```

### 6.2 配置生命周期规则

```
规则: 删除过期文件
前缀: /
过期天数: 30
```

### 6.3 创建 RAM 子账号

1. RAM 控制台 → 创建用户 → 编程访问
2. 授权策略: `AliyunOSSFullAccess`
3. 获取 AccessKey ID + Secret
4. 填入环境变量 `OSS_ACCESS_KEY_ID` / `OSS_ACCESS_KEY_SECRET`

---

## 七、MySQL 备份

```bash
# 创建备份脚本
sudo tee /opt/meet-system/backup.sh << 'EOF'
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR=/opt/meet-system/backups
mkdir -p $BACKUP_DIR
mysqldump -u meet -p"$DB_PASSWORD" meet_system | gzip > $BACKUP_DIR/meet_system_$DATE.sql.gz
# 保留最近 7 天的备份
find $BACKUP_DIR -name "*.sql.gz" -mtime +7 -delete
EOF

chmod +x /opt/meet-system/backup.sh

# 每天凌晨 2:00 自动备份
echo "0 2 * * * /opt/meet-system/backup.sh" | sudo crontab -
```

---

## 八、上线检查清单

| 步骤 | 检查项 | 命令/方法 |
|------|--------|----------|
| 1 | MySQL 运行 | `systemctl status mysql` |
| 2 | Redis 运行 | `redis-cli -a password ping` |
| 3 | 后端启动 | `systemctl status meet-system` |
| 4 | 后端健康 | `curl http://localhost:8080/api/v1/auth/login` |
| 5 | Nginx 运行 | `systemctl status nginx` |
| 6 | 前端访问 | 浏览器打开域名 |
| 7 | HTTPS 生效 | 浏览器显示 🔒 |
| 8 | 文件上传 | 上传头像测试 OSS 连通 |
| 9 | 邮件发送 | 创建纪念日验证邮件提醒 |
| 10 | 日志无异常 | `journalctl -u meet-system --since "10 min ago"` |

### 9.1 一键验证脚本

```bash
#!/bin/bash
echo "=== MySQL ==="
systemctl is-active mysql

echo "=== Redis ==="
redis-cli -a $REDIS_PASSWORD ping

echo "=== Backend ==="
systemctl is-active meet-system
curl -s -o /dev/null -w "Backend HTTP: %{http_code}\n" http://localhost:8080/api/v1/auth/login -X POST -H "Content-Type: application/json" -d '{}'

echo "=== Nginx ==="
systemctl is-active nginx
curl -s -o /dev/null -w "Frontend HTTP: %{http_code}\n" https://your-domain.com

echo "=== Disk ==="
df -h /opt
echo "=== Memory ==="
free -h
```

---

## 九、目录结构（服务器）

```
/opt/meet-system/
├── server/
│   ├── meet-system-server-1.0.0-SNAPSHOT.jar
│   └── env.conf                    # 环境变量（600 权限）
├── client/
│   └── dist/                       # 前端构建产物
├── backups/                        # 数据库备份
└── backup.sh                       # 备份脚本
```

---

## 十、常用运维命令

```bash
# 查看后端日志
sudo journalctl -u meet-system -f

# 重启后端
sudo systemctl restart meet-system

# 重载 Nginx
sudo systemctl reload nginx

# 查看端口占用
sudo netstat -tlnp | grep -E "80|443|8080"

# 更新前端（构建 + 上传）
cd client && npm run build
rsync -avz dist/ root@server:/opt/meet-system/client/dist/
```
