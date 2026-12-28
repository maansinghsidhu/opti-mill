# OptiMill — 精准瞳距与镜架尺（简体中文）

**OptiMill** (`com.northfield.optimill`) 是由 **Northfield Software LTD** 开发的一款离线优先的光学瞳距（PD）、渐进片配镜高度和 ANSI 镜架适配测量应用，旨在为用户网购或定制眼镜提供临床级的精确度。

## 核心功能
- **卡片宽度透视锁定：** 平面毫米级缩放，支持以任意 ISO/IEC 7810 ID-1 卡片（`85.60 毫米`）、参考硬币（`24.26 毫米`）或 `50.00 毫米` 直尺进行校准，并具备透视倾斜补偿功能。
- **6倍放大瞳孔双放大镜：** 用于对齐右眼（OD）、左眼（OS）和鼻梁中心的交互式分割 Compose `Canvas` 十字线，配备 `0.5 毫米` 游标刻度、触觉反馈以及 `0.1 毫米` 精密 D 垫微调。
- **渐进配镜高度与 ANSI 镜架适配实验室：** 测量下缘配镜高度、镜架 PD（`A + DBL`）、单眼移心量及临床适配判定。
- **零账号离线处理与照片选择器导入：** 所有核心 PD 和镜架适配计算均在本地运行，无需登录、无广告、无付费墙。
- **OptiMill Pro (Google Play Billing v8)：** 解锁 Gemini 2.5 Flash 处方与镜腿钢印多模态 OCR、无限家庭光学档案、品牌配镜师 PDF 导出、自定义阅读距离汇聚预设以及可选的租户隔离云端档案库同步。

## 架构与构建
- **语言与 UI：** Kotlin、Jetpack Compose、Material 3（`Precision Optometry Lab` 配色方案、表格数字）、Jetpack Glance 桌面小部件。
- **持久化：** Room (`exportSchema = true`) + DataStore Preferences。
- **云端与人工智能（可选 / Pro）：** Firebase AI Logic (`gemini-2.5-flash`)、Google Credential Manager + 多租户 Firebase Auth (`opti-mill-v4zb0`)、命名 Cloud Firestore (`opti-mill`)。
- **SDK 目标：** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17。
