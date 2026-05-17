🍅 Minimalist Pomodoro - 多功能简约番茄钟
Android Version
Kotlin
Jetpack Compose
License

一款基于 Jetpack Compose 构建的 Android 原生番茄钟应用。采用极简主义设计，专注于提供无干扰的时间管理体验，帮助学生、程序员和自由职业者提升专注力。

✨ 核心特性
⏱️ 灵活的计时系统
标准番茄工作法（25分钟专注 + 5分钟短休 + 15分钟长休）
支持完全自定义各阶段时长（1-120分钟）
锁屏/后台稳定运行（基于 Foreground Service）
📝 任务管理
快速创建任务并绑定番茄钟
预估番茄数与实际完成数追踪
任务状态管理（待办/进行中/已完成）
📊 数据统计
今日专注数据概览
周/月度专注时长柱状图分析
详细的历史会话记录
🔔 智能提醒
阶段切换通知推送（支持快捷操作）
多种内置提示音效与震动反馈
🎨 极简设计
Material Design 3 规范
支持深色/浅色模式自动切换
多种预设主题色可选
📸 界面预览
(请在此处替换为实际的 APP 截图)

计时器主页	任务列表	数据统计	设置中心
<img src="docs/images/screenshot_timer.png" width="200"/>	<img src="docs/images/screenshot_tasks.png" width="200"/>	<img src="docs/images/screenshot_stats.png" width="200"/>	<img src="docs/images/screenshot_settings.png" width="200"/>
🛠️ 技术栈
本项目采用现代 Android 开发推荐架构（Modern Android Development）：

语言: Kotlin
UI 框架: Jetpack Compose + Material Design 3
架构模式: MVVM + Clean Architecture
异步处理: Kotlin Coroutines + Flow
依赖注入: Hilt
本地存储: Room Database + DataStore
后台任务: Foreground Service + NotificationCompat
图表库: Vico (用于统计图表)
📂 项目结构
app/src/main/java/com/example/pomodoro/
├── data/               # 数据层
│   ├── local/          # Room 数据库、DAO、Entity
│   └── repository/     # Repository 接口实现
├── domain/             # 领域层
│   ├── model/          # 核心业务模型
│   └── usecase/        # 业务逻辑用例
├── presentation/       # 表现层 (UI)
│   ├── timer/          # 计时器模块
│   ├── task/           # 任务管理模块
│   ├── stats/          # 统计图表模块
│   ├── settings/       # 设置模块
│   └── theme/          # Compose 主题、颜色、排版
├── service/            # 后台服务 (Foreground Service)
├── notification/       # 通知管理
└── di/                 # Hilt 依赖注入模块
🚀 快速开始
环境要求
Android Studio Iguana (2023.2.1) 或更高版本
JDK 17
Android SDK API 34
编译运行
克隆项目到本地：
git clone https://github.com/yourusername/minimalist-pomodoro.git
使用 Android Studio 打开项目。
等待 Gradle 同步完成。
连接 Android 设备或启动模拟器（要求 Android 8.0+）。
点击 Run 'app' (Shift + F10) 编译并运行。
🤝 贡献指南
欢迎提交 Issue 和 Pull Request！

Fork 本仓库
创建你的特性分支 (git checkout -b feature/AmazingFeature)
提交你的修改 (git commit -m 'Add some AmazingFeature')
推送到分支 (git push origin feature/AmazingFeature)
开启一个 Pull Request
📄 开源协议
本项目基于 MIT License 协议开源。
