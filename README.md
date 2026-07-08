# Stopwatch ⏱️

AI 健身教练 — 像秒表一样简单。打开即练，AI 根据你的身体参数和目标生成科学训练计划。

## 核心理念

健身 App 最大的问题不是功能不够，而是**你根本打不开它**。Stopwatch 把界面极简到只剩一个「开始」按钮，训练完成前不显示任何社交功能——先练完，再玩。

## 设计文档

| 文档 | 说明 |
|------|------|
| [v1 设计规格](docs/superpowers/specs/2026-07-03-stopwatch-v1-design.md) | 屏幕流、段位、同道鼓励、饮食解锁 |
| [实现计划](docs/superpowers/specs/2026-07-04-stopwatch-implementation-plan.md) | Android MVP 分阶段交付 |
| [设计分析日志](docs/Stopwatch-设计分析.md) | Tobias 视角设计评审与行动项（持续追加） |
| [Tobias 设计师 Skill](skills/tobias-van-schneider-perspective/) | 女娲蒸馏 · 设计思维框架（2026-07-07） |
| 设计稿 PNG | `web/assets/`（主屏 / 计划概览 / 肌肉图） |

## 技术栈

- **网页展示**：`web/` 冷白金属风展示页 + APK 下载（v0.4 起不再维护完整 Web 交互 demo）
- **Android**：Kotlin + Jetpack Compose（`android/`）— **主产品**
- AI：入门问答后 **gen-hub → DeepSeek** 生成计划（失败时回退 `PlanFactory` 本地模板）

## v0.5.1（Android）

- 训练计划 **本地持久化**（重启 App 保留计划）
- 计划页 **调整组数 / 移除动作**，自动重算时长与消耗
- 主屏 **OTA 检查更新** + **重新生成 AI 计划**
- 老用户跳过入门，直接进入主屏

## v0.4 屏幕流（Android）

`登录 → 入门问答 → AI 生成计划(loading) → 主屏(仅开始) → 计划概览 → 训练中 → 组间鼓励/休息 → 完成 → 解锁饮食`

### AI 训练计划（v0.5）

| 组件 | 路径 |
|------|------|
| App 客户端 | `android/.../ai/PlanAiClient.kt` → `POST /api/v1/stopwatch/plan` |
| gen-hub 代理 | `~/gen-hub/app/routers/stopwatch.py` + `services/stopwatch_plan.py` |
| 模型 | DeepSeek `deepseek-chat`（JSON 输出） |
| 回退 | 网络/503 时自动用 `PlanFactory` 本地模板 |

**部署 gen-hub（必做，否则 App 只能用本地模板）：**

```bash
# 在 gen-hub/.env.local 或 ~/.openclaw/.env 配置 DEEPSEEK_API_KEY
bash ~/gen-hub/deploy/cloud-run.sh
```

本地验证：

```bash
curl -X POST http://127.0.0.1:8080/api/v1/stopwatch/plan \
  -H 'Content-Type: application/json' \
  -d '{"gender":"男","age":28,"height_cm":175,"weight_kg":72,"goal":"增肌","scene":"健身房"}'
```

## 功能

- 🧠 入门采集身体参数 + 目标 + 场景 → 生成个性化训练计划（规则引擎，待接 LLM）
- ⏱ 训练中计时 + 分层揭晓（按组推进）
- 💬 组间同道鼓励（可跳过）+ 休息倒计时
- 🥗 训练完成后解锁饮食相机
- 🎖 段位按钮变色（白带起，升段动画待 P1）

## 网页展示（`web/`）

产品展示页 + gen-hub APK 下载，UI 对齐 v1 冷白金属设计。旧 Stitch 拼贴 demo 归档于 `web/_archive/`。

### 公网链接（Cloud Run，同 openclaw-showcase）

```bash
bash ~/stopwatch/web/deploy/cloud-run.sh
```

部署后公网地址（与 openclaw-showcase 同项目/区域）：

**https://stopwatch-demo-641208627683.asia-southeast1.run.app**

手机浏览器可直接打开（HTTPS，相机演示可用）。

本地含 API 代理时请用 `python3 server.py`（非裸 `http.server`），以便「检查更新」走同源 `/api/apk/latest`。

## Android（`android/`）

健身计时 MVP，已对接 gen-hub OTA。

| 项 | 路径 / 值 |
|----|-----------|
| 工程 | `~/stopwatch/android` |
| gen-hub | `https://gen-hub-641208627683.asia-southeast1.run.app` |
| 编译 debug | `cd android && ./gradlew assembleDebug` |
| **发布 OTA** | `~/stopwatch/scripts/publish-apk.sh` |

发布前在 `app/build.gradle.kts` 递增 `versionCode` / `versionName`。

```bash
# 真机当前为 debug 包时（默认）
~/stopwatch/scripts/publish-apk.sh --changelog "修复 xxx"

# 预览命令不实际上传
~/stopwatch/scripts/publish-apk.sh --dry-run --skip-build

# release（需配置 STOPWATCH_KEYSTORE 等环境变量）
~/stopwatch/scripts/publish-apk.sh --variant release --changelog "..."
```

平台总路线图：`~/gen-hub/docs/PLATFORM-ROADMAP.md`
