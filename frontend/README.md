# 360环评系统 - 前端

基于Vue 3 + TypeScript + Element Plus的前端应用。

## 技术栈

- Vue 3.3
- TypeScript
- Vite 4
- Vue Router 4
- Pinia (状态管理)
- Element Plus (UI组件库)
- Axios (HTTP客户端)

## 安装依赖

```bash
npm install
```

## 开发运行

```bash
npm run dev
```

应用将在 `http://localhost:3000` 启动。

## 构建生产版本

```bash
npm run build
```

## 功能模块

### 1. 登录认证
- JWT令牌认证
- 自动令牌刷新
- 路由守卫

### 2. 管理员功能
- **评估周期管理**: 创建、激活、关闭评估周期
- **问卷管理**: 创建和管理评估问卷
- **评估关系管理**: 为被评估者添加评估者
- **仪表板**: 查看评估完成情况和统计数据

### 3. 被评估者功能
- **评估报告**: 查看个人360度反馈报告
- **按关系类型分组**: 查看来自上级、同事、下属、自评的反馈
- **匿名性保护**: 少于3人的反馈自动隐藏详细数据

### 4. 匿名评估
- 通过邮件链接直接访问
- 无需登录
- 支持评分题和文本题
- 表单验证

## 项目结构

```
frontend/
├── src/
│   ├── api/              # API服务
│   │   ├── axios.ts      # Axios配置
│   │   ├── auth.ts       # 认证API
│   │   └── review.ts     # 评估API
│   ├── layouts/          # 布局组件
│   │   ├── AdminLayout.vue
│   │   └── RevieweeLayout.vue
│   ├── router/           # 路由配置
│   ├── stores/           # Pinia状态管理
│   ├── types/            # TypeScript类型定义
│   ├── views/            # 页面组件
│   │   ├── admin/        # 管理员页面
│   │   ├── reviewee/     # 被评估者页面
│   │   ├── Login.vue     # 登录页
│   │   └── AnonymousReview.vue  # 匿名评估页
│   ├── App.vue
│   └── main.ts
├── index.html
├── package.json
├── tsconfig.json
└── vite.config.ts
```

## API代理配置

开发环境下，Vite会将 `/api` 请求代理到 `http://localhost:8080`（后端服务）。

如需修改后端地址，请编辑 `vite.config.ts`：

```typescript
server: {
  proxy: {
    '/api': {
      target: 'http://your-backend-url',
      changeOrigin: true
    }
  }
}
```

## 环境要求

- Node.js 16+
- npm 7+

## 注意事项

1. 确保后端服务已启动并运行在 `http://localhost:8080`
2. 首次运行需要安装依赖：`npm install`
3. 开发环境使用 `npm run dev`，生产环境先构建 `npm run build`
