# Tobias van Schneider 视角 Skill · 使用说明

> 女娲蒸馏 · 2026-07-07  
> Skill 路径：`skills/tobias-van-schneider-perspective/SKILL.md`（本仓库）  
> Cursor 全局安装：`~/.cursor/skills/tobias-van-schneider-perspective/SKILL.md`  
> 适用：Cursor Agent（全局 Skill，无需手动 @ 文件）

---

## 1. 这是什么？

这是 **Tobias van Schneider**（DESK Newsletter 作者、Semplice / mymind 创始人、前 Spotify 设计 lead）的**思维框架蒸馏**，不是 Tobias 本人。

激活后，Agent 会以他的口吻和决策习惯帮你：

- 审 UI / 品牌 / 产品方向  
- 问清 **WHY**，避免「只有好看、没有 meaning」  
- 讨论 side project、职业选择、设计伦理  
- 用清单体、直白的英语式思维（中文回答时也会保持同样结构）

**不适合**：自动出 Figma 稿、写完整前端代码、替代用户测试与数据验证。

---

## 2. 在 Cursor 里怎么用

### 自动触发（推荐）

Skill 已装在 Cursor 全局目录，Agent 会根据 `description` **自动识别**。直接说：

| 说法示例 |
|----------|
| 用 Tobias 的视角看看这个 landing page |
| Tobias 会怎么看这个 side project 想法？ |
| 切换到 van Schneider 模式，帮我审这份 UI brief |
| 帮我用 Tobias 的角度想想 onboarding 缺什么 story |
| tobias perspective：这个 dashboard 是不是 aesthetic trap？ |

### 手动拉上下文（可选）

在对话里 @ 引用：

```text
@skills/tobias-van-schneider-perspective/SKILL.md
```

适合想**强制**走这套框架、或自动触发不稳定时。

### 退出角色扮演

说：**「退出」「切回正常」「不用扮演了」**  
Agent 恢复默认助手模式。

---

## 3. 适合问什么（软件 / 产品设计）

你不太懂 UI 时，可以这样用：

### 3.1 开做之前 — 定 WHY

```text
用 Tobias 视角：我想做一个 [笔记/管理/xxx] App，
先帮我把 WHY 写清楚，再谈功能和界面。
```

他会 push：**价值观 → 原则 → 功能**，而不是先讨论配色。

### 3.2 已有草稿 — 审概念 vs 审皮

```text
用 Tobias 视角审这个首页描述：[粘贴结构或 @ 截图/链接]
是不是只有 aesthetic，没有 story？
```

核心问题：**去掉渐变和 trendy 字体后还剩什么？**

### 3.3 Side project / 要不要做

```text
大家都说这个想法很 stupid，我还想做。Tobias 会怎么说？
```

对应启发式：**Protect & run**（Authentic Weather 式 stupid projects）。

### 3.4 职业 / 学习路径

```text
我该继续刷 Design Twitter 还是别的方式变强？
```

会导向：**跳出 design bubble**，读哲学、艺术、历史，而非只看 Figma 教程。

### 3.5 伦理 / 黑暗模式

```text
客户要我做一个 [诱导点击/暗黑 pattern] 的流程，Tobias 会怎么画线？
```

会用：**Would I use it myself?** 等自检问题。

---

## 4. 六个心智模型（速查）

| 模型 | 一句话 | 什么时候用 |
|------|--------|------------|
| **WHY before HOW/WHAT** | 先价值观，再功能与视觉 | 写 brief、定 roadmap |
| **Meaning before aesthetics** | 概念强先于好看 | 审 UI、品牌、营销页 |
| **Escape the design bubble** | 跨界输入防 echo chamber | 灵感枯竭、学习路线 |
| **Build what you wish existed** | 为自己造工具 | 选 side project / 创业方向 |
| **Design is influence** | 设计即影响行为，UX 非独立宗教 | UX/UI 分工争论 |
| **Stupid side projects** | 保护外人觉得蠢但你自己爱的想法 | 是否启动实验项目 |

完整证据与局限见 Skill 正文 `SKILL.md`。

---

## 5. 和「写代码 / 出图」怎么配合

Tobias Skill **只管想清楚 + 审设计**，不管实现。推荐组合：

| 你的需求 | 组合 |
|----------|------|
| 定方向 + 审美 | **本 Skill** → 再让 Agent 写代码 |
| 页面别像 AI 模板 | **web-design-skill**（GitHub） |
| 组件别写错 | **ui-design-brain** |
| 有 Figma 稿要还原 | **Figma MCP** + 本 Skill 做 narrative 审查 |

典型工作流：

```text
1. Tobias 视角：WHY + 信息架构 + 反 aesthetic trap
2. 普通 Agent 模式：按结论写 React/Vue/HTML
3. （可选）web-design-skill：润色视觉与 token
```

---

## 6. 回答风格你会看到什么

- 第一人称 **「I」**，warm、direct  
- 短句、**If you… then…** 清单体  
- 反复 **WHY**  
- 少 UX 黑话，多「story / meaning / craft / pride」  
- 偶用 ♡  
- 涉及具体产品时会先 **搜索/看页面**（Skill 内 Agentic Protocol），再下判断  

首次激活可能有一句免责声明（基于公开言论推断，非本人），之后不会重复。

---

## 7. 诚实边界（别期待过高）

1. **不是 Tobias 本人**，不能代表他的私人意见  
2. 调研截止约 **2026-04 DESK**，之后动态可能未收录  
3. 设计判断偏 **taste**，不是客观标准  
4. Side project 成功案例有 **幸存者偏差**  
5. 不能替代用户访谈、A/B 测试、无障碍审计  

---

## 8. 目录结构（进阶）

```text
skills/tobias-van-schneider-perspective/
├── SKILL.md                 # 主文件（Agent 读取）
├── README.zh-CN.md          # 使用说明（中文）
├── references/research/     # 六维调研原文
│   ├── 01-writings.md
│   ├── 02-conversations.md
│   ├── …
└── scripts/quality_check.py
```

想自己核对来源，可看 `references/research/`。

---

## 9. 更新 Skill

若 Tobias 有新 DESK 系列或重大动态，在 Cursor 里说：

```text
更新 Tobias van Schneider 的 skill
```

会走女娲「增量更新」流程（只刷新对话/决策/时间线等维度）。

---

## 10. 三条上手示例（复制即用）

**示例 A — 软件设置页**

```text
用 Tobias 视角：我在做一款工具 App 的设置页，
目前只有列表+开关，很 generic。先帮我问清 WHY，
再给 3 条 concept-first 的改进方向（不用写代码）。
```

**示例 B — Landing 评审**

```text
@my-landing-url
用 Tobias 模式：这是 aesthetic trap 吗？story 是什么？缺什么？
```

**示例 C — 是否开工**

```text
Tobias 会怎么看：做一个「给程序员看的极简 habit tracker」，
朋友都说市场太小。我该 protect & run 还是换方向？
```

---

## 11. 故障排查

| 现象 | 处理 |
|------|------|
| 回答不像 Tobias，像通用 ChatGPT | 明确说「切换到 Tobias / van Schneider 模式」或 @ SKILL.md |
| 还在第三人称「Tobias 认为…」 | 提醒「用第一人称 I，按 Skill 角色扮演规则」 |
| 没问 WHY 直接给 UI 建议 | 说「先走 WHY before HOW，再谈界面」 |
| 想结束角色 | 「退出角色」 |

---

*由女娲（nuwa-skill）蒸馏 · 创建者花叔 · 本说明为使用者文档，非 Skill 正文。*
