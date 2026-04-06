# 电子宠物 App - 项目说明

## 项目结构

```
PetApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/yourcompany/petapp/
│   │   │   ├── data/
│   │   │   │   ├── database/         # Room 数据库
│   │   │   │   │   ├── Converters.kt
│   │   │   │   │   └── PetDatabase.kt
│   │   │   │   ├── models/           # 数据模型
│   │   │   │   │   └── Models.kt
│   │   │   │   └── repository/       # 数据仓库
│   │   │   │       └── Repositories.kt
│   │   │   ├── domain/               # 业务逻辑
│   │   │   │   └── PetBehaviorSystem.kt
│   │   │   ├── di/                   # 依赖注入
│   │   │   │   └── AppModule.kt
│   │   │   ├── ui/
│   │   │   │   ├── navigation/       # 导航
│   │   │   │   │   └── PetAppNavigation.kt
│   │   │   │   ├── screens/          # UI 界面
│   │   │   │   │   ├── AdoptionScreen.kt
│   │   │   │   │   ├── HomeScreen.kt
│   │   │   │   │   └── ShopScreen.kt
│   │   │   │   ├── theme/            # 主题
│   │   │   │   │   └── Color.kt
│   │   │   │   └── viewmodel/        # ViewModel
│   │   │   │       ├── AdoptionViewModel.kt
│   │   │   │       ├── HomeViewModel.kt
│   │   │   │       └── ShopViewModel.kt
│   │   │   ├── worker/               # 后台任务
│   │   │   │   └── PetUpdateWorker.kt
│   │   │   ├── MainActivity.kt       # 主活动
│   │   │   └── PetApplication.kt     # Application
│   │   ├── res/values/               # 资源文件
│   │   │   ├── colors.xml
│   │   │   ├── strings.xml
│   │   │   └── themes.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
│       └── gradle-wrapper.properties
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## 如何在 Android Studio 中打开

1. **打开项目**
   - 启动 Android Studio
   - 选择 "Open" 或 "File > Open"
   - 选择 `PetApp` 文件夹

2. **同步 Gradle**
   - Android Studio 会自动同步 Gradle
   - 如果没有，点击 "Sync Project with Gradle Files"

3. **运行项目**
   - 连接 Android 设备或启动模拟器
   - 点击 "Run" 按钮 (绿色三角形)
   - 选择目标设备

## 系统要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17
- Android SDK 35
- 最低支持 Android 8.0 (API 26)

## 技术栈

| 组件 | 技术 |
|------|------|
| 开发语言 | Kotlin |
| UI 框架 | Jetpack Compose |
| 架构模式 | MVVM + Clean Architecture |
| 依赖注入 | Hilt |
| 数据库 | Room |
| 异步处理 | Coroutines + Flow |
| 导航 | Navigation Compose |
| 后台任务 | WorkManager |

## 游戏功能

### 宠物类型
- 🐱 猫咪
- 🐕 小狗
- 🐰 兔子
- 🐹 仓鼠
- 🐦 小鸟

### 房间类型
- 客厅
- 卧室
- 厨房
- 浴室
- 书房
- 游乐室

### 宠物状态
- 饥饿度 (0-100)
- 口渴度 (0-100)
- 清洁度 (0-100)
- 精力值 (0-100)
- 快乐度 (0-100)
- 健康度 (0-100)

### 互动操作
- 喂食
- 喂水
- 清洁
- 玩耍
- 睡觉
- 吃药

### 商店物品
- 食物 (普通、高级、豪华)
- 饮料 (清水、果汁)
- 药品 (普通药、高级药)
- 玩具 (球、玩具老鼠)
- 清洁用品 (香皂、洗发水)

## 游戏机制

### 状态衰减 (每小时)
- 饥饿：-15
- 口渴：-20
- 清洁：-10
- 精力：-12 (活动) / +30 (睡眠)

### 等级系统
- 每级需要经验值 = 等级 × 100
- 喂食获得 10 经验
- 玩耍获得 20 经验
- 升级奖励：健康 +10

### 心情系统
- 健康 < 30 → 生病
- 饥饿 < 20 → 饥饿
- 口渴 < 20 → 口渴
- 精力 < 20 → 困倦
- 快乐 > 80 且精力 > 60 → 兴奋
- 快乐 > 60 → 开心
- 快乐 < 40 → 难过

## 常见问题

### 1. Gradle 同步失败
- 检查网络连接
- 尝试使用代理或镜像源
- 更新 Android Studio 到最新版本

### 2. 无法找到 Git Bash (Windows)
- 安装 Git for Windows
- 设置环境变量 `CLAUDE_CODE_GIT_BASH_PATH`

### 3. 模拟器性能问题
- 启用硬件加速 (Intel HAXM 或 AMD SVM)
- 增加模拟器 RAM 分配
- 使用较低分辨率

## 后续扩展建议

1. **动画效果**
   - 使用 Lottie 添加宠物动画
   - 添加状态变化过渡动画

2. **音效系统**
   - 添加背景音乐
   - 添加互动音效

3. **存档系统**
   - 云存档功能
   - 数据备份/恢复

4. **社交功能**
   - 拜访好友的宠物
   - 宠物排行榜

5. **更多宠物**
   - 解锁稀有宠物
   - 宠物繁殖系统

6. **房间装饰**
   - 购买家具
   - 自定义房间布局

## 许可证

本项目仅供学习和个人使用。
