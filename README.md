# AI 塔罗牌

基于 Spring Boot、Spring AI 和 Vue 3 的塔罗占卜 Web 应用：输入问题、选择牌阵、抽牌，由大模型结合牌位和正逆位流式生成解读，并可以继续追问。

## 使用流程

1. **进入**：在首页点击「开始占卜」，后端在 Redis 中创建会话。
2. **输入问题**：自己填写（5～200 字），或从分类灵感中选一个。
3. **选择牌阵**：三张牌解析法，或爱情大十字。
4. **抽牌**：播放洗牌动画，从 22 张大阿卡纳中随机抽取，并随机决定正位或逆位。
5. **查看解读**：后端流式返回，页面按开场白、牌面解读、整体分析、指引与建议、结束语分段逐字显示。
6. **继续追问**：在同一会话中继续提问，会话在 Redis 中保留 24 小时，每次写入时重新计时。

### 支持的牌阵

| 牌阵 | 标识 | 张数 | 牌位 |
| --- | --- | --- | --- |
| 三张牌解析法 | `three-card` | 3 | 过去、现在、未来 |
| 爱情大十字 | `love-cross` | 5 | 你的心情、对方的心态、现状、障碍、结果 |

## 快速开始

需要 JDK 17+、Maven、Node.js 18+、Redis，以及一个 [DeepSeek](https://platform.deepseek.com/) API Key。

### 1. 获取代码并配置密钥

```bash
git clone https://github.com/Flora-Alex/AITarot.git
cd AITarot
cp .env.example backend/.env
```

编辑 `backend/.env`：

```env
DEEPSEEK_API_KEY=你的密钥
```

后端从启动时的工作目录读取 `.env`，所以文件要放在 `backend/` 下。也可以直接设置同名环境变量，它的优先级高于 `.env`：

```bash
export DEEPSEEK_API_KEY=你的密钥
```

> [!IMPORTANT]
> 不要把真实密钥写进 `application.yml` 或提交到仓库。`.env` 已列入 `.gitignore`。未配置 `DEEPSEEK_API_KEY` 时后端仍会启动，但发起解读或追问只会返回错误提示。

### 2. 启动 Redis

```bash
redis-server
```

默认连接 `localhost:6379`，使用 0 号库。

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端地址为 <http://localhost:8081>。

### 4. 启动前端

另开一个终端，在仓库根目录执行：

```bash
cd frontend
npm install
npm run dev
```

访问 <http://localhost:5173>。开发服务器会把 `/api` 转发到后端的 `8081` 端口。

> [!NOTE]
> 仓库中的 `app.vue`、`home.vue`、`chat.vue` 是小写文件名，代码按 `App.vue`、`Home.vue`、`Chat.vue` 引用。在区分大小写的文件系统（例如 Linux）上，需要先把这三个文件改成大写开头。

## 配置

配置位于 [application.yml](backend/src/main/resources/application.yml)：

| 配置项 | 当前值 | 说明 |
| --- | --- | --- |
| `spring.ai.openai.api-key` | `${DEEPSEEK_API_KEY}` | 从环境变量或 `.env` 读取 |
| `spring.ai.openai.base-url` | `https://api.deepseek.com/` | 通过兼容 OpenAI 的接口接入 DeepSeek |
| `spring.ai.openai.chat.options.model` | `deepseek-v4-flash` | 模型名称 |
| `spring.ai.openai.chat.options.temperature` | `0.8` | 采样温度 |
| `spring.data.redis.host`、`port` | `localhost`、`6379` | Redis 地址 |
| `server.port` | `8081` | 后端端口 |

换用其他兼容 OpenAI 接口的服务时，修改 `base-url` 和 `model` 即可。[CONFIG_GUIDE.md](CONFIG_GUIDE.md) 中提到的演示模式和 `OPENAI_*`、`DEMO_MODE` 变量在当前代码中没有实现，配置请以本页为准。

## 技术栈

| 部分 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.2.5、Spring AI 1.0.0-M5、Reactor |
| 模型 | DeepSeek，兼容 OpenAI 接口 |
| 会话存储 | Redis |
| 前端 | Vue 3、Vite 5、Pinia、Vue Router |
| 流式传输 | 后端返回 `Flux<String>`，前端用 `fetch` 读取响应流 |

## 接口

路径前缀为 `/api/tarot`，全部使用 `POST`。

| 路径 | 请求 | 响应 | 说明 |
| --- | --- | --- | --- |
| `/session` | 无 | 会话 ID | 创建会话 |
| `/submit-reading` | JSON：`sessionId`、`question`、`spread`、`cards` | 文本流 | 保存问题、牌阵和牌面，并生成解读 |
| `/chat` | JSON：`sessionId`、`message` | 文本流 | 继续追问 |
| `/cards` | JSON：`sessionId`、`cards` | 无 | 只保存牌面，当前页面未使用 |
| `/interpret` | 查询参数：`sessionId` | 文本流 | 根据已保存的会话重新解读，当前页面未使用 |

文本流的类型是 `text/plain`，不是 `text/event-stream`，因此不能用浏览器的 `EventSource` 接收。

## 目录结构

```text
AITarot/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/aitarot/
│       │   ├── AiTarotApplication.java
│       │   ├── config/                      # ChatClient 与 Redis 序列化配置
│       │   ├── controller/TarotController.java
│       │   ├── model/
│       │   │   ├── SpreadPositionMeanings.java  # 牌阵与牌位含义
│       │   │   ├── DivinationSession.java   # 会话数据
│       │   │   └── dto/                     # 请求对象
│       │   ├── prompt/PromptTemplates.java  # 塔罗师人设与解读模板
│       │   └── service/
│       │       ├── SessionService.java      # Redis 会话读写
│       │       └── TarotAiService.java      # 组装提示词与调用模型
│       └── resources/application.yml
├── frontend/
│   ├── pics/                                # 部分小阿卡纳图片，页面暂未使用
│   ├── src/
│   │   ├── api/index.js                     # 接口封装
│   │   ├── router/index.js
│   │   ├── store/session.js                 # 占卜流程状态
│   │   └── views/
│   │       ├── home.vue                     # 首页
│   │       ├── QuestionInput.vue            # 输入问题
│   │       ├── SpreadSelect.vue             # 选择牌阵
│   │       ├── DrawResult.vue               # 抽牌与结果
│   │       ├── chat.vue                     # 解读与追问
│   │       └── cardsselect.vue              # 手动选牌页，未接入路由
│   └── vite.config.js
├── .env.example
└── CONFIG_GUIDE.md
```

## 当前限制

- 追问时只把牌阵名称和当前这句话交给模型，还没有带上牌面、上一次解读和历史对话。Redis 中目前保存牌面和模型回复，不保存用户的追问。
- 后端是流式返回，但页面会等全文收完后再分段逐字显示。
- 牌库只有 22 张大阿卡纳，牌面以文字展示。

## 使用说明

本项目仅供学习交流使用。塔罗解读由大模型生成，仅供娱乐，不能替代专业建议。
