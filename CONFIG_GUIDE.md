# ⚙️ AI塔罗配置指南

## 🌟 默认：演示模式

项目默认开启 `demo-mode`，无需配置任何API Key即可测试！

演示模式特点：
- ✅ 无需API Key
- ✅ 自动模拟塔罗解读
- ✅ 保持流式输出体验
- ✅ 可以测试完整流程

---

## 🚀 切换到真实AI模式

### 方式1：环境变量配置（推荐）

Windows (cmd):
```cmd
set OPENAI_API_KEY=你的真实API_KEY
set OPENAI_BASE_URL=https://api.openai.com
set DEMO_MODE=false
mvn spring-boot:run
```

Windows (PowerShell):
```powershell
$env:OPENAI_API_KEY="你的真实API_KEY"
$env:OPENAI_BASE_URL="https://api.openai.com"
$env:DEMO_MODE="false"
mvn spring-boot:run
```

### 方式2：修改配置文件

编辑 `backend/src/main/resources/application.yml`:
```yaml
spring:
  ai:
    openai:
      api-key: 你的真实API_KEY
      base-url: https://api.openai.com  # 可换为国内镜像
      chat:
        options:
          model: gpt-4  # 或 gpt-3.5-turbo

app:
  tarot:
    demo-mode: false  # 关闭演示模式
```

---

## 🌍 国内访问方案

如果你在中国，可以使用第三方镜像源：

```yaml
spring:
  ai:
    openai:
      api-key: 你的API_KEY
      base-url: https://api.moonshot.cn  # 示例地址
      chat:
        options:
          model: gpt-4
```

常用镜像：
- OpenAI官方：`https://api.openai.com`
- 国内中转：查找可信的第三方服务

---

## 🔑 获取OpenAI API Key

1. 访问 https://platform.openai.com
2. 注册/登录账号
3. 进入 API Keys - Create new secret key
4. 复制生成的key

---

## ✅ 检查是否启用了真实AI

后端启动时查看控制台输出：
- **演示模式**: 无特殊提示，AI回复使用模板
- **真实模式**: 会尝试连接API并返回真实AI内容

---

## 🔙 切回演示模式

任何时候只需设置：
```yaml
app:
  tarot:
    demo-mode: true  # 开启演示模式
```

或者不设置任何API Key，系统会自动使用演示模式。
