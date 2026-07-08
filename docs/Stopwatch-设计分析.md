# Stopwatch · 设计分析日志

> 设计评审归档。每次对 Stopwatch 做设计/产品分析时，在文末 **追加新章节**（勿覆盖历史条目）。  
> 评审框架默认：**Tobias van Schneider** 视角（WHY → meaning before aesthetics → influence audit）。

---

## 文档约定

| 项 | 说明 |
|----|------|
| 追加位置 | 本文最底部，新章节按时间倒序或正序均可；**当前采用正序（旧在上、新在下）** |
| 章节标题 | `## YYYY-MM-DD · 主题` |
| 必含字段 | 评审视角 · 依据材料 · 结论摘要 · 详细分析 · 行动项 |
| 设计稿路径 | `~/stopwatch/docs/superpowers/specs/` · `~/stopwatch/web/assets/` · Android `ui/` |

---

## 2026-07-08 · v1 设计稿审查（Tobias van Schneider）

**评审视角**：Tobias van Schneider（DESK / meaning before aesthetics / design is influence）  
**依据材料**：

- 设计文档：`~/stopwatch/docs/superpowers/specs/2026-07-03-stopwatch-v1-design.md`
- Stitch 稿：`~/stopwatch/web/assets/main-screen.png`、`plan-overview.png`、`body-model.png`
- Brainstorm：`~/stopwatch/.superpowers/brainstorm/183963-1783088764/content/`
- 实现参考：`~/stopwatch/android/.../EmbossedStartButton.kt`、`ui/theme/Color.kt`

### 结论摘要

产品 WHY **「像秒表一样打开即练」** 清晰且诚实；主屏与同道闭环有 meaning。主要风险是 **视觉 grammar 不统一**、**计划概览信息密度与主屏叙事冲突**、**v1 功能 scope 过大**（饮食模块过早进入 v1）。

| 屏幕 | 故事 | 视觉 | 优先级 |
|------|------|------|--------|
| 主屏 | ★★★★★ | ★★★★☆ | 守住极简，不加 streak/预览 |
| 计划概览 | ★★★☆☆ | ★★★☆☆ | 统一 CTA；降噪三环 |
| 肌肉图 | ★★★★☆ | ★★★☆☆ | 与概览卡片共用 token |
| 升段动画 | ★★★★☆ | ★★★☆☆ | 默认 ≤6s；空数据缩短 |
| 饮食模块（v1） | ★★☆☆☆ | — | 建议推迟至 v1.1 |

### 详细分析

#### 1. 故事层（WHY）

- **核心差异化**：单按钮主屏 + 同道鼓励闭环 + 腰带升段——比 dashboard 型健身 App 有灵魂。
- **「练完再解锁饮食」**：intentional influence，非 dark pattern；建议在 onboarding 明示 WHY。
- **Death Stranding 式连接**：概念强，但 UI 上需让「帮下一个人」比功能清单更可见。

#### 2. 视觉系统（Meaning before aesthetics）

**做得对：**

- 主屏仅圆形浮雕「开始」+ 留白，与产品定位一致。
- 浮雕按钮（radial gradient + shadow）服务「物理秒表启动键」隐喻，非空 neumorphism。

**问题：**

- 文档/脑暴中 **暖瓷白** 与 **冷白金属 #EDEFF2** 并存；主屏偏冷灰，计划概览偏暖 beige。
- **Primary CTA 不一致**：主屏 = 圆形浮雕；计划概览 = 黑色 pill「确认开始 ▶」——像两个 App。
- brainstorm 曾保留赛博霓虹/冰瓷科技分支，易造成 identity 漂移。

**色板参考（当前实现）**：

```text
MetallicLight #EDEFF2 · MetallicMid #E8EAED · TextPrimary #1A1A1A
```

#### 3. 屏幕级评审

**主屏**

- 保持「空无一物」； resist 加连续打卡、计划预览。
- pulse 微动可保留，勿过度。

**计划概览**

- 功能合理（练前确认），但信息密度高，削弱「秒表简单」。
- 三环统计应更 quiet；列表卡片与 tag pill 偏 generic fitness template。
- 须与主屏统一 CTA grammar。

**肌肉图**

- 线稿 + 红色 heatmap 清晰；与概览卡片圆角/阴影 token 应对齐。

**升段动画（spec：14–16s）**

- 概念（汗滴汇聚 → 段位变色）有 meaning；无社区/个人数据时易成 hollow spectacle。
- Skip 须显眼、无 guilt；空数据场景应缩短而非硬播。

**组间同道鼓励**

- Loop 设计好；注意 rest 屏内点赞/关注/自拍三连的 social pressure。
- Skip 与 📷 同级可见；自拍发布前加 preview（ethics line）。

#### 4. Scope（v1 vs v1.1）

训练流 + 饮食 + AI 食谱 + 能量环 + 漫画 + 同道圈——v1 过宽。  
建议 **v1 只 ship 训练 + 同道 + 腰带**；饮食在「🥗 解锁」后 teaser/占位即可。

#### 5. 操纵审计（Design is influence）

| 机制 | 判定 | 备注 |
|------|------|------|
| 练完解锁饮食 | ✅ intentional | 强化主故事 |
| 组间自拍邀请 | ⚠️ 需克制 | Skip 同级；preview 再发 |
| 升段长动画 | ⚠️ 可跳过 | 默认时长宜缩短 |
| 段位颜色按钮 | ✅ 好 | progress 绑在日常触点 |

### 行动项（优先级）

1. **P0** — 统一 primary button grammar（浮雕圆形 OR 一种 pill，全 App 一致）
2. **P0** — 锁死色温 token（暖瓷 OR 冷金属，写入 `Color.kt`，禁止混用）
3. **P1** — 计划概览降噪：三环缩小、CTA 与主屏同形
4. **P1** — 升段动画默认 ≤6s；无数据路径单独缩短
5. **P2** — v1 饮食 UI 最小化，完整模块挪 v1.1
6. **P2** — onboarding 写清「先练后吃」WHY

### Tobias 原话要点（压缩）

> WHY 已经对了。危险在于计划概览和 v1 功能清单正在把「秒表简单」稀释成「全能健身 super-app」。  
> 每一屏都问：这是在帮用户按下「开始」，还是在帮产品经理勾选 feature？

---

<!-- 下次分析从此行下方追加新章节 -->
