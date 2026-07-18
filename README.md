# LiPassVault

基于 Android 原生开发的本地密码管理应用。

## 项目简介

LiPassVault 是一款轻量级的 Android 密码管理工具，帮助用户安全地存储和管理各类账号密码信息。所有数据本地存储在设备 SQLite 数据库中，无需联网即可使用，保障用户隐私安全。

## 技术栈

| 类别 | 技术 |
|------|------|
| 开发语言 | Java |
| 构建工具 | Gradle |
| 项目架构 | Android 原生 (Activity + SQLite) |
| 数据存储 | SQLite (DBHelper) |
| 架构模式 | MVVM (ViewModel + Repository) |

## 项目结构

```
lipassvault/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/lipassvault/
│   │   │   │   ├── Account.java                 # 账号数据模型
│   │   │   │   ├── AccountListActivity.java     # 账号列表页面
│   │   │   │   ├── AccountRepository.java       # 数据仓库层
│   │   │   │   ├── AccountViewModel.java        # ViewModel 层
│   │   │   │   ├── AddAccountActivity.java      # 添加账号页面
│   │   │   │   ├── ClickUtils.java              # 点击工具类
│   │   │   │   ├── DBHelper.java                # 数据库帮助类
│   │   │   │   ├── DoubleClickDetector.java     # 双击检测器
│   │   │   │   └── FileUtils.java               # 文件工具类
│   │   │   ├── res/                             # 资源文件
│   │   │   │   ├── drawable/                    # 图片资源
│   │   │   │   ├── layout/                      # 布局文件
│   │   │   │   ├── menu/                        # 菜单资源
│   │   │   │   ├── mipmap-*/                    # 应用图标
│   │   │   │   └── values/                      # 样式与字符串资源
│   │   │   └── AndroidManifest.xml              # 应用清单文件
│   │   ├── androidTest/                         # Android 测试
│   │   └── test/                                # 单元测试
│   ├── build.gradle                             # 模块构建配置
│   └── proguard-rules.pro                       # 代码混淆规则
├── gradle/                                      # Gradle 配置
├── build.gradle                                 # 项目级构建配置
└── .gitignore                                   # Git 忽略文件
```

## 功能模块

| 模块 | 说明 |
|------|------|
| 账号列表 | 展示所有已保存的账号信息 |
| 添加账号 | 新增账号密码条目 |
| 本地存储 | 基于 SQLite 的本地数据持久化 |
| MVVM 架构 | 使用 ViewModel + Repository 模式分离数据与 UI 逻辑 |

## 快速开始

### 环境要求

- Android Studio (建议最新版本)
- JDK 8 或更高版本
- Android SDK

### 运行步骤

1. 克隆项目到本地：

```bash
git clone https://github.com/jiuyunzhaoxi/lipassvault.git
```

2. 使用 Android Studio 打开项目。

3. 同步 Gradle 依赖。

4. 连接 Android 设备或启动模拟器。

5. 点击 Run 按钮运行应用。

## 构建与打包

```bash
# 构建 Debug 包
./gradlew assembleDebug

# 构建 Release 包
./gradlew assembleRelease
```

## 注意事项

- 项目目前处于开发初期阶段，部分功能可能尚未完善
- 所有数据存储在本地设备，卸载应用会导致数据丢失，请提前备份
- 如需修改应用配置，请编辑 `app/src/main/AndroidManifest.xml`



