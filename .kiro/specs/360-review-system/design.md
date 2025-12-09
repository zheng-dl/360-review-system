# 设计文档

## 概述

360环评系统是一个基于Web的匿名绩效评估平台，核心特性是通过邮件令牌机制实现完全匿名的反馈收集。系统采用三层架构设计，包括前端用户界面、后端API服务和数据持久化层。

### 核心设计原则

1. **匿名性优先**: 评估者通过一次性令牌访问，系统不存储任何可追溯的身份信息
2. **简化用户体验**: 评估者无需注册或登录，点击邮件链接即可填写
3. **数据安全**: 使用HTTPS传输，令牌随机生成且一次性使用
4. **可扩展性**: 支持自定义问卷和评估维度
5. **数据聚合**: 通过关系类型分组展示结果，防止身份推断

### 技术栈

- **前端**: Vue 3 + TypeScript + Element Plus
- **后端**: Java 17 + Spring Boot 3.x
- **数据库**: MySQL 8.0
- **邮件服务**: Spring Mail + SMTP
- **身份验证**: Spring Security + JWT (仅用于管理员和被评估者)
- **测试**: JUnit 5 + Mockito + jqwik (属性测试)

## 架构

### 系统架构图

```mermaid
graph TB
    subgraph "客户端层"
        A[管理员界面]
        B[被评估者界面]
        C[评估表单页面<br/>无需登录]
    end
    
    subgraph "API层"
        D[认证中间件]
        E[管理员API]
        F[被评估者API]
        G[匿名评估API]
        H[邮件服务]
    end
    
    subgraph "数据层"
        I[(PostgreSQL)]
        J[评估令牌缓存]
    end
    
    A -->|JWT| D
    B -->|JWT| D
    C -->|令牌| G
    D --> E
    D --> F
    E --> I
    F --> I
    G --> I
    G --> J
    E --> H
    H -->|发送邮件| K[评估者邮箱]
    K -->|点击链接| C
```

### 数据流

#### 评估创建流程
1. 管理员创建评估周期和问卷
2. 管理员为被评估者添加评估者（提供邮箱和关系类型）
3. 系统生成唯一评估令牌
4. 系统发送包含令牌链接的邮件
5. 评估者点击链接访问表单

#### 评估提交流程
1. 评估者通过令牌访问表单
2. 系统验证令牌有效性
3. 评估者填写并提交问卷
4. 系统保存反馈（仅关联令牌ID和关系类型）
5. 令牌标记为已使用

#### 结果查看流程
1. 评估周期结束
2. 系统聚合所有反馈数据
3. 按关系类型分组计算统计数据
4. 被评估者登录查看聚合结果

## 组件和接口

### 核心组件

#### 1. 认证服务 (AuthService)
负责管理员和被评估者的身份验证。

```typescript
interface AuthService {
  login(username: string, password: string): Promise<AuthToken>;
  validateToken(token: string): Promise<User>;
  logout(token: string): Promise<void>;
  lockAccount(userId: string, duration: number): Promise<void>;
}
```

#### 2. 评估周期管理服务 (ReviewCycleService)
管理评估周期的生命周期。

```typescript
interface ReviewCycleService {
  createCycle(cycle: ReviewCycleInput): Promise<ReviewCycle>;
  updateCycle(id: string, updates: Partial<ReviewCycleInput>): Promise<ReviewCycle>;
  deleteCycle(id: string): Promise<void>;
  activateCycle(id: string): Promise<void>;
  closeCycle(id: string): Promise<void>;
  getCycleStatus(id: string): Promise<CycleStatus>;
}
```

#### 3. 问卷管理服务 (QuestionnaireService)
管理评估问卷和问题。

```typescript
interface QuestionnaireService {
  createQuestionnaire(questionnaire: QuestionnaireInput): Promise<Questionnaire>;
  addQuestion(questionnaireId: string, question: QuestionInput): Promise<Question>;
  updateQuestion(questionId: string, updates: Partial<QuestionInput>): Promise<Question>;
  deleteQuestionnaire(id: string): Promise<void>;
  linkToReviewCycle(questionnaireId: string, cycleId: string): Promise<void>;
}
```

#### 4. 评估关系服务 (ReviewRelationshipService)
管理评估者和被评估者之间的关系。

```typescript
interface ReviewRelationshipService {
  addReviewer(revieweeId: string, reviewerEmail: string, relationship: RelationshipType): Promise<ReviewToken>;
  removeReviewer(tokenId: string): Promise<void>;
  generateToken(revieweeId: string, relationship: RelationshipType): Promise<ReviewToken>;
  invalidateToken(tokenId: string): Promise<void>;
  getReviewersForReviewee(revieweeId: string): Promise<ReviewRelationship[]>;
}
```

#### 5. 邮件服务 (EmailService)
发送评估邀请邮件。

```typescript
interface EmailService {
  sendReviewInvitation(email: string, token: string, revieweeName: string): Promise<EmailResult>;
  resendInvitation(tokenId: string): Promise<EmailResult>;
  logEmailFailure(email: string, error: string): Promise<void>;
}
```

#### 6. 匿名评估服务 (AnonymousReviewService)
处理匿名评估提交。

```typescript
interface AnonymousReviewService {
  validateToken(token: string): Promise<TokenValidation>;
  getReviewForm(token: string): Promise<ReviewForm>;
  submitReview(token: string, answers: Answer[]): Promise<SubmissionResult>;
  markTokenAsUsed(token: string): Promise<void>;
}
```

#### 7. 结果聚合服务 (ResultAggregationService)
聚合和计算评估结果。

```typescript
interface ResultAggregationService {
  aggregateResults(revieweeId: string, cycleId: string): Promise<AggregatedResults>;
  calculateDimensionScores(revieweeId: string, dimension: string): Promise<DimensionScore>;
  groupByRelationship(revieweeId: string): Promise<Map<RelationshipType, AggregatedData>>;
  shouldHideRelationshipData(relationshipType: RelationshipType, count: number): boolean;
}
```

#### 8. 报告生成服务 (ReportService)
生成评估报告。

```typescript
interface ReportService {
  generateRevieweeReport(revieweeId: string, cycleId: string): Promise<Report>;
  generateAdminReport(cycleId: string): Promise<AdminReport>;
  exportToCSV(cycleId: string): Promise<string>;
  exportToExcel(cycleId: string): Promise<Buffer>;
}
```

## 数据模型

### 实体关系图

```mermaid
erDiagram
    User ||--o{ ReviewCycle : manages
    User ||--o{ RevieweeParticipation : "is reviewee"
    ReviewCycle ||--|{ Questionnaire : uses
    ReviewCycle ||--o{ RevieweeParticipation : contains
    RevieweeParticipation ||--o{ ReviewToken : "has tokens"
    ReviewToken ||--o| ReviewSubmission : "has submission"
    Questionnaire ||--o{ Question : contains
    Question ||--o{ Answer : "answered by"
    ReviewSubmission ||--o{ Answer : contains
    
    User {
        string id PK
        string username
        string passwordHash
        string email
        string role
        timestamp createdAt
    }
    
    ReviewCycle {
        string id PK
        string name
        string description
        date startDate
        date endDate
        string status
        string managerId FK
        timestamp createdAt
    }
    
    RevieweeParticipation {
        string id PK
        string cycleId FK
        string revieweeId FK
        timestamp createdAt
    }
    
    ReviewToken {
        string id PK
        string token
        string participationId FK
        string relationshipType
        boolean isUsed
        timestamp createdAt
        timestamp expiresAt
    }
    
    Questionnaire {
        string id PK
        string name
        string description
        string cycleId FK
        timestamp createdAt
    }
    
    Question {
        string id PK
        string questionnaireId FK
        string text
        string type
        string dimension
        int minScore
        int maxScore
        boolean required
        int order
    }
    
    ReviewSubmission {
        string id PK
        string tokenId FK
        timestamp submittedAt
    }
    
    Answer {
        string id PK
        string submissionId FK
        string questionId FK
        string textValue
        int scoreValue
        string[] multipleChoiceValues
    }
```

### 核心数据类型

```typescript
// 用户和认证
type UserRole = 'admin' | 'reviewee';

interface User {
  id: string;
  username: string;
  passwordHash: string;
  email: string;
  role: UserRole;
  createdAt: Date;
}

interface AuthToken {
  token: string;
  userId: string;
  expiresAt: Date;
}

// 评估周期
type CycleStatus = 'draft' | 'active' | 'closed';

interface ReviewCycle {
  id: string;
  name: string;
  description: string;
  startDate: Date;
  endDate: Date;
  status: CycleStatus;
  managerId: string;
  createdAt: Date;
}

// 问卷和问题
type QuestionType = 'rating' | 'text' | 'multiple_choice';

interface Questionnaire {
  id: string;
  name: string;
  description: string;
  cycleId: string;
  createdAt: Date;
}

interface Question {
  id: string;
  questionnaireId: string;
  text: string;
  type: QuestionType;
  dimension: string;
  minScore?: number;
  maxScore?: number;
  required: boolean;
  order: number;
}

// 评估关系和令牌
type RelationshipType = 'supervisor' | 'peer' | 'subordinate' | 'self';

interface ReviewToken {
  id: string;
  token: string;
  participationId: string;
  relationshipType: RelationshipType;
  isUsed: boolean;
  createdAt: Date;
  expiresAt: Date;
}

interface RevieweeParticipation {
  id: string;
  cycleId: string;
  revieweeId: string;
  createdAt: Date;
}

// 评估提交
interface ReviewSubmission {
  id: string;
  tokenId: string;
  submittedAt: Date;
}

interface Answer {
  id: string;
  submissionId: string;
  questionId: string;
  textValue?: string;
  scoreValue?: number;
  multipleChoiceValues?: string[];
}

// 聚合结果
interface DimensionScore {
  dimension: string;
  averageScore: number;
  count: number;
  distribution: Map<number, number>;
}

interface AggregatedData {
  relationshipType: RelationshipType;
  count: number;
  dimensionScores: DimensionScore[];
  textFeedback: string[];
  shouldHide: boolean; // true if count < 3
}

interface AggregatedResults {
  revieweeId: string;
  cycleId: string;
  byRelationship: Map<RelationshipType, AggregatedData>;
  overallScores: DimensionScore[];
}
```

## 正确性属性

*属性是一个特征或行为，应该在系统的所有有效执行中保持为真——本质上是关于系统应该做什么的正式陈述。属性作为人类可读规范和机器可验证的正确性保证之间的桥梁。*

### 属性 1: 评估周期数据持久化
*对于任何*评估周期，当创建时提供的开始日期、结束日期和名称，保存后查询应返回相同的数据
**验证: 需求 1.1**

### 属性 2: 评分范围验证
*对于任何*评分问题，如果最小值大于或等于最大值，系统应拒绝创建该问题
**验证: 需求 2.3**

### 属性 3: 自我评估必需性
*对于任何*被评估者，如果没有自我评估关系，系统应拒绝完成评估关系配置
**验证: 需求 3.2**

### 属性 4: 评估令牌唯一性
*对于任何*生成的评估令牌，该令牌字符串在系统中应是唯一的
**验证: 需求 3.3, 5.1**

### 属性 5: 重复评估关系拒绝
*对于任何*被评估者和评估者邮箱的组合，如果已存在相同关系类型的评估关系，创建重复关系应被拒绝
**验证: 需求 3.5**

### 属性 6: 令牌验证
*对于任何*有效的评估令牌，访问评估表单应成功；对于任何无效或已使用的令牌，访问应被拒绝
**验证: 需求 4.1**

### 属性 7: 必填问题验证
*对于任何*评估提交，如果存在未回答的必填问题，提交应被拒绝
**验证: 需求 4.2**

### 属性 8: 令牌一次性使用
*对于任何*评估令牌，成功提交评估后，该令牌应被标记为已使用，再次使用该令牌应被阻止
**验证: 需求 4.3, 4.5**

### 属性 9: 评分范围验证
*对于任何*评分问题的回答，如果分数超出该问题定义的最小值和最大值范围，提交应被拒绝
**验证: 需求 4.4**

### 属性 10: 匿名性保护
*对于任何*非自我评估的反馈存储，数据库中不应包含评估者邮箱或任何可识别信息，仅包含关系类型和令牌ID
**验证: 需求 5.2**

### 属性 11: 结果匿名展示
*对于任何*被评估者查看的评估结果，返回的数据结构中不应包含评估者身份信息
**验证: 需求 5.3, 6.4**

### 属性 12: 小样本数据隐藏
*对于任何*关系类型，如果该类型的评估者数量少于3人，该类型的详细数据应被隐藏
**验证: 需求 5.5**

### 属性 13: 维度平均分计算
*对于任何*评估维度，平均分应等于该维度下所有问题的所有评估者分数的算术平均值
**验证: 需求 6.5**

### 属性 14: 关系类型分组
*对于任何*被评估者的评估结果，数据应按关系类型（上级、同事、下属、自我）正确分组
**验证: 需求 6.3**

### 属性 15: 完成率计算
*对于任何*评估周期，完成率应等于已提交评估数除以总评估数
**验证: 需求 7.1, 7.5**

### 属性 16: 评估链接HTTPS协议
*对于任何*生成的评估链接，URL应以"https://"开头
**验证: 需求 8.2**

### 属性 17: 周期结束令牌失效
*对于任何*评估周期，当周期结束时，所有未使用的评估令牌应被自动失效
**验证: 需求 8.3**

### 属性 18: 身份验证
*对于任何*登录尝试，只有用户名和密码都正确时才应成功，否则应失败
**验证: 需求 9.1**

### 属性 19: 账户锁定
*对于任何*用户账户，连续3次登录失败后，该账户应被锁定15分钟
**验证: 需求 9.4**

### 属性 20: 会话超时
*对于任何*用户会话，如果30分钟内无活动，会话应自动失效
**验证: 需求 9.5**

### 属性 21: 级联删除
*对于任何*评估周期，删除周期时，所有相关的评估令牌和提交的反馈应被级联删除
**验证: 需求 10.2**

### 属性 22: 统计数据过滤
*对于任何*统计数据计算，只应包含已完成的评估，未完成的评估应被排除
**验证: 需求 10.3**



## 错误处理

### 错误类型定义

系统使用统一的错误处理机制，所有错误都应返回标准化的错误响应：

```java
public class ErrorResponse {
    private String errorCode;
    private String message;
    private LocalDateTime timestamp;
    private Map<String, String> details;
}
```

### 错误代码规范

- **AUTH_xxx**: 认证相关错误
  - `AUTH_001`: 用户名或密码错误
  - `AUTH_002`: 令牌无效或已过期
  - `AUTH_003`: 账户已锁定
  - `AUTH_004`: 未授权访问

- **VALIDATION_xxx**: 数据验证错误
  - `VALIDATION_001`: 必填字段缺失
  - `VALIDATION_002`: 数据格式错误
  - `VALIDATION_003`: 评分超出范围
  - `VALIDATION_004`: 最小值大于等于最大值

- **BUSINESS_xxx**: 业务逻辑错误
  - `BUSINESS_001`: 重复的评估关系
  - `BUSINESS_002`: 缺少自我评估关系
  - `BUSINESS_003`: 评估令牌已使用
  - `BUSINESS_004`: 评估周期未激活
  - `BUSINESS_005`: 评估周期已关闭

- **RESOURCE_xxx`: 资源相关错误
  - `RESOURCE_001`: 资源未找到
  - `RESOURCE_002`: 资源已被删除
  - `RESOURCE_003`: 外键引用无效

- **SYSTEM_xxx**: 系统错误
  - `SYSTEM_001`: 数据库连接失败
  - `SYSTEM_002`: 邮件发送失败
  - `SYSTEM_003`: 并发冲突

### 错误处理策略

1. **输入验证**: 在控制器层使用Bean Validation进行参数验证
2. **业务验证**: 在服务层进行业务规则验证，抛出自定义业务异常
3. **全局异常处理**: 使用@ControllerAdvice统一处理异常并返回标准错误响应
4. **事务回滚**: 使用@Transactional确保数据一致性，异常时自动回滚
5. **日志记录**: 所有错误都应记录到日志系统，包括堆栈跟踪和上下文信息
6. **用户友好消息**: 向用户返回清晰、可操作的错误消息，不暴露系统内部细节

## 测试策略

### 双重测试方法

系统采用单元测试和属性测试相结合的方法，确保全面的测试覆盖：

- **单元测试**: 验证特定示例、边缘情况和错误条件
- **属性测试**: 验证应在所有输入中保持的通用属性
- 两者互补：单元测试捕获具体错误，属性测试验证通用正确性

### 属性测试要求

- 使用**jqwik**作为Java的属性测试库
- 每个属性测试应运行至少**100次迭代**
- 每个属性测试必须使用注释明确引用设计文档中的正确性属性
- 注释格式：`// Feature: 360-review-system, Property X: [property text]`
- 每个正确性属性必须由单个属性测试实现

### 测试覆盖范围

#### 1. 单元测试

**服务层测试**:
- 评估周期创建、更新、删除
- 问卷和问题管理
- 评估关系管理
- 令牌生成和验证
- 结果聚合计算
- 报告生成

**控制器层测试**:
- API端点请求/响应验证
- 认证和授权检查
- 输入参数验证
- 错误响应格式

**数据访问层测试**:
- Repository CRUD操作
- 自定义查询方法
- 级联删除行为
- 事务管理

#### 2. 属性测试

**数据持久化属性**:
- 属性1: 评估周期数据持久化
- 属性21: 级联删除

**验证属性**:
- 属性2: 评分范围验证
- 属性3: 自我评估必需性
- 属性5: 重复评估关系拒绝
- 属性7: 必填问题验证
- 属性9: 评分范围验证

**令牌管理属性**:
- 属性4: 评估令牌唯一性
- 属性6: 令牌验证
- 属性8: 令牌一次性使用
- 属性17: 周期结束令牌失效

**匿名性属性**:
- 属性10: 匿名性保护
- 属性11: 结果匿名展示
- 属性12: 小样本数据隐藏

**计算属性**:
- 属性13: 维度平均分计算
- 属性14: 关系类型分组
- 属性15: 完成率计算
- 属性22: 统计数据过滤

**安全属性**:
- 属性16: 评估链接HTTPS协议
- 属性18: 身份验证
- 属性19: 账户锁定
- 属性20: 会话超时

### 测试数据生成

使用jqwik的生成器创建随机测试数据：

```java
@Provide
Arbitrary<ReviewCycle> reviewCycles() {
    return Combinators.combine(
        Arbitraries.strings().alpha().ofLength(10),
        Arbitraries.strings().alpha().ofLength(50),
        dates(),
        dates()
    ).as((name, desc, start, end) -> 
        new ReviewCycle(name, desc, start, end)
    );
}

@Provide
Arbitrary<Question> questions() {
    return Combinators.combine(
        Arbitraries.strings().alpha().ofLength(100),
        Arbitraries.of(QuestionType.class),
        Arbitraries.integers().between(1, 5),
        Arbitraries.integers().between(6, 10)
    ).as((text, type, min, max) -> 
        new Question(text, type, min, max)
    );
}
```

### 测试环境

- **开发环境**: H2内存数据库用于快速测试
- **集成测试**: 使用Testcontainers运行真实MySQL容器
- **CI/CD**: 所有测试在每次提交时自动运行
- **测试隔离**: 每个测试使用独立的数据库事务，测试后自动回滚

### 测试命名约定

- 单元测试: `[MethodName]_[Scenario]_[ExpectedResult]`
  - 例如: `createCycle_WithValidData_ShouldSaveCycle`
- 属性测试: `property[Number]_[PropertyName]`
  - 例如: `property1_ReviewCycleDataPersistence`

### 测试优先级

1. **P0 - 关键**: 匿名性保护、数据安全、身份验证
2. **P1 - 高**: 数据持久化、业务验证、计算正确性
3. **P2 - 中**: 错误处理、边缘情况
4. **P3 - 低**: UI交互、性能优化
