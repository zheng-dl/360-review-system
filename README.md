# 360环评系统

一个基于Spring Boot和Vue 3的360度匿名绩效评估系统。

## 功能特性

- ✅ 完全匿名的反馈机制
- ✅ 通过邮件令牌直接访问评估表单，无需登录
- ✅ 评估周期管理
- ✅ 自定义问卷和评估维度
- ✅ 按关系类型（上级、同事、下属、自我）分组的结果聚合
- ✅ 自动激活和关闭评估周期
- ✅ 管理员仪表板和统计数据
- ✅ JWT身份验证和授权
- ✅ 账户锁定机制（3次失败后锁定15分钟）

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2.0
- Spring Security + JWT
- Spring Data JPA
- MySQL 8.0
- Spring Mail
- Lombok

### 前端
- Vue 3.3
- TypeScript
- Vite 4
- Vue Router 4
- Pinia
- Element Plus
- Axios

## 快速开始

### 前置要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 数据库与环境配置

本项目支持使用 `.env` 文件进行环境变量配置（基于 `spring-dotenv`）。

1. **创建配置文件**
   复制项目根目录下的 `.env.example` 为 `.env`：
   ```bash
   cp .env.example .env
   # Windows: copy .env.example .env
   ```

2. **修改配置**
   编辑 `.env` 文件，填入你的真实配置信息：
   ```ini
   # 数据库配置
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=review360
   DB_USERNAME=root
   DB_PASSWORD=your_password
   
   # 邮件配置
   MAIL_HOST=smtp.qq.com
   MAIL_PORT=465
   MAIL_USERNAME=your-email@qq.com
   MAIL_PASSWORD=your-app-password
   
   # JWT 配置
   JWT_SECRET=your-secret-key
   
   # 前端地址
   APP_BASE_URL=http://localhost:3000
   ```
   
   > **注意**: `.env` 文件已被 `.gitignore` 排除，包含敏感信息，请勿提交到版本控制系统。

3. **初始化数据库**
   ```sql
   CREATE DATABASE review360 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
   应用启动时会自动创建表结构 (`ddl-auto: update`)。

### 运行应用

```bash
# 编译项目
mvn clean install

# 运行应用
mvn spring-boot:run
```

应用将在 `http://localhost:8080` 启动。

### 运行前端

```bash
cd frontend
npm install
npm run dev
```

前端应用将在 `http://localhost:3000` 启动。

## API文档

### 认证接口

- `POST /api/auth/login` - 用户登录
- `POST /api/auth/logout` - 用户登出

### 管理员接口

#### 评估周期管理
- `POST /api/admin/cycles` - 创建评估周期
- `PUT /api/admin/cycles/{id}` - 更新评估周期
- `DELETE /api/admin/cycles/{id}` - 删除评估周期
- `GET /api/admin/cycles` - 获取所有评估周期
- `POST /api/admin/cycles/{id}/activate` - 激活评估周期
- `POST /api/admin/cycles/{id}/close` - 关闭评估周期

#### 问卷管理
- `POST /api/admin/questionnaires` - 创建问卷
- `POST /api/admin/questionnaires/{id}/questions` - 添加问题
- `PUT /api/admin/questions/{id}` - 更新问题
- `DELETE /api/admin/questionnaires/{id}` - 删除问卷

#### 评估关系管理
- `POST /api/admin/reviewees/{revieweeId}/cycles/{cycleId}/reviewers` - 添加评估者
- `DELETE /api/admin/tokens/{tokenId}` - 移除评估关系
- `GET /api/admin/reviewees/{revieweeId}/cycles/{cycleId}/reviewers` - 获取评估者列表

#### 仪表板
- `GET /api/admin/dashboard/{cycleId}` - 获取仪表板数据

### 被评估者接口

- `GET /api/reviewee/reports/{cycleId}` - 获取个人评估报告

### 公开接口（匿名访问）

- `GET /api/public/review/{token}` - 获取评估表单
- `POST /api/public/review/{token}` - 提交评估
- `GET /api/public/review/{token}/validate` - 验证令牌

## 核心功能说明

### 匿名性保护

系统通过以下机制确保评估者的完全匿名性：

1. 评估者通过唯一的一次性令牌访问评估表单
2. 系统不存储评估者的邮箱或任何可识别信息
3. 评估结果仅按关系类型分组展示
4. 当某关系类型的评估者少于3人时，该类型的详细数据会被隐藏

### 评估流程

1. 管理员创建评估周期和问卷
2. 管理员为被评估者添加评估者（提供邮箱和关系类型）
3. 系统生成唯一令牌并发送邮件
4. 评估者点击邮件链接直接访问评估表单（无需登录）
5. 评估者填写并提交问卷
6. 系统保存反馈并标记令牌为已使用
7. 评估周期结束后，生成聚合报告

### 自动化任务

- 每天午夜自动激活到达开始日期的评估周期
- 每天午夜自动关闭到达结束日期的评估周期
- 每小时检查并失效过期的令牌
- 评估周期关闭时自动失效所有未使用的令牌

## 项目结构

```
src/main/java/com/review360/
├── config/              # 配置类
├── controller/          # REST控制器
├── dto/                 # 数据传输对象
├── entity/              # JPA实体
├── exception/           # 异常处理
├── repository/          # 数据访问层
├── scheduler/           # 定时任务
├── security/            # 安全配置
├── service/             # 业务逻辑层
│   └── impl/           # 服务实现
└── util/               # 工具类
```

## 开发状态

### 已完成
- ✅ 后端核心功能（全部10个模块）
- ✅ 用户认证和授权（JWT + Spring Security）
- ✅ 评估周期管理（自动激活/关闭）
- ✅ 问卷管理（支持评分、文本、多选题）
- ✅ 评估关系和令牌管理（唯一令牌生成）
- ✅ 邮件服务（SMTP + HTML模板）
- ✅ 匿名评估提交（无需登录）
- ✅ 结果聚合和报告（按关系类型分组）
- ✅ 管理员仪表板（完成率统计）
- ✅ 定时任务（周期状态更新、令牌过期）
- ✅ 前端Vue 3应用（完整UI实现）
- ✅ 全局异常处理
- ✅ 数据验证和业务规则
- ✅ 匿名性保护机制
- ✅ 小样本数据隐藏（<3人）

### 编译状态
- ✅ 后端编译成功（89个Java文件，0错误）
- ✅ 前端依赖安装完成（113个npm包）
- ⚠️ JWT工具类使用了已过时的API（仅警告，不影响功能）

### 待实现
- ⏳ 数据导出功能（CSV/Excel）
- ⏳ 更详细的统计图表
- ⏳ 邮件模板自定义
- ⏳ 单元测试和属性测试
- ⏳ 集成测试

## 许可证

MIT License
