# 360环评系统 - 部署清单

## 部署前检查

### 1. 环境准备

- [ ] JDK 17已安装
- [ ] Maven 3.6+已安装
- [ ] MySQL 8.0已安装并运行
- [ ] Node.js 16+已安装
- [ ] 生产服务器已准备（推荐配置：4核CPU，8GB内存）

### 2. 数据库配置

- [ ] 创建生产数据库
- [ ] 配置数据库用户权限
- [ ] 执行schema.sql初始化脚本
- [ ] 配置数据库备份策略

```sql
CREATE DATABASE review360 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'review360_user'@'localhost' IDENTIFIED BY 'strong_password';
GRANT ALL PRIVILEGES ON review360.* TO 'review360_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. 应用配置

#### 后端配置 (application.yml)

- [ ] 更新数据库连接信息
- [ ] 配置SMTP邮件服务器
- [ ] 生成强JWT密钥（至少256位）
- [ ] 设置正确的应用基础URL
- [ ] 配置日志级别和路径
- [ ] 禁用SQL日志（show-sql: false）
- [ ] 设置ddl-auto为validate或none

```yaml
spring:
  datasource:
    url: jdbc:mysql://production-host:3306/review360
    username: review360_user
    password: ${DB_PASSWORD}
  
  jpa:
    hibernate:
      ddl-auto: validate  # 生产环境使用validate
    show-sql: false       # 生产环境关闭SQL日志
  
  mail:
    host: smtp.company.com
    username: ${MAIL_USERNAME}
    password: ${MAIL_PASSWORD}

jwt:
  secret: ${JWT_SECRET}  # 使用环境变量
  expiration: 1800000

app:
  base-url: https://review.company.com
```

#### 前端配置

- [ ] 更新API代理地址
- [ ] 配置生产环境变量
- [ ] 优化构建配置

### 4. 安全配置

- [ ] 更改所有默认密码
- [ ] 配置HTTPS/SSL证书
- [ ] 设置防火墙规则
- [ ] 配置CORS策略
- [ ] 启用安全头（CSP, HSTS等）
- [ ] 配置速率限制
- [ ] 设置会话超时

### 5. 构建应用

#### 后端构建

```bash
# 清理并构建
mvn clean package -DskipTests

# 生成的JAR文件位于
# target/review-system-0.0.1-SNAPSHOT.jar
```

#### 前端构建

```bash
cd frontend
npm run build

# 生成的静态文件位于
# frontend/dist/
```

### 6. 部署方式

#### 选项A：独立JAR部署

```bash
# 使用systemd服务
sudo cp review-system.service /etc/systemd/system/
sudo systemctl enable review-system
sudo systemctl start review-system
```

#### 选项B：Docker部署

```bash
# 构建Docker镜像
docker build -t review360:latest .

# 运行容器
docker-compose up -d
```

#### 选项C：传统应用服务器

- 部署到Tomcat/Jetty
- 配置应用服务器
- 设置JVM参数

### 7. 前端部署

#### 选项A：Nginx

```nginx
server {
    listen 80;
    server_name review.company.com;
    
    root /var/www/review360/dist;
    index index.html;
    
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

#### 选项B：CDN

- 上传dist文件到CDN
- 配置CDN回源
- 设置缓存策略

### 8. 监控和日志

- [ ] 配置应用日志
- [ ] 设置日志轮转
- [ ] 配置监控告警
- [ ] 设置健康检查端点
- [ ] 配置性能监控

```yaml
# application.yml
logging:
  level:
    root: INFO
    com.review360: INFO
  file:
    name: /var/log/review360/application.log
  pattern:
    file: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
```

### 9. 备份策略

- [ ] 配置数据库自动备份
- [ ] 设置备份保留策略
- [ ] 测试备份恢复流程
- [ ] 配置应用配置文件备份

```bash
# 数据库备份脚本
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
mysqldump -u review360_user -p review360 > /backup/review360_$DATE.sql
```

### 10. 性能优化

- [ ] 配置数据库连接池
- [ ] 启用查询缓存
- [ ] 配置静态资源缓存
- [ ] 启用Gzip压缩
- [ ] 配置CDN加速

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
```

## 部署步骤

### 1. 准备阶段

```bash
# 1. 克隆代码
git clone <repository-url>
cd review-system

# 2. 配置环境变量
export DB_PASSWORD="your_db_password"
export MAIL_USERNAME="your_email"
export MAIL_PASSWORD="your_mail_password"
export JWT_SECRET="your_jwt_secret_min_256_bits"
```

### 2. 构建阶段

```bash
# 1. 构建后端
mvn clean package -DskipTests

# 2. 构建前端
cd frontend
npm install
npm run build
cd ..
```

### 3. 部署阶段

```bash
# 1. 停止旧版本
sudo systemctl stop review-system

# 2. 备份当前版本
cp /opt/review360/review-system.jar /opt/review360/backup/

# 3. 部署新版本
cp target/review-system-0.0.1-SNAPSHOT.jar /opt/review360/review-system.jar
cp -r frontend/dist/* /var/www/review360/

# 4. 启动新版本
sudo systemctl start review-system

# 5. 检查状态
sudo systemctl status review-system
```

### 4. 验证阶段

```bash
# 1. 检查应用是否启动
curl http://localhost:8080/actuator/health

# 2. 检查日志
tail -f /var/log/review360/application.log

# 3. 测试登录功能
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password"}'
```

## 回滚计划

如果部署失败，执行以下步骤回滚：

```bash
# 1. 停止新版本
sudo systemctl stop review-system

# 2. 恢复旧版本
cp /opt/review360/backup/review-system.jar /opt/review360/review-system.jar

# 3. 启动旧版本
sudo systemctl start review-system

# 4. 验证
sudo systemctl status review-system
```

## 生产环境systemd服务配置

创建 `/etc/systemd/system/review-system.service`:

```ini
[Unit]
Description=360 Review System
After=syslog.target network.target mysql.service

[Service]
Type=simple
User=review360
WorkingDirectory=/opt/review360
ExecStart=/usr/bin/java -jar \
  -Xms512m -Xmx2g \
  -Dspring.profiles.active=prod \
  /opt/review360/review-system.jar
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

## 环境变量配置

创建 `/opt/review360/.env`:

```bash
# Database
DB_HOST=localhost
DB_PORT=3306
DB_NAME=review360
DB_USERNAME=review360_user
DB_PASSWORD=your_secure_password

# Mail
MAIL_HOST=smtp.company.com
MAIL_PORT=587
MAIL_USERNAME=noreply@company.com
MAIL_PASSWORD=your_mail_password

# JWT
JWT_SECRET=your_very_long_secret_key_at_least_256_bits_long

# Application
APP_BASE_URL=https://review.company.com
SERVER_PORT=8080
```

## 监控检查点

部署后需要监控的关键指标：

1. **应用健康**
   - 应用启动状态
   - 内存使用率
   - CPU使用率
   - 线程数

2. **数据库**
   - 连接池状态
   - 查询性能
   - 慢查询日志

3. **业务指标**
   - 登录成功率
   - API响应时间
   - 评估提交成功率
   - 邮件发送成功率

4. **错误监控**
   - 应用异常日志
   - HTTP 5xx错误
   - 数据库连接错误

## 安全加固

### 1. 应用层

- 启用HTTPS
- 配置安全头
- 实施输入验证
- 防止SQL注入
- 防止XSS攻击

### 2. 网络层

- 配置防火墙
- 限制数据库访问
- 使用VPN或专用网络
- 配置DDoS防护

### 3. 数据层

- 加密敏感数据
- 定期备份
- 访问控制
- 审计日志

## 故障排除

### 应用无法启动

1. 检查日志：`tail -f /var/log/review360/application.log`
2. 检查端口占用：`netstat -tulpn | grep 8080`
3. 检查数据库连接：`mysql -u review360_user -p`
4. 检查JVM内存：`jps -lvm`

### 数据库连接失败

1. 检查MySQL服务：`systemctl status mysql`
2. 检查网络连接：`telnet localhost 3306`
3. 验证用户权限：`SHOW GRANTS FOR 'review360_user'@'localhost';`

### 邮件发送失败

1. 检查SMTP配置
2. 验证邮箱密码
3. 检查防火墙规则
4. 查看邮件日志

## 维护计划

### 日常维护

- 检查应用日志
- 监控系统资源
- 检查备份状态

### 周维护

- 分析性能指标
- 检查安全更新
- 清理临时文件

### 月维护

- 数据库优化
- 备份测试恢复
- 安全审计
- 性能调优

## 联系信息

- 技术支持：support@company.com
- 紧急联系：+86-xxx-xxxx-xxxx
- 文档地址：https://docs.company.com/review360
