# AI 塔罗牌占卜系统 — 开发指南

## 项目概述

基于 Spring AI + DeepSeek + Vue 3 的 AI 塔罗牌占卜系统。用户通过"输入问题 → 选择牌阵 → 自动抽牌 → AI 解读 → 多轮对话"的流程进行占卜。强调仪式感和深度 AI 交互。

## 技术栈

### 后端
- Java 17 / Spring Boot 3.2.5 / Maven
- Spring AI 1.0.0-M5（OpenAI 兼容接口，接入 DeepSeek v4 Flash）
- Spring Data Redis（会话存储，24h TTL）
- Lombok（@Data, @RequiredArgsConstructor 等）
- Project Reactor Flux（SSE 流式响应）

### 前端
- Vue 3 `<script setup>` Composition API / Vite 5
- Vue Router 4（路由懒加载）/ Pinia（Composition API 风格 store）
- 原生 fetch（非 axios，用于 SSE 流式读取）
- 深色主题，紫色/粉色渐变配色

## 目录结构

```
backend/src/main/java/com/aitarot/
├── AiTarotApplication.java          # 启动类
├── config/
│   ├── RedisConfig.java             # Redis 序列化配置
│   └── SpringAiConfig.java          # ChatClient Bean 配置
├── controller/
│   └── TarotController.java         # REST API（/api/tarot）
├── model/
│   ├── ChatMessage.java             # 聊天消息
│   ├── DivinationSession.java       # 占卜会话
│   ├── SpreadPositionMeanings.java  # 牌阵位置含义映射
│   ├── TarotCard.java               # 塔罗牌模型
│   └── dto/                         # 请求 DTO
├── prompt/
│   └── PromptTemplates.java         # AI Prompt 模板常量
└── service/
    ├── SessionService.java          # 会话管理（Redis CRUD）
    └── TarotAiService.java          # AI 调用核心逻辑

frontend/src/
├── api/index.js                     # 后端 API 封装（fetch）
├── store/session.js                 # Pinia 状态管理
├── router/index.js                  # 路由定义
└── views/                           # 页面组件（统一 PascalCase）
    ├── Home.vue                     # 首页（调用后端 /session 创建会话）
    ├── QuestionInput.vue            # 问题输入（6大分类18子类预设）
    ├── SpreadSelect.vue             # 牌阵选择（三张牌/爱情大十字）
    ├── DrawResult.vue               # 抽牌动画+结果（22张大阿卡纳）
    ├── cardsselect.vue              # 手动选牌页（未接入路由）
    └── Chat.vue                     # AI 对话（SSE 流式）
```

## 核心 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/tarot/session` | 创建会话（返回 UUID） |
| POST | `/api/tarot/cards` | 提交选牌结果 |
| POST | `/api/tarot/submit-reading` | 提交完整占卜信息，SSE 流式返回解读 |
| POST | `/api/tarot/chat` | 多轮对话，SSE 流式返回 |
| POST | `/api/tarot/interpret` | 基于会话已保存牌面解读 |

## 开发命令

```bash
# 后端
cd backend && mvn spring-boot:run    # 端口 8081

# 前端
cd frontend && npm install && npm run dev  # 端口 5173，/api 代理到 8081
```

## 代码规范

### 通用
- 所有注释、Prompt、UI 文案使用中文
- 不要引入不必要的依赖或抽象
- 塔罗师人设统一命名为 "Flora"（PromptTemplates 中所有模板）

### 前端
- 统一使用 `<script setup>` + Composition API
- 组件文件用 PascalCase 命名（如 `QuestionInput.vue`）
- 样式用 `<style scoped>`，深色主题配色方案（#1a1a2e 背景，#667eea/#764ba2 渐变强调）
- HTTP 请求用原生 fetch，不要切换到 axios
- SSE 流式读取：`response.body.getReader()` + `TextDecoder`

### 后端
- 分层架构：controller → service → model，不要跳层调用
- SSE 端点返回 `Flux<String>`，流完成后通过 `collectAndSave` 保存到 Redis
- 新增 API：先写 DTO → Controller → Service，DTO 放 `model/dto/`
- Prompt 模板集中在 `PromptTemplates.java`，用 Java 文本块（`"""`）
- 会话操作统一通过 `SessionService`，Redis key 格式 `tarot:session:{sessionId}`

## 环境配置

- AI：`backend/src/main/resources/application.yml` 中配置 DeepSeek API Key
- Redis：localhost:6379（必须启动才能正常运行）
- 前端代理：`vite.config.js` 中 `/api` → `http://localhost:8081`

## 已知问题

- 前端只硬编码了 22 张大阿卡纳牌，`pics/` 中的小阿卡纳图片未使用
- `cardsselect.vue` 手动选牌页未接入路由，当前主流程使用 `DrawResult.vue` 自动抽牌
