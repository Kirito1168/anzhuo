# 违章查询系统

一个基于 Android 的本地模拟违章查询与管理应用，使用 Java + SQLite 实现，包含车辆管理、违章查询、违章详情、在线缴费、消息提醒、统计分析和系统设置等功能。

> 本系统为课程实验项目，查询、缴费和通知均为本地模拟，不连接真实交管平台，不产生真实扣款。

## 一、环境要求

- Android Studio Hedgehog 2023.1.1 或更高版本
- JDK 17
- Android SDK Platform 34
- Android SDK Build-Tools 34.0.0
- Android SDK Platform-Tools
- 最低运行版本：Android 7.0（API 24）
- 编译版本：compileSdk 34 / targetSdk 34

## 二、快速开始

### 1. 解压并打开工程

先把压缩包解压到有写权限的目录，建议使用纯英文路径，例如：

```text
D:\AndroidProjects\ViolationQuery
```

不要直接在压缩包内打开工程，也不要放到 `C:\Program Files` 等无写权限目录。

用 Android Studio 打开 `ViolationQuery` 目录。

### 2. 配置 Android SDK

源码包**没有包含 `local.properties`**，因为它保存的是每个人电脑上的 SDK 绝对路径，需要在本机生成。

打开：

```text
File → Project Structure → SDK Location
```

选择自己的 Android SDK 根目录，例如 Windows：

```text
C:\Users\你的用户名\AppData\Local\Android\Sdk
```

注意选择的是 SDK 根目录，不是 `platforms` 子目录。

如果 Android Studio 仍然反复提示选择 SDK，可以在工程根目录手动新建 `local.properties`，内容示例：

Windows：

```properties
sdk.dir=C:/Users/你的用户名/AppData/Local/Android/Sdk
```

macOS：

```properties
sdk.dir=/Users/你的用户名/Library/Android/sdk
```

Linux：

```properties
sdk.dir=/home/你的用户名/Android/Sdk
```

保存后执行：

```text
File → Sync Project with Gradle Files
```

### 3. 安装缺失的 SDK 组件

打开：

```text
Tools → SDK Manager
```

确认已安装：

- Android SDK Platform 34
- Android SDK Build-Tools 34.0.0
- Android SDK Platform-Tools

如果只安装了 Android 35 或更低版本，需要补装 API 34。

### 4. 设置 Gradle JDK

打开：

```text
File → Settings → Build, Execution, Deployment → Build Tools → Gradle
```

将 Gradle JDK 设置为 **17**。如果使用 Android Studio 自带的 JBR 17，也可以直接选择。

### 5. 运行

等待 Gradle Sync 完成后，选择模拟器或真机，点击 Run。

也可以在工程根目录使用命令行构建：

Windows：

```bat
gradlew.bat assembleDebug --no-daemon
```

macOS / Linux：

```bash
./gradlew assembleDebug --no-daemon
```

生成的 APK 位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```

安装到已连接的设备：

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## 三、演示账号与数据

首次启动时，`DBHelper` 会自动创建本地数据库 `violation.db`，并写入演示数据：

- 3 辆车
- 12 条违章
- 3 条查询历史
- 2 条缴费记录
- 4 条提醒

可用演示数据：

| 车牌号 | 车架号 | 发动机号 |
|---|---|---|
| 苏A12345 | LSVAU033X92134567 | 1234567 |
| 苏B66888 | LGBH12E20HY123456 | 8877665 |
| 沪C88888 | LFV3A23C7K3012345 | 5566778 |

建议演示路线：

```text
首页 → 违章查询 → 违章详情 → 在线缴费 → 消息提醒
→ 查询历史 → 违章统计 → 车辆管理 → 系统设置
```

## 四、功能列表

1. 车辆绑定与多车辆管理：添加、编辑、删除、设为默认车辆
2. 车牌号 / 车架号 / 发动机号三种方式查询
3. 违章结果列表与违章详情
4. 微信 / 支付宝模拟支付
5. 缴费记录与查询历史
6. 违章到期提醒与扣分预警
7. 系统通知栏提醒
8. 违章数量、扣分、罚款统计
9. 提醒开关与扣分阈值设置
10. 关于软件页面

## 五、工程结构

```text
ViolationQuery/
├─ app/src/main/java/com/example/violationquery/
│  ├─ activity/   页面与底部导航
│  ├─ adapter/    ListView 适配器
│  ├─ model/      车辆、违章、提醒、缴费、查询记录实体
│  ├─ db/         DBHelper 建库建表、DBManager 数据访问
│  └─ util/       时间、校验、通知、SharedPreferences 工具
├─ app/src/main/res/
│  ├─ layout/     页面与列表项布局
│  ├─ drawable/   背景与标签样式
│  ├─ values/     颜色、字符串、主题
│  └─ menu/       菜单资源
├─ gradle/wrapper/  Gradle Wrapper
├─ gradlew / gradlew.bat
├─ build.gradle
├─ settings.gradle
└─ README.md
```

## 六、数据说明

- 数据保存在应用私有目录的 SQLite 数据库 `violation.db` 中，不依赖服务器。
- 首次安装会自动生成演示数据；卸载重装会恢复初始演示数据。
- 当前数据库版本为 `DB_VERSION = 1`。如果以后修改表结构并升级版本，`onUpgrade()` 会删除旧表并重新建表，旧数据会丢失。
- 查询时 `simulateQuery()` 会模拟从交管平台拉取新违章，每辆车最多新增到 6 条，因此重复查询会改变结果。
- 删除车辆会删除该车的违章和提醒，但历史缴费记录会保留。
- 演示数据中的日期是固定日期，时间久了会显示“已逾期”，到期提醒也可能不再生成。如果需要长期演示，可以把种子数据日期改为相对当前日期的写法。

## 七、常见问题

### 1. 打开工程提示选择 SDK

这是正常现象。源码包不包含 `local.properties`，按“配置 Android SDK”一节选择自己的 SDK 根目录，或手动创建 `local.properties`。

### 2. 提示 `The SDK path is not readable`

检查：

- 选择的是 SDK 根目录，不是 `platforms` 子目录
- SDK 目录下存在 `platforms/android-34/android.jar`
- SDK 目录下存在 `build-tools/34.0.0/aapt2.exe`
- 当前用户对 SDK 目录有读取权限

缺少组件时，用 SDK Manager 安装 Android SDK Platform 34 和 Build-Tools 34.0.0。

### 3. Gradle Sync 失败

优先检查：

- Gradle JDK 是否为 17
- Android Studio 版本是否支持 AGP 8.1.4
- 工程路径是否包含中文、空格或特殊符号
- 是否能正常访问 Gradle 和 Maven 依赖源

工程使用 Gradle 8.2，Wrapper 已随源码包提供。

### 4. 模拟器没有系统镜像

在 Android Studio 的 Device Manager 中创建 Android 14（API 34）x86_64 模拟器，或连接 Android 7.0 以上真机运行。

## 八、说明

本项目仅用于课程实验和功能演示。源码包不包含以下本机文件：

- `local.properties`
- `.idea/`
- `.gradle/`
- `build/`
- `app/build/`
- `*.iml`

这些文件会在导入工程后由 Android Studio 自动生成。
