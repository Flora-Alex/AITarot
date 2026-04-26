# ✨ AI 塔罗牌 - 智能占卜系统

基于 Spring AI 和 Vue 3 的现代化 AI 塔罗牌应用，融合精美的抽牌动画和深度的 AI 交互。

## 📋 功能特性

### 🎭 前端交互
- **问题输入** ✍️ - 用户输入想要占卜的问题
- **牌阵选择** 🃏 - 支持"三张牌解析法"和"爱情大十字"两种经典牌阵
- **自动抽牌** 🎴 - 一键抽牌动画，按照牌阵形式展示结果
- **沉浸式对话** 💬 - 聊天式界面，流式效果展示 AI 回复
- **输出美化** 🎨 - 自动去除多余符号，按标题分段展示

### 🤖 后端 AI 核心（基于 Spring AI + DeepSeek）
- **真实 AI 集成** - 使用 DeepSeek v4 Flash 模型
- **牌阵结合解读** - 结合用户问题、牌阵和抽出的牌面生成深度解读
- **SSE 流式响应** - 打字机效果展示 AI 回复

### 💾 数据与状态管理
- **会话管理** - Redis 存储对话上下文和占卜数据
- **状态持久化** - 会话数据保存 24 小时

## 🛠️ 技术栈

### 后端
- **Spring Boot 3.2.5** - 现代化 Java 框架
- **Spring AI 1.0.0-M5** - AI 集成框架
- **DeepSeek v4 Flash** - 大语言模型
- **Redis** - 会话和数据存储
- **Lombok** - 简化开发

### 前端
- **Vue 3** - 渐进式 JavaScript 框架
- **Vite** - 下一代前端构建工具
- **Pinia** - Vue 状态管理库
- **Vue Router** - 官方路由管理器
- **原生 Fetch** - 处理 SSE 流式响应

## 🚀 快速开始

### 前置要求
- **JDK 17+**
- **Node.js 18+**
- **Redis 6+**

### 后端启动

1. **配置 DeepSeek API Key**

   编辑 `backend/src/main/resources/application.yml`，设置你的 DeepSeek API Key：
   ```yaml
   spring:
     ai:
       openai:
         api-key: sk-your-api-key-here
         base-url: https://api.deepseek.com/
         chat:
           options:
             model: deepseek-v4-flash
   ```

2. **启动 Redis**

   确保你的本地 Redis 服务已启动：
   ```bash
   # macOS / Linux
   redis-server

   # Windows (使用 WSL 或 Redis for Windows)
   ```

3. **启动后端服务**

   ```bash
   cd backend
   mvn spring-boot:run
   ```

   后端将在 `http://localhost:8081` 启动

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端将在 `http://localhost:5173` 启动

## 📐 项目结构

```
AITarot/
├── backend/                          # Spring Boot 后端
│   ├── src/main/java/com/aitarot/
│   │   ├── controller/              # API 控制器
│   │   │   └── TarotController.java
│   │   ├── service/                 # 业务逻辑
│   │   │   ├── SessionService.java
│   │   │   └── TarotAiService.java
│   │   ├── model/                   # 数据模型
│   │   │   ├── TarotCard.java
│   │   │   ├── DivinationSession.java
│   │   │   ├── ChatMessage.java
│   │   │   ├── SpreadPositionMeanings.java
│   │   │   └── dto/                 # 请求 DTO
│   │   ├── config/                  # 配置类
│   │   │   ├── SpringAiConfig.java
│   │   │   └── RedisConfig.java
│   │   ├── prompt/                  # Prompt 模板
│   │   │   └── PromptTemplates.java
│   │   └── AiTarotApplication.java  # 启动类
│   ├── src/main/resources/
│   │   └── application.yml          # 配置文件
│   └── pom.xml                      # Maven 配置
│
├── frontend/                         # Vue 3 前端
│   ├── pics/                        # 塔罗牌图片
│   ├── src/
│   │   ├── views/                   # 页面
│   │   │   ├── Home.vue            # 首页
│   │   │   ├── QuestionInput.vue   # 问题输入
│   │   │   ├── SpreadSelect.vue    # 牌阵选择
│   │   │   ├── DrawResult.vue      # 抽牌结果
│   │   │   └── Chat.vue            # 聊天对话
│   │   ├── api/                     # API 封装
│   │   │   └── index.js
│   │   ├── store/                   # 状态管理
│   │   │   └── session.js
│   │   ├── router/                  # 路由
│   │   │   └── index.js
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
│
├── README.md
├── CONFIG_GUIDE.md
└── ai塔罗牌.md
```

## 🔌 API 文档

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | `/api/tarot/session` | 创建新的占卜会话 |
| POST | `/api/tarot/submit-reading` | 提交塔罗占卜（问题+牌阵+牌面，SSE 流式） |
| POST | `/api/tarot/chat` | 发送聊天消息（SSE 流式） |

## 🎯 核心流程

1. **首页** → 用户点击"开始占卜"
2. **问题输入** → 用户输入想要占卜的问题
3. **牌阵选择** → 左右切换选择牌阵（三张牌解析法 / 爱情大十字）
4. **自动抽牌** → 一键抽牌动画，按牌阵展示抽牌结果
5. **AI 解读** → DeepSeek 结合所有信息生成深度解读
6. **继续对话** → 用户可以继续与 AI 进行多轮对话

## 📝 待优化项

- [ ] 添加完整的大阿卡纳和小阿卡纳牌库图片
- [ ] 实现更多经典牌阵（圣三角、凯尔特十字等）
- [ ] 添加用户历史记录功能（PostgreSQL/MySQL）
- [ ] 优化抽牌动画效果
- [ ] 支持更多大模型（智谱、百川等）
- [ ] 添加单元测试和集成测试

## 🤝 贡献

欢迎任何形式的贡献！请提交 Issue 或 Pull Request。

## 📄 许可证

MIT License
