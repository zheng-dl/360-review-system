# 前端API调用问题 - 已修复

## 问题原因

前端调用 `/api/admin/questionnaires` 接口时出错，原因是：

1. **后端缺少GET接口**：QuestionnaireController没有提供获取所有问卷的GET方法
2. **前端调用路径正确**：前端的 `reviewApi.getQuestionnaires()` 调用 `/admin/questionnaires`，但后端没有对应的处理方法

## 已修复的内容

### 1. 后端Controller（已添加）

在 `QuestionnaireController.java` 中添加了：

```java
@GetMapping
public ResponseEntity<List<QuestionnaireResponse>> getAllQuestionnaires() {
    List<QuestionnaireResponse> questionnaires = questionnaireService.getAllQuestionnaires();
    return ResponseEntity.ok(questionnaires);
}
```

### 2. Service接口（已添加）

在 `QuestionnaireService.java` 中添加了：

```java
List<QuestionnaireResponse> getAllQuestionnaires();
```

### 3. Service实现（已添加）

在 `QuestionnaireServiceImpl.java` 中添加了：

```java
@Override
@Transactional(readOnly = true)
public List<QuestionnaireResponse> getAllQuestionnaires() {
    return questionnaireRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
}
```

## 验证修复

### 方法1：使用调试工具（推荐）

1. 在浏览器中打开：`frontend/debug-api.html`
2. 按照页面提示操作：
   - 登录
   - 创建评估周期
   - 创建问卷
   - 获取问卷列表
3. 或者直接点击"运行完整测试"按钮

### 方法2：使用curl测试

```bash
# 1. 登录
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4)

# 2. 获取问卷列表
curl -X GET http://localhost:8080/api/admin/questionnaires \
  -H "Authorization: Bearer $TOKEN"
```

### 方法3：重启服务并测试前端

```bash
# 1. 重启后端（如果正在运行）
# Ctrl+C 停止，然后：
mvn spring-boot:run

# 2. 在另一个终端，启动前端
cd frontend
npm run dev

# 3. 访问 http://localhost:3000
# 4. 登录后进入问卷管理页面
```

## 完整的API端点列表

### 问卷管理

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/admin/questionnaires` | 获取所有问卷 | ADMIN |
| POST | `/api/admin/questionnaires` | 创建问卷 | ADMIN |
| GET | `/api/admin/questionnaires/{id}` | 获取单个问卷 | ADMIN |
| DELETE | `/api/admin/questionnaires/{id}` | 删除问卷 | ADMIN |
| GET | `/api/admin/questionnaires/cycle/{cycleId}` | 获取指定周期的问卷 | ADMIN |
| POST | `/api/admin/questionnaires/{id}/questions` | 添加问题 | ADMIN |
| PUT | `/api/admin/questions/{id}` | 更新问题 | ADMIN |

### 评估周期

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/admin/cycles` | 获取所有周期 | ADMIN |
| POST | `/api/admin/cycles` | 创建周期 | ADMIN |
| GET | `/api/admin/cycles/{id}` | 获取单个周期 | ADMIN |
| PUT | `/api/admin/cycles/{id}` | 更新周期 | ADMIN |
| DELETE | `/api/admin/cycles/{id}` | 删除周期 | ADMIN |
| POST | `/api/admin/cycles/{id}/activate` | 激活周期 | ADMIN |
| POST | `/api/admin/cycles/{id}/close` | 关闭周期 | ADMIN |

## 常见问题

### Q1: 前端仍然报错？

**检查清单**：
- [ ] 后端服务已重启
- [ ] 前端已刷新页面（Ctrl+F5 强制刷新）
- [ ] Token未过期（30分钟有效期）
- [ ] 浏览器控制台查看具体错误信息

### Q2: 401 Unauthorized错误？

**解决方案**：
```javascript
// 检查localStorage中的token
console.log(localStorage.getItem('token'))

// 如果没有或已过期，重新登录
localStorage.removeItem('token')
// 然后刷新页面，重新登录
```

### Q3: 403 Forbidden错误？

**解决方案**：
```sql
-- 检查用户角色
SELECT username, role FROM users WHERE username = 'admin';

-- 如果不是ADMIN，更新为ADMIN
UPDATE users SET role = 'ADMIN' WHERE username = 'admin';
```

### Q4: 404 Not Found错误？

**可能原因**：
- 后端服务未启动
- 端口不是8080
- 路径拼写错误

**解决方案**：
```bash
# 检查后端是否运行
curl http://localhost:8080/api/auth/login

# 检查端口
netstat -ano | findstr :8080
```

### Q5: CORS错误？

**已配置CORS**，如果仍有问题：

1. 确认前端运行在 `http://localhost:3000`
2. 确认后端运行在 `http://localhost:8080`
3. 检查 `SecurityConfig.java` 中的CORS配置

## 测试步骤

### 完整测试流程

1. **启动后端**
   ```bash
   mvn spring-boot:run
   ```

2. **启动前端**
   ```bash
   cd frontend
   npm run dev
   ```

3. **创建管理员账户**（如果还没有）
   ```bash
   mysql -u root -p review360 < scripts/create-admin.sql
   ```

4. **登录系统**
   - 访问 http://localhost:3000/login
   - 用户名：`admin`
   - 密码：`admin123`

5. **测试问卷管理**
   - 点击左侧菜单"问卷管理"
   - 点击"创建问卷"按钮
   - 填写表单并提交
   - 查看问卷列表

## 调试技巧

### 浏览器开发者工具

1. 打开开发者工具（F12）
2. 切换到 Network 标签
3. 发起请求
4. 查看请求详情：
   - **Request URL**: 确认请求地址
   - **Request Headers**: 确认Authorization头
   - **Response**: 查看响应内容

### 后端日志

查看Spring Boot控制台输出，关注：
- SQL语句（如果启用了show-sql）
- 异常堆栈
- 自定义日志

### 前端控制台

```javascript
// 在浏览器控制台执行
// 查看当前token
console.log('Token:', localStorage.getItem('token'))

// 查看用户信息
console.log('User:', localStorage.getItem('user'))

// 测试API调用
fetch('/api/admin/questionnaires', {
  headers: {
    'Authorization': 'Bearer ' + localStorage.getItem('token')
  }
})
.then(r => r.json())
.then(console.log)
```

## 下一步

修复完成后，你可以：

1. ✅ 创建评估周期
2. ✅ 创建问卷
3. ✅ 添加问题到问卷
4. ✅ 为被评估者添加评估者
5. ✅ 发送评估邮件
6. ✅ 查看评估进度

详细操作请参考 `QUICKSTART.md`。

## 相关文件

- `frontend/debug-api.html` - API调试工具
- `test-api.sh` - 命令行测试脚本
- `TROUBLESHOOTING.md` - 详细故障排查指南
- `CREATE_ADMIN_GUIDE.md` - 创建管理员账户指南
