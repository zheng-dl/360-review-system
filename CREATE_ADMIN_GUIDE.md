# 创建管理员账户指南

## 方法一：使用预生成的密码（快速方法）

直接执行SQL脚本创建管理员账户：

```bash
mysql -u root -p review360 < scripts/create-admin.sql
```

**默认管理员账户**：
- 用户名：`admin`
- 密码：`admin123`
- 邮箱：`admin@example.com`

**默认被评估者账户**：
- 用户名：`user1`
- 密码：`user123`
- 邮箱：`user1@example.com`

## 方法二：生成自定义密码（推荐用于生产环境）

### 步骤1：运行密码加密工具

```bash
# 编译项目
mvn clean compile

# 运行密码加密工具
mvn exec:java -Dexec.mainClass="com.review360.util.PasswordEncoderUtil"
```

或者直接运行：

```bash
java -cp target/classes:~/.m2/repository/org/springframework/security/spring-security-crypto/6.2.0/spring-security-crypto-6.2.0.jar com.review360.util.PasswordEncoderUtil
```

### 步骤2：修改工具类中的密码

编辑 `src/main/java/com/review360/util/PasswordEncoderUtil.java`：

```java
// 修改这一行为你想要的密码
String rawPassword = "your_secure_password";
```

### 步骤3：重新运行工具

工具会输出：
```
原始密码: your_secure_password
加密后的密码: $2a$10$xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx

将以下SQL插入到数据库中创建管理员账户：
INSERT INTO users (id, username, password_hash, email, role, created_at)
VALUES (
  UUID(),
  'admin',
  '$2a$10$xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx',
  'admin@example.com',
  'ADMIN',
  NOW()
);
```

### 步骤4：执行生成的SQL

复制输出的SQL语句，在MySQL中执行：

```bash
mysql -u root -p review360
```

然后粘贴SQL语句。

## 方法三：使用在线BCrypt工具

1. 访问在线BCrypt生成器：https://bcrypt-generator.com/
2. 输入你的密码
3. 选择 rounds: 10
4. 复制生成的BCrypt哈希值
5. 执行以下SQL（替换password_hash）：

```sql
INSERT INTO users (id, username, password_hash, email, role, created_at)
VALUES (
  UUID(),
  'admin',
  '你的BCrypt哈希值',
  'admin@example.com',
  'ADMIN',
  NOW()
);
```

## 方法四：通过应用程序API创建（需要先有一个管理员）

如果已经有管理员账户，可以创建用户管理API端点。

## 验证账户创建

### 1. 查询数据库

```sql
SELECT id, username, email, role, created_at 
FROM users 
WHERE username = 'admin';
```

### 2. 测试登录

启动应用后，使用curl测试：

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

成功响应示例：
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "admin",
  "role": "ADMIN"
}
```

### 3. 通过前端登录

1. 启动前端：`cd frontend && npm run dev`
2. 访问：http://localhost:3000/login
3. 输入用户名和密码
4. 成功后会跳转到管理员界面

## 密码安全建议

### 开发环境
- 可以使用简单密码如 `admin123`
- 确保不要将开发环境暴露到公网

### 生产环境
- 使用强密码（至少12位，包含大小写字母、数字、特殊字符）
- 定期更换密码
- 不要在代码或配置文件中硬编码密码
- 使用环境变量或密钥管理服务

### 强密码示例
```
Admin@2024!Secure
Review360#Strong$Pass
Eval!System@2024#Pwd
```

## 常见问题

### Q1: 忘记管理员密码怎么办？

重新生成密码并更新数据库：

```sql
UPDATE users 
SET password_hash = '新的BCrypt哈希值'
WHERE username = 'admin';
```

### Q2: 如何创建多个管理员？

重复上述步骤，使用不同的用户名：

```sql
INSERT INTO users (id, username, password_hash, email, role, created_at)
VALUES (
  UUID(),
  'admin2',
  '$2a$10$...',
  'admin2@example.com',
  'ADMIN',
  NOW()
);
```

### Q3: 如何创建被评估者账户？

将 `role` 改为 `'REVIEWEE'`：

```sql
INSERT INTO users (id, username, password_hash, email, role, created_at)
VALUES (
  UUID(),
  'employee1',
  '$2a$10$...',
  'employee1@example.com',
  'REVIEWEE',
  NOW()
);
```

### Q4: BCrypt密码每次生成都不一样？

是的，这是正常的。BCrypt会自动添加随机盐值，所以同一个密码每次加密的结果都不同，但都能正确验证。

### Q5: 如何批量创建用户？

创建一个SQL脚本：

```sql
-- batch-create-users.sql
INSERT INTO users (id, username, password_hash, email, role, created_at) VALUES
(UUID(), 'user1', '$2a$10$...', 'user1@example.com', 'REVIEWEE', NOW()),
(UUID(), 'user2', '$2a$10$...', 'user2@example.com', 'REVIEWEE', NOW()),
(UUID(), 'user3', '$2a$10$...', 'user3@example.com', 'REVIEWEE', NOW());
```

然后执行：
```bash
mysql -u root -p review360 < batch-create-users.sql
```

## 下一步

创建管理员账户后，你可以：

1. 登录系统
2. 创建评估周期
3. 创建问卷
4. 添加被评估者
5. 为被评估者添加评估者
6. 发送评估邮件

详细操作请参考 `QUICKSTART.md` 和 `README.md`。
