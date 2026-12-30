# AI 塔罗牌占卜系统 — 开发指南

## 项目概述

基于 Spring AI + DeepSeek + Vue 3 的 AI 塔罗牌占卜系统。用户通过"输入问题 → 选择牌阵 → 从一排牌里挑牌 → AI 解读 → 多轮对话"的流程进行占卜。强调仪式感和深度 AI 交互。

## 技术栈

### 后端
- Java 17 / Spring Boot 3.2.5 / Maven
- Spring AI 1.0.0-M5（OpenAI 兼容接口，接入 DeepSeek v4 Flash）
- Lombok（@Data, @RequiredArgsConstructor 等）
- 可选：调用本机的 Claude Code / Codex 命令行出解读，代替 DeepSeek
- Project Reactor Flux（SSE 流式响应）

### 前端
- Vue 3 `<script setup>` Composition API / Vite 5
- Vue Router 4（五个页面一起加载，不懒加载）/ Pinia（Composition API 风格 store）
- 原生 fetch（非 axios，用于 SSE 流式读取）
- 深色主题，紫色/粉色渐变配色

## 目录结构

```
backend/src/main/java/com/aitarot/
├── AiTarotApplication.java          # 启动类
├── config/
│   ├── CorsConfig.java              # 跨域设置，默认不放行
│   ├── SpringAiConfig.java          # ChatClient Bean 配置
│   └── TarotAiProperties.java       # 解读来源的设置（tarot.ai）
├── controller/
│   └── TarotController.java         # REST API（/api/tarot）
├── model/
│   ├── ChatMessage.java             # 聊天消息
│   ├── SpreadPositionMeanings.java  # 牌阵的名字和牌位含义
│   ├── TarotCard.java               # 塔罗牌模型
│   └── dto/                         # 请求 DTO
├── prompt/
│   └── PromptTemplates.java         # AI Prompt 模板常量、各牌阵的解读指引
└── service/
    ├── TarotAiService.java          # AI 调用核心逻辑
    ├── TarotRequestValidator.java   # 调用 AI 前检查请求
    └── LocalCliService.java         # 调用本机的 AI 命令行

frontend/src/
├── api/index.js                     # 后端 API 封装（fetch）
├── brokenImages.js                  # 图加载失败时藏起来，联网后重新取
├── store/session.js                 # Pinia 状态管理
├── router/index.js                  # 路由定义
├── data/spreads.js                  # 牌阵清单（说明、牌位的名字和坐标），张数也从这里算
├── data/tarotCards.js               # 牌库，id 也是牌面图的文件名
├── data/cardPacks.js                # 牌包清单；图在 assets/card-packs/<id>/，加法见 README
├── store/cardPack.js                # 选中的牌包，记在 localStorage
├── styles/tap.css                   # 能点的东西共用的样式：平时、指着、按下、选中、不能点
├── components/CardDeck.vue          # 可以挑选的一排牌（放大、滚动）
├── components/CardPackPicker.vue    # 选择牌包
├── components/SpreadPreview.vue     # 牌阵摆法的缩小图
├── components/BackLink.vue          # 返回上一步
├── components/OptionFields.vue      # 二选一的两个输入框
├── composables/useWide.js           # 窗口够不够宽，用不用大屏的版式
└── views/                           # 页面组件（统一 PascalCase）
    ├── Home.vue                     # 首页
    ├── QuestionInput.vue            # 问题输入（6大分类18子类预设）
    ├── SpreadSelect.vue             # 牌阵选择（五个牌阵，二选一在这里填 A、B）
    ├── DrawResult.vue               # 洗牌、挑牌+结果（22张大阿卡纳）
    └── Chat.vue                     # AI 对话（SSE 流式）
```

## 核心 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/tarot/submit-reading` | 提交完整占卜信息，SSE 流式返回解读 |
| POST | `/api/tarot/chat` | 多轮对话，请求带上问题、牌阵、牌和之前的聊天记录，SSE 流式返回 |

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
- 能点的东西都用 `styles/tap.css` 里的 `tap` 类，组件里只写大小、间距和圆角，不另写指着和按下的样子
- 样式用 `<style scoped>`，深色主题配色方案（#1a1a2e 背景，#667eea/#764ba2 渐变强调）
- HTTP 请求用原生 fetch，不要切换到 axios
- SSE 流式读取：`response.body.getReader()` + `TextDecoder`

### 后端
- 分层架构：controller → service → model，不要跳层调用
- SSE 端点返回 `Flux<String>`
- 新增 API：先写 DTO → Controller → Service，DTO 放 `model/dto/`
- Prompt 模板集中在 `PromptTemplates.java`，用 Java 文本块（`"""`）
- 通用的解读要求只写在三段模板里；每个牌阵的读法写在 `PromptTemplates` 的 `SPREAD_GUIDES`，牌位写在 `SpreadPositionMeanings`，后端加牌阵时各加一份
- 首次解读固定用【开场白】【牌面解读】【整体分析】【指引与建议】【结束语】五个标题，单张只用【牌面解读】【指引与建议】【结束语】三个，页面按它们分段；传给模型的牌位、正逆位不要带【】
- 不合格的请求在 `TarotRequestValidator` 里挡掉，回 400 和一句中文说明，不调用 AI
- 不要对所有来源开放跨域。前端代理会把页面的 `Origin` 原样转来，所以默认是不注册跨域规则，而不是拒绝所有带 `Origin` 的请求
- 后端不保存占卜数据，问题、牌阵、牌和聊天记录都由前端随请求发来

## 环境配置

- AI：默认用 DeepSeek，密钥来自环境变量或 `backend/.env` 的 `DEEPSEEK_API_KEY`；`TAROT_AI_PROVIDER` 设为 `claude` 或 `codex` 时改用本机的命令行，不需要密钥
- 后端默认只听 `127.0.0.1`，用 `SERVER_ADDRESS` 改；允许的跨域来源写在 `TAROT_CORS_ALLOWED_ORIGINS`，默认空
- 本机命令行能读写文件、跑命令，改 `LocalCliService` 时保持：工具和会话保存关闭、空的临时文件夹、用户填的内容只走标准输入、环境变量只传必要的
- 前端代理：`vite.config.js` 中 `/api` → `http://127.0.0.1:8081`

## 已知问题

- 前端只硬编码了 22 张大阿卡纳牌
