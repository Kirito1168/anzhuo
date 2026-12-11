# 车辆违章查询与缴费系统（Android）

一个完全本地运行的安卓车辆违章管理 App：绑定车辆、查询违章、模拟缴费、消息提醒、统计与记分保养。
使用 **Java + SQLite** 实现，界面遵循 **TDesign** 视觉规范，启动页用 **Google Filament** 真实渲染 3D 车模。

> 本项目为课程大作业，违章数据、支付与通知均为本地模拟，**不连接真实交管平台，不产生真实扣款**。

| 项目信息 | 值 |
|---|---|
| 页面数量 | 21 个 Activity（含 1 个底部导航基类） |
| 数据库 | SQLite，`violation.db`，8 张表，`DB_VERSION = 2` |
| 代码规模 | 约 9500 行（Java 5100 + XML 4400） |
| 最低版本 | Android 7.0（API 24） |
| 编译 / 目标版本 | compileSdk 34 / targetSdk 34 |
| 构建工具 | Gradle 8.2 + AGP 8.1.4 + JDK 17 |

## 一、界面预览

| 启动页（3D） | 首页 | 违章查询 | 违章统计 |
|---|---|---|---|
| ![启动页](模拟器验证截图/01_启动页_3D.png) | ![首页](模拟器验证截图/04_首页.png) | ![查询](模拟器验证截图/05_违章查询.png) | ![统计](模拟器验证截图/15_违章统计.png) |

全部 21 张截图见 [`模拟器验证截图/`](模拟器验证截图)，按页面顺序命名（01–21）。

## 二、功能模块

| 模块 | 页面 | 主要功能 |
|---|---|---|
| 框架与首页 | 启动页、首页、系统设置、关于 | 3D 车模环绕、功能入口九宫格、未读角标、提醒开关与预警阈值 |
| 账户与车辆档案 | 登录、注册、我的、车辆列表、新增车辆、车辆详情 | 注册即登录、记住登录态、表单校验、车辆增删改查、设为默认、年检/保险倒计时 |
| 违章查询与记录 | 违章查询、违章列表、违章详情、查询历史 | 车牌 / 车架号 / 发动机号三种查询、空状态、状态筛选、查询历史留存 |
| 缴费与消息 | 在线缴费、缴费记录、消息中心 | 模拟微信/支付宝支付、事务写回、按类型筛选、已读标记、生成预警、系统通知 |
| 统计与记分保养 | 违章统计、驾驶证记分、加油保养 | 四项总指标 + 手写柱状对比图、记分进度与清分倒计时、保养记录增删与按车筛选 |

## 三、技术栈

- **语言 / 构建**：Java 17、Gradle 8.2、Android Gradle Plugin 8.1.4
- **UI**：AppCompat 1.6.1、XML 布局 + ListView/Adapter、TDesign 设计 Token（颜色/字号/圆角/间距统一抽取在 `res/values/`）
- **数据**：SQLite + `SQLiteOpenHelper`，无第三方 ORM
- **3D**：Google Filament 1.51.0（`filament-android` + `gltfio-android`），加载 `assets/car.glb`
- **系统能力**：Notification、Choreographer 帧回调、SurfaceView、SharedPreferences

## 四、工程结构

```text
安卓/                                  # 仓库根目录即工程根目录
├─ app/src/main/
│  ├─ java/com/example/violationquery/
│  │  ├─ activity/   21 个页面 + BaseNavActivity 底部导航基类
│  │  ├─ adapter/    6 个 ListView 适配器
│  │  ├─ model/      8 个实体类（车辆/违章/提醒/缴费/记录/用户/驾驶证/保养）
│  │  ├─ db/         DBHelper 建库建表与种子数据、DBManager 数据访问
│  │  └─ util/       时间、校验、密码、通知、SharedPreferences 工具
│  ├─ res/
│  │  ├─ layout/     页面、列表项、弹窗表单布局
│  │  ├─ drawable/   圆角卡片、按钮、标签、图标等 40+ 个矢量资源
│  │  ├─ values/     colors / dimens / themes（TDesign Token 层）/ strings
│  │  └─ menu/       车辆列表菜单
│  ├─ assets/        car.glb 车模与贴图、引擎音效
│  └─ AndroidManifest.xml
├─ 模拟器验证截图/    21 张页面截图（01–21）
├─ 自述视频讲稿/      五人答辩自述视频讲稿
├─ build.gradle / settings.gradle / gradle.properties
├─ gradle/wrapper/   Gradle Wrapper
└─ README.md
```

## 五、数据库设计

8 张表，均在 `DBHelper` 中创建，首次启动写入演示数据：

| 表名 | 说明 | 关键字段 |
|---|---|---|
| `vehicles` | 车辆档案 | plate(唯一)、vin、engine、is_default、inspection_date、insurance_date |
| `violations` | 违章记录 | vehicle_id、code、type、fine、points、deadline、handled、paid |
| `query_history` | 查询历史 | keyword、query_type、result_count、query_time |
| `payments` | 缴费记录 | violation_id、amount、method、trade_no(唯一)、pay_time、status |
| `reminders` | 消息提醒 | vehicle_id、title、content、level、is_read、type |
| `users` | 账号 | username(唯一)、password(盐:摘要)、nickname、phone |
| `driver_license` | 驾驶证记分 | license_no、cycle_start、cycle_end、used_points、total_points |
| `upkeep_records` | 加油保养 | vehicle_id、type、amount、mileage、record_date、remark |

**版本迁移**：`DB_VERSION = 2` 的升级只做增量，不删表重建——用 `PRAGMA table_info` 判断列是否存在，缺列才 `ALTER TABLE ADD COLUMN`，并对 v1 遗留的无类型消息按标题关键词回填 `type`，避免老用户数据丢失。

**事务**：缴费时同时更新违章状态、插入缴费记录、插入缴费成功提醒，三步放在同一事务中，任一步失败整体回滚。

## 六、环境要求与构建

### 1. 环境

- Android Studio Hedgehog 2023.1.1 及以上
- **JDK 17**（必须，见下方说明）
- Android SDK Platform 34、Build-Tools 34.0.0、Platform-Tools
- 运行设备：Android 7.0 以上真机，或 API 34 x86_64 模拟器

> ⚠️ **不要用 JDK 21+ 构建**：AGP 8.1.4 的 `JdkImageTransform` 在 JDK 21 下调用 `jlink` 会报
> `ModuleTarget is malformed: platformString missing delimiter: android`。
> 在 Android Studio 中把 Gradle JDK 设为 17，或命令行指定 `JAVA_HOME` 指向 JDK 17。

### 2. 配置 SDK 路径

`local.properties` 保存本机 SDK 绝对路径，已在 `.gitignore` 中排除，需要自建：

```properties
# Windows
sdk.dir=C:/Users/你的用户名/AppData/Local/Android/Sdk
# macOS
sdk.dir=/Users/你的用户名/Library/Android/sdk
# Linux
sdk.dir=/home/你的用户名/Android/Sdk
```

或在 Android Studio 中 `File → Project Structure → SDK Location` 选择 SDK 根目录（不是 `platforms` 子目录）。

### 3. 构建与安装

```bash
# macOS / Linux
JAVA_HOME=/path/to/jdk17 ./gradlew assembleDebug --no-daemon

# Windows
set JAVA_HOME=C:\path\to\jdk17
gradlew.bat assembleDebug --no-daemon
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.example.violationquery/.activity.SplashActivity
```

> **3D 启动页**需要可用的 GPU（模拟器建议 `-gpu host`）。若设备 EGL 不可用，启动页会自动降级为渐变背景 + 品牌文案并继续进入主流程，不会黑屏卡住。

## 七、演示数据与操作路线

### 1. 演示账号

数据库首次创建时会自动预置一个演示账号，可直接登录；也可以自行注册新账号（注册成功自动登录）。

| 账号 | 密码 | 昵称 |
|---|---|---|
| `admin` | `123456` | 演示用户 |

- 账号规则：4–16 位字母 / 数字 / 下划线；密码至少 6 位。
- 密码以「随机盐 + MD5」形式存储为 `盐:摘要`，数据库中不保存明文；同一密码两次注册的密文也不同。
- 查看数据库中的账号：`adb exec-out run-as com.example.violationquery cat databases/violation.db > violation.db`，再用任意 SQLite 工具打开 `users` 表。

### 2. 预置业务数据

| 数据 | 数量 | 说明 |
|---|---|---|
| 账号 | 1 个 | `admin` / `123456`（昵称：演示用户） |
| 车辆 | 3 辆 | 苏A12345（默认）、苏B66888、沪C88888 |
| 违章 | 12 条 | 覆盖闯红灯、超速、违停、不按导向车道等，含已缴/已处理状态 |
| 查询历史 | 3 条 | 车牌 2 条、车架号 1 条 |
| 缴费记录 | 2 条 | 微信、支付宝各一笔 |
| 消息 | 6 条 | 违章到期、扣分预警、缴费成功、年检、保险 |
| 驾驶证 | 1 条 | C1，本周期已用 9/12 分 |
| 加油保养 | 4 条 | 加油 2 条、保养 2 条 |

查询或绑定车辆可用：

| 车牌号 | 车架号 | 发动机号 |
|---|---|---|
| 苏A12345 | LSVAU033X92134567 | 1234567 |
| 苏B66888 | LGBH12E20HY123456 | 8877665 |
| 沪C88888 | LFV3A23C7K3012345 | 5566778 |

### 3. 建议演示路线

```text
启动页(3D) → 登录/注册 → 首页 → 违章查询 → 违章详情 → 在线缴费
→ 支付成功 → 缴费记录 → 消息中心 → 违章统计 → 驾驶证记分
→ 加油保养 → 车辆列表 → 车辆详情 → 系统设置 → 关于软件 → 我的
```

### 4. 数据行为说明

- 数据保存在应用私有目录 `violation.db`，卸载重装恢复初始数据。
- 每次查询会调用 `simulateQuery()` 模拟拉取新违章，**每辆车最多累计到 6 条**，因此重复查询结果会变化。
- 删除车辆会连带删除该车的违章与提醒，历史缴费记录保留。
- 种子数据中的日期为固定日期，时间久了会显示"已逾期"，属正常现象。

## 八、源码规模与分工

| 序号 | 分工类型 | 成员 | 负责模块 | 代码量 | 报告章节 |
|---|---|---|---|---|---|
| 1 | 整体规划 + 部分实现 + 报告撰写 | 组长 | 架构、数据库、视觉规范、启动页/首页/导航/设置、数据层 | 4102 行（65 文件） | 第1、2、3章 + 4.1 + 第6章 |
| 2 | 模块实现（功能和界面）+ 报告撰写 | 成员B | 账户与车辆档案 | 2006 行（20 文件） | 4.2 |
| 3 | 模块实现（功能和界面）+ 报告撰写 | 成员C | 违章查询与违章记录 | 1218 行（15 文件） | 4.3 |
| 4 | 模块实现（功能和界面）+ 报告撰写 | 成员D | 在线缴费与消息提醒 | 1043 行（13 文件） | 4.4 |
| 5 | 部分实现 + 报告撰写 | 成员E | 统计、驾驶证记分、加油保养 + 测试章 | 1215 行（11 文件） | 4.5 + 第5章 |

五人分工对应的答辩自述视频讲稿见 [`自述视频讲稿/`](自述视频讲稿)（含分镜口播稿、演示步骤、关键源码讲解）。

## 九、已知限制

- 违章数据、支付渠道、系统通知均为本地模拟，无服务端、无真实扣款。
- 无多用户数据隔离：不同账号共用同一套车辆与违章数据。
- 3D 启动页依赖 GPU，软件渲染环境会降级为静态渐变页（设计内的兜底行为）。
- 界面以 1080×2400 竖屏为基准适配，平板与小屏未单独处理。

## 十、更新记录

- **P6**：TDesign 视觉二次迭代；工程迁移到仓库根目录。
- **P7**：全局 `AlertDialog` 换成圆角主题；设置页去掉重复的扣分阈值控件，统一为一组；查询页结果区补空状态；启动页增加 EGL 异常降级；截图整理为 21 张规范命名。
- **P8**：预置演示账号 `admin` / `123456`，首次启动即可直接登录。

## 十一、说明

本项目仅用于课程学习与功能演示。仓库中不含 `local.properties`、`.idea/`、`.gradle/`、`build/`、`*.iml` 等本机文件，导入工程后由 Android Studio 自动生成。
