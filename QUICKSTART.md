# 360环评系统 - 快速启动指南

## 项目状态

✅ **后端**: 编译成功，89个Java文件，0错误  
✅ **前端**: 依赖安装完成，113个npm包  
✅ **核心功能**: 全部10个模块已实现  

## 前置要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+
- npm 7+

## 快速启动

### 1. 数据库配置

创建MySQL数据库：

```sql
CREATE DATABASE review360 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 配置文件

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/review360?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
    username: your_username
    password: your_password
  
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: your-app-password

jwt:
  secret: your-secret-key-change-this-in-production-min-256-bits
```

### 3. 启动后端

```bash
# 编译项目
mvn clean install -DskipTests

# 运行应用
mvn spring-boot:run
```

后端将在 `http://localhost:8080` 启动。

### 4. 启动前端

```bash
cd frontend

# 依赖已安装，直接运行
npm run dev
```

前端将在 `http://localhost:3000` 启动。

## 访问应用

- **前端界面**: http://localhost:3000
- **后端API**: http://localhost:8080/api
- **登录页面**: http://localhost:3000/login

## 创建管理员账户

### 快速方法（使用预生成密码）

执行SQL脚本：

```bash
mysql -u root -p review360 < scripts/create-admin.sql
```

**默认账户信息**：
- 用户名：`admin`
- 密码：`admin123`
- 邮箱：`admin@example.com`

### 自定义密码方法

1. 运行密码加密工具：

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.review360.util.PasswordEncoderUtil"
```

2. 工具会输出加密后的密码和完整的SQL语句
3. 复制SQL语句到MySQL中执行

**详细说明请查看**: `CREATE_ADMIN_GUIDE.md`

## 核心功能

### 管理员功能
- 创建和管理评估周期
- 创建和管理问卷
- 为被评估者添加评估者
- 查看评估完成情况和统计数据

### 被评估者功能
- 查看个人360度反馈报告
- 按关系类型查看聚合结果

### 匿名评估
- 评估者通过邮件链接直接访问
- 无需登录
- 完全匿名

## API端点

### 认证
- `POST /api/auth/login` - 登录
- `POST /api/auth/logout` - 登出

### 管理员 - 评估周期
- `POST /api/admin/cycles` - 创建周期
- `GET /api/admin/cycles` - 获取周期列表
- `PUT /api/admin/cycles/{id}` - 更新周期
- `DELETE /api/admin/cycles/{id}` - 删除周期

### 管理员 - 问卷
- `POST /api/admin/questionnaires` - 创建问卷
- `POST /api/admin/questionnaires/{id}/questions` - 添加问题
- `PUT /api/admin/questions/{id}` - 更新问题

### 管理员 - 评估关系
- `POST /api/admin/reviewees/{revieweeId}/cycles/{cycleId}/reviewers` - 添加评估者
- `GET /api/admin/reviewees/{revieweeId}/cycles/{cycleId}/reviewers` - 获取评估者列表

### 管理员 - 仪表板
- `GET /api/admin/dashboard/{cycleId}` - 获取仪表板数据

### 被评估者
- `GET /api/reviewee/reports/{cycleId}` - 获取个人报告

### 公开接口（匿名）
- `GET /api/public/review/{token}` - 获取评估表单
- `POST /api/public/review/{token}` - 提交评估

## 自动化任务

系统包含以下定时任务：

1. **评估周期状态更新** - 每天午夜运行
   - 自动激活到达开始日期的周期
   - 自动关闭到达结束日期的周期

2. **令牌过期管理** - 每小时运行
   - 使过期的令牌失效
   - 关闭周期时使所有未使用令牌失效

## 匿名性保护

系统通过以下机制确保完全匿名：

1. 评估者通过唯一的一次性令牌访问
2. 系统不存储评估者邮箱或身份信息
3. 结果仅按关系类型分组展示
4. 少于3人的关系类型自动隐藏详细数据

## 故障排除

### 后端编译错误

如果遇到Lombok相关错误：

```bash
mvn clean install -DskipTests
```

### 前端依赖问题

如果需要重新安装依赖：

```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

### 数据库连接失败

检查MySQL服务是否运行：

```bash
# Windows
net start MySQL80

# Linux/Mac
sudo systemctl start mysql
```

### 邮件发送失败

确保配置了正确的SMTP设置和应用专用密码（Gmail需要）。

## 下一步

1. 配置邮件服务器
2. 创建管理员账户
3. 创建第一个评估周期
4. 创建问卷
5. 添加被评估者和评估者
6. 发送评估邮件

## 技术支持

如有问题，请查看：
- `README.md` - 完整文档
- `.kiro/specs/360-review-system/` - 需求和设计文档
- 日志文件 - 查看详细错误信息
