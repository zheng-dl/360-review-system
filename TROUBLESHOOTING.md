# API接口故障排查指南

## 问题：`/api/admin/questionnaires` 接口调用出错

### 快速诊断

运行测试脚本：

```bash
chmod +x test-api.sh
./test-api.sh
```

### 常见错误及解决方案

#### 1. 401 Unauthorized - 未授权

**症状**：
```json
{
  "status": 401,
  "error": "Unauthorized"
}
```

**原因**：
- 没有提供JWT token
- Token已过期（30分钟有效期）
- Token格式错误

**解决方案**：

```bash
# 1. 重新登录获取新token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'

# 2. 使用返回的token调用API
curl -X POST http://localhost:8080/api/admin/questionnaires \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "name": "测试问卷",
    "description": "描述",
    "cycleId": "your-cycle-id"
  }'
```

#### 2. 403 Forbidden - 权限不足

**症状**：
```json
{
  "status": 403,
  "error": "Forbidden"
}
```

**原因**：
- 用户角色不是ADMIN
- JWT中的角色信息不正确

**解决方案**：

检查用户角色：
```sql
SELECT username, role FROM users WHERE username = 'admin';
```

确保role是 `ADMIN`，如果不是：
```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'admin';
```

#### 3. 404 Not Found - 资源未找到

**症状**：
```json
{
  "errorCode": "RESOURCE_001",
  "message": "ReviewCycle not found with id: xxx"
}
```

**原因**：
- 提供的cycleId不存在
- 数据库中没有对应的评估周期

**解决方案**：

先创建评估周期：
```bash
curl -X POST http://localhost:8080/api/admin/cycles \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "name": "2024年度评估",
    "description": "描述",
    "startDate": "2024-01-01",
    "endDate": "2024-12-31"
  }'
```

#### 4. 400 Bad Request - 请求格式错误

**症状**：
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed"
}
```

**原因**：
- 缺少必填字段
- 字段格式不正确
- JSON格式错误

**解决方案**：

确保请求包含所有必填字段：
```json
{
  "name": "问卷名称",        // 必填
  "description": "描述",     // 可选
  "cycleId": "周期ID"        // 必填
}
```

#### 5. 500 Internal Server Error - 服务器内部错误

**症状**：
```json
{
  "status": 500,
  "error": "Internal Server Error"
}
```

**原因**：
- 数据库连接失败
- 代码逻辑错误
- 配置问题

**解决方案**：

1. 检查后端日志：
```bash
# 查看Spring Boot控制台输出
# 或查看日志文件
tail -f logs/application.log
```

2. 检查数据库连接：
```bash
mysql -u root -p review360
```

3. 检查application.yml配置

#### 6. CORS错误

**症状**（浏览器控制台）：
```
Access to XMLHttpRequest at 'http://localhost:8080/api/admin/questionnaires' 
from origin 'http://localhost:3000' has been blocked by CORS policy
```

**原因**：
- CORS配置不正确
- 前端请求头设置错误

**解决方案**：

已在SecurityConfig中配置CORS，确保：
- 前端运行在 http://localhost:3000
- 后端运行在 http://localhost:8080

### 完整的API调用示例

#### 使用curl

```bash
# 1. 登录
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4)

echo "Token: $TOKEN"

# 2. 创建评估周期
CYCLE_ID=$(curl -s -X POST http://localhost:8080/api/admin/cycles \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "2024年度评估",
    "description": "2024年度绩效评估",
    "startDate": "2024-01-01",
    "endDate": "2024-12-31"
  }' | grep -o '"id":"[^"]*' | cut -d'"' -f4)

echo "Cycle ID: $CYCLE_ID"

# 3. 创建问卷
curl -X POST http://localhost:8080/api/admin/questionnaires \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d "{
    \"name\": \"领导力评估\",
    \"description\": \"评估领导力和管理能力\",
    \"cycleId\": \"$CYCLE_ID\"
  }"
```

#### 使用Postman

1. **登录**
   - Method: POST
   - URL: `http://localhost:8080/api/auth/login`
   - Headers: `Content-Type: application/json`
   - Body (raw JSON):
     ```json
     {
       "username": "admin",
       "password": "admin123"
     }
     ```
   - 复制返回的token

2. **创建问卷**
   - Method: POST
   - URL: `http://localhost:8080/api/admin/questionnaires`
   - Headers:
     - `Content-Type: application/json`
     - `Authorization: Bearer YOUR_TOKEN_HERE`
   - Body (raw JSON):
     ```json
     {
       "name": "领导力评估",
       "description": "评估领导力和管理能力",
       "cycleId": "your-cycle-id"
     }
     ```

#### 使用前端（Vue）

确保axios配置正确：

```typescript
// frontend/src/api/axios.ts
import axios from 'axios'

const instance = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器 - 自动添加token
instance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 处理错误
instance.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Token过期，跳转到登录页
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default instance
```

### 检查清单

在调用API前，确保：

- [ ] 后端服务已启动 (`mvn spring-boot:run`)
- [ ] 数据库已创建并运行
- [ ] 管理员账户已创建
- [ ] 已成功登录并获取token
- [ ] Token未过期（30分钟有效期）
- [ ] 请求头包含正确的Authorization
- [ ] 请求体JSON格式正确
- [ ] 所有必填字段都已提供

### 调试技巧

#### 1. 启用详细日志

在 `application.yml` 中：

```yaml
logging:
  level:
    com.review360: DEBUG
    org.springframework.security: DEBUG
    org.springframework.web: DEBUG
```

#### 2. 查看SQL语句

```yaml
spring:
  jpa:
    show-sql: true
    properties:
      hibernate:
        format_sql: true
```

#### 3. 使用浏览器开发者工具

1. 打开浏览器开发者工具（F12）
2. 切换到Network标签
3. 发起请求
4. 查看请求详情：
   - Request Headers（确认Authorization头）
   - Request Payload（确认请求体）
   - Response（查看错误信息）

#### 4. 检查JWT Token

在线解码JWT：https://jwt.io/

粘贴token查看payload，确认：
- `sub`: 用户名
- `role`: 角色（应该是ADMIN）
- `exp`: 过期时间

### 常见配置问题

#### 数据库连接

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/review360?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
    username: root
    password: root  # 修改为你的密码
```

#### JWT配置

```yaml
jwt:
  secret: your-secret-key-change-this-in-production-min-256-bits
  expiration: 1800000  # 30分钟
```

### 获取帮助

如果问题仍未解决：

1. 查看完整的后端日志
2. 检查数据库表结构是否正确
3. 确认所有依赖都已正确安装
4. 尝试重启后端服务

### 相关文档

- `README.md` - 项目概述
- `QUICKSTART.md` - 快速开始指南
- `CREATE_ADMIN_GUIDE.md` - 创建管理员账户
- `DEPLOYMENT.md` - 部署指南
