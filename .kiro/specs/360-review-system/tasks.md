# 实现计划

- [ ] 1. 搭建项目基础架构



- [x] 1.1 创建Spring Boot项目结构





  - 初始化Spring Boot 3.x项目，配置Java 17
  - 添加必要的依赖：Spring Web, Spring Data JPA, Spring Security, Spring Mail, MySQL Driver, Lombok
  - 配置application.yml文件（数据库连接、邮件服务器、JWT配置）
  - _需求: 所有需求的基础_



- [ ] 1.2 配置数据库和JPA



  - 配置MySQL数据源
  - 设置JPA属性（ddl-auto, dialect, show-sql）
  - 创建数据库初始化脚本
  - _需求: 10.1, 10.2_




- [-] 1.3 配置全局异常处理



  - 创建ErrorResponse类
  - 实现@ControllerAdvice全局异常处理器
  - 定义自定义异常类（BusinessException, ValidationException等）
  - _需求: 所有需求的错误处理_

- [ ]* 1.4 配置测试环境
  - 配置H2内存数据库用于测试
  - 添加jqwik依赖用于属性测试


  - 创建测试基类和工具类
  - _需求: 所有需求的测试基础_

- [x] 2. 实现用户和认证模块


- [ ] 2.1 创建User实体和Repository
  - 实现User实体类（id, username, passwordHash, email, role, createdAt）
  - 创建UserRepository接口
  - 实现用户CRUD操作
  - _需求: 9.1, 9.2_

- [ ] 2.2 实现认证服务
  - 创建AuthService接口和实现类
  - 实现login方法（验证用户名密码）

  - 实现JWT令牌生成和验证
  - 实现logout方法
  - _需求: 9.1, 9.2_

- [ ]* 2.3 编写属性测试 - 身份验证
  - **属性18: 身份验证**
  - **验证: 需求 9.1**

- [x] 2.4 实现账户锁定机制


  - 创建LoginAttempt实体记录登录尝试
  - 实现连续失败3次锁定15分钟的逻辑
  - 实现lockAccount方法
  - _需求: 9.4_

- [ ]* 2.5 编写属性测试 - 账户锁定
  - **属性19: 账户锁定**
  - **验证: 需求 9.4**

- [x] 2.6 配置Spring Security



  - 配置SecurityFilterChain
  - 实现JWT认证过滤器
  - 配置路径权限（管理员、被评估者、匿名访问）


  - 实现会话超时机制（30分钟无活动）
  - _需求: 9.2, 9.3, 9.5_

- [ ]* 2.7 编写属性测试 - 会话超时
  - **属性20: 会话超时**
  - **验证: 需求 9.5**

- [ ] 3. 实现评估周期管理模块
- [x] 3.1 创建ReviewCycle实体和Repository


  - 实现ReviewCycle实体类
  - 创建ReviewCycleRepository接口
  - 实现自定义查询方法（按状态查询、按日期范围查询）
  - _需求: 1.1, 1.3, 1.4_

- [ ] 3.2 实现ReviewCycleService
  - 实现createCycle方法
  - 实现updateCycle方法


  - 实现deleteCycle方法（级联删除）
  - 实现activateCycle和closeCycle方法
  - _需求: 1.1, 1.2, 1.5_

- [ ]* 3.3 编写属性测试 - 评估周期数据持久化
  - **属性1: 评估周期数据持久化**

  - **验证: 需求 1.1**

- [ ] 3.4 实现周期状态自动管理
  - 创建定时任务，检查开始日期和结束日期
  - 自动激活到达开始日期的周期
  - 自动关闭到达结束日期的周期
  - _需求: 1.3, 1.4_

- [ ]* 3.5 编写属性测试 - 级联删除
  - **属性21: 级联删除**
  - **验证: 需求 10.2**

- [ ] 3.6 实现ReviewCycleController
  - 实现POST /api/admin/cycles创建周期
  - 实现PUT /api/admin/cycles/{id}更新周期
  - 实现DELETE /api/admin/cycles/{id}删除周期
  - 实现GET /api/admin/cycles获取周期列表
  - _需求: 1.1, 1.2_

- [ ] 4. 实现问卷管理模块
- [x] 4.1 创建Questionnaire和Question实体


  - 实现Questionnaire实体类
  - 实现Question实体类（包含type, dimension, minScore, maxScore）
  - 创建QuestionnaireRepository和QuestionRepository
  - _需求: 2.1, 2.2_

- [x] 4.2 实现QuestionnaireService


  - 实现createQuestionnaire方法
  - 实现addQuestion方法（验证评分范围）
  - 实现updateQuestion方法
  - 实现deleteQuestionnaire方法（级联删除问题）
  - 实现linkToReviewCycle方法
  - _需求: 2.1, 2.2, 2.3, 2.4, 2.5_

- [ ]* 4.3 编写属性测试 - 评分范围验证
  - **属性2: 评分范围验证**
  - **验证: 需求 2.3**



- [ ] 4.4 实现QuestionnaireController
  - 实现POST /api/admin/questionnaires创建问卷
  - 实现POST /api/admin/questionnaires/{id}/questions添加问题
  - 实现PUT /api/admin/questions/{id}更新问题
  - 实现DELETE /api/admin/questionnaires/{id}删除问卷
  - _需求: 2.1, 2.2, 2.5_



- [ ] 5. 实现评估关系和令牌管理模块
- [ ] 5.1 创建RevieweeParticipation和ReviewToken实体
  - 实现RevieweeParticipation实体类


  - 实现ReviewToken实体类（token, relationshipType, isUsed, expiresAt）
  - 创建对应的Repository接口
  - _需求: 3.1, 3.3_

- [ ] 5.2 实现令牌生成服务
  - 实现generateToken方法（使用UUID或SecureRandom生成随机令牌）
  - 确保令牌唯一性
  - 设置令牌过期时间


  - _需求: 3.3, 5.1_

- [ ]* 5.3 编写属性测试 - 评估令牌唯一性
  - **属性4: 评估令牌唯一性**
  - **验证: 需求 3.3, 5.1**

- [ ] 5.4 实现ReviewRelationshipService
  - 实现addReviewer方法（保存邮箱和关系类型）
  - 验证自我评估关系必需性
  - 检测并拒绝重复的评估关系
  - 实现removeReviewer方法（使令牌失效）
  - _需求: 3.1, 3.2, 3.4, 3.5_



- [ ]* 5.5 编写属性测试 - 自我评估必需性
  - **属性3: 自我评估必需性**
  - **验证: 需求 3.2**

- [x]* 5.6 编写属性测试 - 重复评估关系拒绝


  - **属性5: 重复评估关系拒绝**
  - **验证: 需求 3.5**

- [x] 5.7 实现ReviewRelationshipController


  - 实现POST /api/admin/reviewees/{id}/reviewers添加评估者
  - 实现DELETE /api/admin/tokens/{id}移除评估关系
  - 实现GET /api/admin/reviewees/{id}/reviewers获取评估者列表
  - _需求: 3.1, 3.4_

- [ ] 6. 实现邮件服务模块
- [ ] 6.1 配置Spring Mail
  - 配置SMTP服务器信息
  - 创建邮件模板（HTML格式）
  - 实现邮件发送基础功能



  - _需求: 8.1_

- [x] 6.2 实现EmailService


  - 实现sendReviewInvitation方法
  - 生成HTTPS评估链接
  - 邮件内容包含令牌链接和被评估者姓名
  - 实现邮件发送失败记录


  - 实现resendInvitation方法（生成新令牌）
  - _需求: 8.1, 8.2, 8.4, 8.5_

- [ ]* 6.3 编写属性测试 - 评估链接HTTPS协议
  - **属性16: 评估链接HTTPS协议**
  - **验证: 需求 8.2**

- [ ] 6.4 实现EmailController
  - 实现POST /api/admin/tokens/{id}/resend重新发送邮件
  - 实现GET /api/admin/email-logs查看邮件发送日志
  - _需求: 8.4, 8.5_

- [ ] 7. 实现匿名评估提交模块
- [ ] 7.1 创建ReviewSubmission和Answer实体
  - 实现ReviewSubmission实体类
  - 实现Answer实体类（支持textValue, scoreValue, multipleChoiceValues）
  - 创建对应的Repository接口
  - _需求: 4.3, 5.2_

- [ ] 7.2 实现AnonymousReviewService
  - 实现validateToken方法（验证令牌有效性和是否已使用）
  - 实现getReviewForm方法（根据令牌获取问卷）
  - 实现submitReview方法（保存回答，标记令牌为已使用）
  - 验证必填问题已回答
  - 验证评分在允许范围内
  - 确保不保存评估者邮箱或身份信息
  - _需求: 4.1, 4.2, 4.3, 4.4, 4.5, 5.2_


- [ ]* 7.3 编写属性测试 - 令牌验证
  - **属性6: 令牌验证**
  - **验证: 需求 4.1**

- [ ]* 7.4 编写属性测试 - 必填问题验证
  - **属性7: 必填问题验证**
  - **验证: 需求 4.2**

- [ ]* 7.5 编写属性测试 - 令牌一次性使用
  - **属性8: 令牌一次性使用**
  - **验证: 需求 4.3, 4.5**

- [ ]* 7.6 编写属性测试 - 评分范围验证
  - **属性9: 评分范围验证**
  - **验证: 需求 4.4**

- [ ]* 7.7 编写属性测试 - 匿名性保护
  - **属性10: 匿名性保护**
  - **验证: 需求 5.2**

- [x] 7.8 实现AnonymousReviewController

  - 实现GET /api/public/review/{token}获取评估表单
  - 实现POST /api/public/review/{token}提交评估
  - 不需要JWT认证
  - _需求: 4.1, 4.3_

- [ ] 8. 实现结果聚合和报告模块
- [x] 8.1 实现ResultAggregationService


  - 实现aggregateResults方法（聚合所有反馈）
  - 实现calculateDimensionScores方法（计算维度平均分）
  - 实现groupByRelationship方法（按关系类型分组）
  - 实现shouldHideRelationshipData方法（少于3人隐藏数据）
  - 确保不包含评估者身份信息
  - _需求: 5.3, 5.5, 6.2, 6.3, 6.5_

- [ ]* 8.2 编写属性测试 - 结果匿名展示
  - **属性11: 结果匿名展示**
  - **验证: 需求 5.3, 6.4**

- [ ]* 8.3 编写属性测试 - 小样本数据隐藏
  - **属性12: 小样本数据隐藏**
  - **验证: 需求 5.5**

- [ ]* 8.4 编写属性测试 - 维度平均分计算
  - **属性13: 维度平均分计算**
  - **验证: 需求 6.5**

- [ ]* 8.5 编写属性测试 - 关系类型分组
  - **属性14: 关系类型分组**
  - **验证: 需求 6.3**

- [ ]* 8.6 编写属性测试 - 统计数据过滤
  - **属性22: 统计数据过滤**
  - **验证: 需求 10.3**

- [x] 8.7 实现ReportService


  - 实现generateRevieweeReport方法（生成被评估者报告）
  - 实现generateAdminReport方法（生成管理员报告）
  - 实现exportToCSV方法
  - 实现exportToExcel方法
  - 确保导出数据不包含评估者身份
  - _需求: 6.1, 6.4, 7.3_

- [x] 8.8 实现ReportController


  - 实现GET /api/reviewee/reports/{cycleId}获取个人报告
  - 实现GET /api/admin/reports/{cycleId}获取管理员报告
  - 实现GET /api/admin/reports/{cycleId}/export导出数据
  - _需求: 6.1, 6.2, 7.3_

- [ ] 9. 实现管理员仪表板模块
- [x] 9.1 实现DashboardService


  - 实现计算完成率的方法（已提交数/总数）
  - 实现获取评估完成状态的方法
  - 实现组织级别统计的方法
  - 实现实时更新完成率的机制
  - _需求: 7.1, 7.2, 7.4, 7.5_

- [ ]* 9.2 编写属性测试 - 完成率计算
  - **属性15: 完成率计算**
  - **验证: 需求 7.1, 7.5**

- [x] 9.3 实现DashboardController


  - 实现GET /api/admin/dashboard/{cycleId}获取仪表板数据
  - 实现GET /api/admin/dashboard/{cycleId}/completion获取完成状态
  - _需求: 7.1, 7.2_

- [ ] 10. 实现令牌过期管理
- [x] 10.1 实现令牌过期定时任务


  - 创建定时任务，在评估周期结束时失效所有未使用令牌
  - 实现invalidateToken方法
  - _需求: 8.3_

- [ ]* 10.2 编写属性测试 - 周期结束令牌失效
  - **属性17: 周期结束令牌失效**
  - **验证: 需求 8.3**

- [ ] 11. 前端Vue应用开发
- [x] 11.1 创建Vue 3项目结构


  - 初始化Vue 3 + TypeScript项目
  - 配置Vue Router和Pinia状态管理
  - 安装Element Plus UI库
  - 配置Axios HTTP客户端
  - _需求: 所有前端需求_


- [x] 11.2 实现认证模块

  - 创建登录页面
  - 实现JWT令牌存储和自动附加
  - 实现路由守卫（权限检查）
  - 实现自动登出（会话超时）

  - _需求: 9.1, 9.2, 9.5_

- [x] 11.3 实现管理员界面 - 评估周期管理

  - 创建评估周期列表页面
  - 创建评估周期创建/编辑表单

  - 实现周期状态显示和操作
  - _需求: 1.1, 1.2, 1.5_

- [x] 11.4 实现管理员界面 - 问卷管理


  - 创建问卷列表页面
  - 创建问卷创建/编辑表单

  - 实现问题添加和编辑功能
  - 实现评分范围设置
  - _需求: 2.1, 2.2, 2.3_


- [x] 11.5 实现管理员界面 - 评估关系管理

  - 创建被评估者列表页面

  - 实现添加评估者功能（输入邮箱和关系类型）
  - 实现发送评估邮件功能
  - 显示评估关系列表
  - _需求: 3.1, 3.3_

- [x] 11.6 实现管理员界面 - 仪表板

  - 创建仪表板页面
  - 显示完成率和进度
  - 显示评估完成状态列表
  - 实现数据导出功能
  - _需求: 7.1, 7.2, 7.3_



- [x] 11.7 实现被评估者界面

  - 创建个人报告查看页面
  - 显示各维度平均分和分布图表
  - 按关系类型分组显示结果
  - 显示文本反馈（匿名）
  - _需求: 6.1, 6.2, 6.3, 6.4_

- [x] 11.8 实现匿名评估表单页面


  - 创建评估表单页面（无需登录）
  - 根据令牌加载问卷
  - 实现各类问题的输入组件（评分、文本、多选）
  - 实现表单验证（必填、评分范围）
  - 实现提交功能
  - 显示提交成功/已完成消息
  - _需求: 4.1, 4.2, 4.3, 4.4, 4.5_

- [x] 12. 最终检查点


  - 确保所有测试通过，如有问题请询问用户

- [x] 13. 🚩 UI 重设计 (BuffaloEx 风格)
  - [x] 添加 BuffaloEx Logo
  - [x] 定义全局 BuffaloEx 主题配色 (`theme.css`)
  - [x] 重构 Admin 布局 (`AdminLayout.vue`) - 侧边栏与头部优化
  - [x] 重构 Reviewee 布局 (`RevieweeLayout.vue`) - 一致性设计
  - [x] 更新 Dashboard 图表配色与布局 (`Dashboard.vue`) - 杂志级排版
  - [x] 优化 Dashboard 边界与视觉深度 (Soft Borders)
  - [x] 更新登录页面风格 (`Login.vue`) - 品牌化设计
