# Stopwatch ⏱️

AI 健身教练 — 像秒表一样简单。打开即练，AI 根据你的身体参数和目标生成科学训练计划。

## 核心理念

健身 App 最大的问题不是功能不够，而是**你根本打不开它**。Stopwatch 把界面极简到只剩一个「开始」按钮，训练完成前不显示任何社交功能——先练完，再玩。

## 技术栈

- **网页演示**：`web/` 纯 HTML/CSS/JS（对齐 Android MVP UI）
- **Android**：Kotlin + Jetpack Compose（`android/`）
- AI（规划中）：智谱 GLM / DeepSeek（训练计划 + 饮食识别）

## 功能

- 🧠 根据体脂率/身高/体重/年龄/性别 + 目标（塑形/增肌/减脂）+ 场景（街头/健身房/居家）生成分批次训练计划
- 📷 拍照识别食物，分析营养摄入
- 🔄 周期性更新身体数据，自动调整计划
- 🗺️ 健身地图标注 / 🤝 找搭子 / 🏪 商家 / 🛒 商城（训练完成后解锁）

## 网页演示（`web/`）

iPhone / 桌面浏览器可打开的 MVP 演示，复刻 Android 0.2.0 交互：

- 训练计时 + 写死计划列表
- 练完解锁「饮食」「我的」
- 浏览器相机预览（`getUserMedia`）
- 「我的」页查询 gen-hub Android 最新版本（可跳转 APK）

```bash
cd ~/stopwatch/web && python3 -m http.server 8765
# 浏览器打开 http://localhost:8765
# 局域网手机：http://<本机IP>:8765
```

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
