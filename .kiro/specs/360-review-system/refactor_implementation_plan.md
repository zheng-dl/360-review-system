# 问卷与周期关系重构及验证规则实施计划

## 目标
1.  **解耦**：问卷 (`Questionnaire`) 不再依赖周期，改为独立管理。
2.  **默认关联**：周期 (`ReviewCycle`) 关联一个默认问卷。
3.  **自动应用**：添加评估关系时，默认使用周期的问卷，但可为特定被评估者修改。
4.  **锁定规则**：如果已发送评估邮件，禁止修改该被评估者的问卷配置。

## 后端改动

### 1. 实体修改
-   **`Questionnaire`**: 移除 `cycle` 字段。
-   **`ReviewCycle`**: 添加 `defaultQuestionnaire` 字段 (`ManyToOne`)。

### 2. DTO 修改
-   `QuestionnaireRequest`: 移除 `cycleId`。
-   `ReviewCycleRequest`/`ReviewCycleResponse`: 添加 `defaultQuestionnaireId`/`defaultQuestionnaireName`。

### 3. Service 逻辑
-   **`QuestionnaireService`**: 创建/更新时不再处理 cycleId。查询时不再按 cycleId 过滤（改为查询所有或按名称搜索）。
-   **`ReviewCycleService`**: 支持设置默认问卷。
-   **`ReviewRelationshipServiceImpl`**:
    -   `getUsersWithParticipation`: 如果 `participation.questionnaire` 为空，返回 `cycle.defaultQuestionnaire`。
    -   `addReviewer`: 创建 `RevieweeParticipation` 时，可以初始化 `questionnaire` 为 `cycle.defaultQuestionnaire`，或者保持为 `null` (逻辑上 null 代表使用默认)。**决策：保持 null 代表继承默认，方便后续默认值更新同步。但在 API 返回给前端时，需解析为具体 ID。**
    -   `updateParticipationQuestionnaire`: **添加验证逻辑**。查询该 participation 下的所有 token，如果存在 `emailSent == true`，则抛出异常 `BUSINESS_CANNOT_CHANGE_QUESTIONNAIRE_AFTER_SEND`。

## 前端改动

### 1. 问卷管理 (`Questionnaires.vue`)
-   移除列表和添加/编辑表单中的“所属周期”字段。

### 2. 周期管理 (`Cycles.vue`)
-   添加/编辑表单中增加“默认问卷”选择框 (下拉选择所有可用问卷)。

### 3. 评估关系管理 (`Reviewers.vue`)
-   问卷选择逻辑调整：
    -   显示当前配置的问卷。
    -   如果未发送邮件，允许修改。
    -   如果已发送邮件 (`emailSent` flag)，禁用下拉框并显示提示。

## 验证计划
1.  创建新问卷（不选周期）。
2.  创建新周期，选择默认问卷。
3.  进入评估关系，确认自动加载了默认问卷。
4.  修改某人的问卷，保存。
5.  发送邮件。
6.  再次尝试修改问卷，确认被拒绝（前端禁用 + 后端报错）。
