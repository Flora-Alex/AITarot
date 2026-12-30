# AI 塔罗牌

基于 Spring Boot、Spring AI 和 Vue 3 的塔罗占卜 Web 应用：输入问题、选择牌阵、抽牌，由大模型结合牌位和正逆位流式生成解读，并可以继续追问。

## 使用流程

1. **进入**：在首页点击「开始占卜」。
2. **输入问题**：自己填写（5～200 字），或从分类灵感中选一个。
3. **选择牌阵**：五个牌阵里选一个，页面上写着各自适合问什么。二选一要先写下 A 和 B 两个选择。可以退回去改问题，填过的还在。
4. **抽牌**：洗牌后，22 张大阿卡纳牌背朝上排成一排，自己从中挑够牌阵要的张数，挑错了可以放回，确认后依次翻开。牌的顺序和正逆位在洗牌时随机决定。这一页可以换牌面的风格，选择记在浏览器里。
5. **查看解读**：后端流式返回，页面按开场白、牌面解读、整体分析、指引与建议、结束语分段逐字显示；单张主题只有牌面解读、指引与建议、结束语三段。
6. **继续追问**：在解读下方继续提问，前端每次把问题、牌阵、牌面和之前的对话一起发给后端。后端不保存占卜数据，刷新页面后对话不保留。

### 支持的牌阵

| 牌阵 | 标识 | 张数 | 牌位 |
| --- | --- | --- | --- |
| 单张主题 | `single` | 1 | 主题 |
| 三张牌 · 时间之流 | `three-card` | 3 | 过去、现在、未来 |
| 三张牌 · 现状、阻碍、建议 | `situation-obstacle-advice` | 3 | 现状、阻碍、建议 |
| 二选一 | `two-choice` | 5 | 当前处境、A 的近期、A 的长远、B 的近期、B 的长远 |
| 爱情大十字 | `love-cross` | 5 | 自己的心情、对方的态度、彼此现在的状况、周遭的环境、关系的结果 |

## 快速开始

需要 JDK 17+、Maven、Node.js 18+，以及一个 [DeepSeek](https://platform.deepseek.com/) API Key。没有密钥时，也可以[用本机的 AI 命令行](#用本机的-ai-命令行可选)。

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
> 不要把真实密钥写进 `application.yml` 或提交到仓库。`.env` 已列入 `.gitignore`。未配置 `DEEPSEEK_API_KEY` 时后端仍会启动，但用 DeepSeek 发起解读或追问只会返回错误提示。

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端地址为 <http://localhost:8081>，默认只有本机能访问。要给别的机器用，启动时把环境变量 `SERVER_ADDRESS` 设成要监听的地址，例如 `0.0.0.0`。接口没有登录，能访问到的人都能花你的 AI 额度。

### 3. 启动前端

另开一个终端，在仓库根目录执行：

```bash
cd frontend
npm install
npm run dev
```

访问 <http://localhost:5173>。开发服务器会把 `/api` 转发到后端的 `8081` 端口。

## 用本机的 AI 命令行（可选）

默认由 DeepSeek 出解读。也可以改成调用你电脑上已经装好的 AI 命令行，这时不需要 `DEEPSEEK_API_KEY`。这个入口默认关闭，在启动后端时选择，页面上没有切换。

| `TAROT_AI_PROVIDER` | 使用的 AI | 要先准备好 |
| --- | --- | --- |
| `deepseek`（默认） | DeepSeek API | `DEEPSEEK_API_KEY` |
| `claude` | [Claude Code](https://code.claude.com/docs) | 能在终端运行 `claude`，并已登录 |
| `codex` | [Codex CLI](https://github.com/openai/codex) | 能在终端运行 `codex`，并已登录 |

```bash
cd backend
TAROT_AI_PROVIDER=claude mvn spring-boot:run
```

`TAROT_AI_PROVIDER` 和下面几项也可以写进 `backend/.env`。

> [!WARNING]
> 这个入口只给在自己电脑上运行本项目的人自己用，消耗的是你自己账号的额度。不要用个人订阅的登录给别人提供服务：Claude Code 的 [Legal and compliance](https://code.claude.com/docs/en/legal-and-compliance) 不允许用 Free、Pro、Max 等登录替自己的用户转发请求（2026-12-30 查看）。Codex 的条款请自行核对。

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `TAROT_CLAUDE_COMMAND`、`TAROT_CODEX_COMMAND` | `claude`、`codex` | 命令的名字或路径 |
| `TAROT_CLAUDE_MODEL`、`TAROT_CODEX_MODEL` | `sonnet`、`gpt-6-luna` | 型号 |
| `TAROT_CLI_TIMEOUT` | `180s` | 一次最多等多久，包括排队 |
| `TAROT_CLI_PASS_ENV` | 空 | 额外传给命令行的环境变量名，逗号分隔 |

- 命令行在一个空的临时文件夹里运行，工具、MCP 和会话保存都关闭，提示词从标准输入传入。
- 命令行只拿得到 `PATH`、`HOME`、代理设置等少数环境变量，还需要别的时，把变量名写进 `TAROT_CLI_PASS_ENV`。
- 最多同时运行 2 个，其余排队。超时、页面断开或后端停止时，命令行会被结束。
- Codex 仍会读取你自己的全局 `AGENTS.md`，里面的要求可能影响解读的写法。
- 目前只在 macOS 上试过。

## 配置

配置位于 [application.yml](backend/src/main/resources/application.yml)：

| 配置项 | 当前值 | 说明 |
| --- | --- | --- |
| `spring.ai.openai.api-key` | `${DEEPSEEK_API_KEY}` | 从环境变量或 `.env` 读取 |
| `spring.ai.openai.base-url` | `https://api.deepseek.com/` | 通过兼容 OpenAI 的接口接入 DeepSeek |
| `spring.ai.openai.chat.options.model` | `deepseek-v4-flash` | 模型名称 |
| `spring.ai.openai.chat.options.temperature` | `0.8` | 采样温度 |
| `tarot.ai.provider` | `${TAROT_AI_PROVIDER:deepseek}` | 谁来出解读，见[用本机的 AI 命令行](#用本机的-ai-命令行可选) |
| `tarot.cors.allowed-origins` | `${TAROT_CORS_ALLOWED_ORIGINS:}` | 允许哪些网站的页面直接调接口，逗号分隔，默认都不许。填了以后只认列出的来源，还要用本机的开发页面时，把 `http://localhost:5173` 也写上 |
| `server.address` | `${SERVER_ADDRESS:127.0.0.1}` | 后端监听的地址，默认只有本机能访问 |
| `server.port` | `8081` | 后端端口 |

换用其他兼容 OpenAI 接口的服务时，修改 `base-url` 和 `model` 即可。[CONFIG_GUIDE.md](CONFIG_GUIDE.md) 中提到的演示模式和 `OPENAI_*`、`DEMO_MODE` 变量在当前代码中没有实现，配置请以本页为准。

## 技术栈

| 部分 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.2.5、Spring AI 1.0.0-M5、Reactor |
| 模型 | DeepSeek，兼容 OpenAI 接口；可选本机的 Claude Code 或 Codex |
| 前端 | Vue 3、Vite 5、Pinia、Vue Router |
| 流式传输 | 后端返回 `Flux<String>`，前端用 `fetch` 读取响应流 |

## 接口

路径前缀为 `/api/tarot`，全部使用 `POST`。

| 路径 | 请求 | 响应 | 说明 |
| --- | --- | --- | --- |
| `/submit-reading` | JSON：`question`、`spread`、`cards` | 文本流 | 根据问题、牌阵和牌面生成解读 |
| `/chat` | JSON：`question`、`spread`、`cards`、`history`、`message` | 文本流 | 继续追问，`history` 是之前的对话，每条包含 `role` 和 `content` |

二选一牌阵的两个请求都要多带 `optionA`、`optionB`，各不超过 30 字。

缺问题、缺牌、牌阵不认识、张数对不上、二选一缺选项，或者追问的对话太长时，返回 400 和一句中文说明，不会调用 AI。

文本流的类型是 `text/plain`，不是 `text/event-stream`，因此不能用浏览器的 `EventSource` 接收。

## 目录结构

```text
AITarot/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/aitarot/
│       │   ├── AiTarotApplication.java
│       │   ├── config/                      # ChatClient 配置、解读来源和跨域的设置
│       │   ├── controller/TarotController.java
│       │   ├── model/
│       │   │   ├── SpreadPositionMeanings.java  # 牌阵与牌位含义
│       │   │   └── dto/                     # 请求对象
│       │   ├── prompt/PromptTemplates.java  # 塔罗师人设、解读模板、各牌阵的解读指引
│       │   └── service/
│       │       ├── TarotAiService.java      # 组装提示词与调用模型
│       │       ├── TarotRequestValidator.java  # 调用模型前检查请求
│       │       └── LocalCliService.java     # 调用本机的 AI 命令行
│       └── resources/application.yml
├── frontend/
│   ├── src/
│   │   ├── api/index.js                     # 接口封装
│   │   ├── brokenImages.js                  # 图加载失败时藏起来，联网后重新取
│   │   ├── router/index.js
│   │   ├── store/session.js                 # 占卜流程状态
│   │   ├── store/cardPack.js                # 选中的牌包
│   │   ├── styles/tap.css                   # 能点的东西共用的样式
│   │   ├── data/spreads.js                  # 牌阵清单：说明、牌位的名字和摆放位置
│   │   ├── data/tarotCards.js               # 牌库
│   │   ├── data/cardPacks.js                # 牌包清单
│   │   ├── assets/card-packs/               # 各牌包的图，一套一个文件夹
│   │   ├── components/CardDeck.vue          # 可以挑选的一排牌
│   │   ├── components/CardPackPicker.vue    # 选择牌包
│   │   ├── components/SpreadPreview.vue     # 牌阵摆法的缩小图
│   │   ├── components/BackLink.vue          # 返回上一步
│   │   ├── components/OptionFields.vue      # 二选一的两个输入框
│   │   ├── composables/useWide.js           # 判断用不用大屏的版式
│   │   └── views/
│   │       ├── Home.vue                     # 首页
│   │       ├── QuestionInput.vue            # 输入问题
│   │       ├── SpreadSelect.vue             # 选择牌阵
│   │       ├── DrawResult.vue               # 洗牌、挑牌与结果
│   │       └── Chat.vue                     # 解读与追问
│   ├── scripts/import-card-pack.mjs         # 把画好的一套牌面放进项目
│   └── vite.config.js
├── .env.example
└── CONFIG_GUIDE.md
```

## 加一套牌面

一套牌面叫一个牌包：22 张牌面加一张牌背，格式可以是 SVG、WebP、JPG 或 PNG。文件名用牌的 `id`（见 [tarotCards.js](frontend/src/data/tarotCards.js)），牌背叫 `back`。所有图的宽高比要一样。照片一类的图建议先转成 WebP，宽 800 像素左右就够。

1. 把图放进项目。脚本只复制文件名对得上的图，并列出还缺哪几张；补画了几张以后可以再跑一次，原来的会留着：

   ```bash
   cd frontend
   node scripts/import-card-pack.mjs 牌包id 画好的文件夹
   ```

2. 新的牌包要在 [cardPacks.js](frontend/src/data/cardPacks.js) 里加一项：名字、一句介绍、`ratio`（图的高除以宽）、`titled`（图里是否已经带牌名）。已经在清单里的跳过这步。

清单的顺序就是显示的顺序。没有选过的用户，默认看到第一套。22 张牌面和牌背都齐了的牌包才会显示，没齐的先不出现。

## 当前限制

- 追问时会带上之前的全部对话，最多 100 条、连同这次的话共 20000 字，超过后要开始新的占卜。
- 后端是流式返回，但页面会等全文收完后再分段逐字显示。用本机的 AI 命令行时，后端也是等全文出来才返回。
- 牌库只有 22 张大阿卡纳。

## 使用说明

本项目仅供学习交流使用。塔罗解读由大模型生成，仅供娱乐，不能替代专业建议。
