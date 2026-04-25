# ✨ AI 塔罗牌 - 智能占卜系统

基于 Spring AI 和 Vue 3 的现代化 AI 塔罗牌应用，融合仪式感、精美的动画和深度的 AI 交互。

## 📋 功能特性

### 🎭 前端交互
- **抛硬币仪式** 🪙 - 3D/2D 动画，决定占卜基调（行动指导/内心情感）
- **抽牌互动** 🃏 - 虚拟洗牌、切牌、选牌动画，支持单张或经典牌阵
- **沉浸式对话** 💬 - 聊天式界面，打字机流式效果展示 AI 回复

### 🤖 后端 AI 核心（基于 Spring AI）
- **提问引导** - 塔罗师口吻，多轮对话帮助用户明确真正想问的问题
- **牌面解读** - 结合用户问题、硬币结果和抽出的牌面生成深度解读
- **深度追问** - 解读完成后的安抚和进一步探讨

### 💾 数据与状态管理
- **会话管理** - Redis 存储多轮对话上下文，确保 AI 不会失忆
- **状态持久化** - 会话数据保存 24 小时

## 🛠️ 技术栈

### 后端
- **Spring Boot 3.2.5** - 现代化 Java 框架
- **Spring AI 1.0.0-M5** - AI 集成框架
- **Redis** - 会话和数据存储
- **Lombok** - 简化开发

### 前端
- **Vue 3** - 渐进式 JavaScript 框架
- **Vite** - 下一代前端构建工具
- **Pinia** - Vue 状态管理库
- **Vue Router** - 官方路由管理器
- **GSAP** - 专业动画库
- **Axios** - HTTP 客户端

## 🚀 快速开始

### 前置要求
- **JDK 17+**
- **Node.js 18+**
- **Redis 6+**

### 后端启动

1. **配置 API Key**
   
   编辑 `backend/src/main/resources/application.yml`，设置你的 OpenAI API Key：
   ```yaml
   spring:
     ai:
       openai:
         api-key: sk-your-api-key-here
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
│   │   │   ├── CoinResult.java
│   │   │   ├── ChatMessage.java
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
│   ├── src/
│   │   ├── components/              # 组件
│   │   ├── views/                   # 页面
│   │   │   ├── Home.vue
│   │   │   ├── CoinFlip.vue
│   │   │   ├── CardsSelect.vue
│   │   │   └── Chat.vue
│   │   ├── api/                     # API 封装
│   │   │   └── index.js
│   │   ├── store/                   # 状态管理
│   │   │   └── session.js
│   │   ├── router/                  # 路由
│   │   │   └── index.js
│   │   ├── assets/                  # 静态资源
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
│
├── docs/                             # 文档目录
└── README.md
```

## 🔌 API 文档

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | `/api/tarot/session` | 创建新的占卜会话 |
| POST | `/api/tarot/coin-flip` | 抛硬币，返回结果和主题 |
| POST | `/api/tarot/cards` | 提交用户选择的塔罗牌 |
| POST | `/api/tarot/chat` | 发送聊天消息（SSE 流式） |
| POST | `/api/tarot/interpret` | 请求塔罗牌解读（SSE 流式） |

## 🎯 核心流程

1. **首页** → 用户点击开始占卜
2. **创建会话** → 后端生成唯一 sessionId
3. **抛硬币** → 决定本次占卜的基调（行动/情感）
4. **抽牌** → 用户选择 3 张塔罗牌（正逆位随机）
5. **AI 对话** → 多轮对话引导用户明确问题
6. **深度解读** → AI 结合所有信息给出解读和建议

## 📝 待优化项

- [ ] 添加完整的大阿卡纳和小阿卡纳牌库
- [ ] 实现更多经典牌阵（圣三角、凯尔特十字等）
- [ ] 添加用户历史记录功能（PostgreSQL/MySQL）
- [ ] 优化 SSE 流式响应的处理
- [ ] 添加更丰富的 3D 动画效果（Three.js）
- [ ] 支持更多大模型（智谱、百川等）
- [ ] 添加单元测试和集成测试

## 🤝 贡献

欢迎任何形式的贡献！请提交 Issue 或 Pull Request。

## 📄 许可证

MIT License
