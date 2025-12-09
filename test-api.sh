#!/bin/bash

# API测试脚本
# 用于测试360环评系统的API接口

BASE_URL="http://localhost:8080"

echo "========================================="
echo "360环评系统 API 测试"
echo "========================================="
echo ""

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 1. 测试登录
echo -e "${YELLOW}1. 测试登录接口${NC}"
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }')

echo "登录响应: $LOGIN_RESPONSE"

# 提取token
TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
    echo -e "${RED}❌ 登录失败，无法获取token${NC}"
    echo "请确保："
    echo "1. 后端服务已启动 (mvn spring-boot:run)"
    echo "2. 数据库已创建并配置正确"
    echo "3. 已创建管理员账户 (运行 scripts/create-admin.sql)"
    exit 1
else
    echo -e "${GREEN}✓ 登录成功${NC}"
    echo "Token: ${TOKEN:0:50}..."
fi

echo ""
echo "========================================="

# 2. 测试创建评估周期
echo -e "${YELLOW}2. 测试创建评估周期${NC}"
CYCLE_RESPONSE=$(curl -s -X POST "$BASE_URL/api/admin/cycles" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "2024年度评估",
    "description": "2024年度绩效评估周期",
    "startDate": "2024-01-01",
    "endDate": "2024-12-31"
  }')

echo "创建周期响应: $CYCLE_RESPONSE"

CYCLE_ID=$(echo $CYCLE_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)

if [ -z "$CYCLE_ID" ]; then
    echo -e "${RED}❌ 创建评估周期失败${NC}"
else
    echo -e "${GREEN}✓ 创建评估周期成功${NC}"
    echo "Cycle ID: $CYCLE_ID"
fi

echo ""
echo "========================================="

# 3. 测试创建问卷
echo -e "${YELLOW}3. 测试创建问卷接口${NC}"

if [ -z "$CYCLE_ID" ]; then
    echo -e "${YELLOW}⚠ 跳过问卷创建测试（没有有效的周期ID）${NC}"
else
    QUESTIONNAIRE_RESPONSE=$(curl -s -X POST "$BASE_URL/api/admin/questionnaires" \
      -H "Content-Type: application/json" \
      -H "Authorization: Bearer $TOKEN" \
      -d "{
        \"name\": \"领导力评估问卷\",
        \"description\": \"评估领导力和管理能力\",
        \"cycleId\": \"$CYCLE_ID\"
      }")
    
    echo "创建问卷响应: $QUESTIONNAIRE_RESPONSE"
    
    QUESTIONNAIRE_ID=$(echo $QUESTIONNAIRE_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
    
    if [ -z "$QUESTIONNAIRE_ID" ]; then
        echo -e "${RED}❌ 创建问卷失败${NC}"
        echo ""
        echo "可能的原因："
        echo "1. Token已过期（30分钟有效期）"
        echo "2. 用户权限不足（需要ADMIN角色）"
        echo "3. Cycle ID无效"
        echo "4. 请求格式错误"
    else
        echo -e "${GREEN}✓ 创建问卷成功${NC}"
        echo "Questionnaire ID: $QUESTIONNAIRE_ID"
    fi
fi

echo ""
echo "========================================="

# 4. 测试获取问卷列表
echo -e "${YELLOW}4. 测试获取问卷列表${NC}"

if [ -z "$CYCLE_ID" ]; then
    echo -e "${YELLOW}⚠ 跳过获取问卷列表测试（没有有效的周期ID）${NC}"
else
    QUESTIONNAIRES_LIST=$(curl -s -X GET "$BASE_URL/api/admin/questionnaires/cycle/$CYCLE_ID" \
      -H "Authorization: Bearer $TOKEN")
    
    echo "问卷列表响应: $QUESTIONNAIRES_LIST"
    
    if echo "$QUESTIONNAIRES_LIST" | grep -q "id"; then
        echo -e "${GREEN}✓ 获取问卷列表成功${NC}"
    else
        echo -e "${RED}❌ 获取问卷列表失败${NC}"
    fi
fi

echo ""
echo "========================================="
echo -e "${GREEN}测试完成！${NC}"
echo ""
echo "如果遇到问题，请检查："
echo "1. 后端日志: 查看控制台输出"
echo "2. 数据库连接: 确保MySQL正在运行"
echo "3. Token有效性: Token有30分钟有效期"
echo "4. 权限配置: 确保用户有ADMIN角色"
