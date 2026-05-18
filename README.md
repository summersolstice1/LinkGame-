# 连连看独立版 Android 实验项目

这是一个原生 Android Java 独立应用，不是微信小程序。工程入口为 `app` 模块，可用 Android Studio 打开，也可以用本机 Gradle 构建。

## 已实现功能

- 8 x 9 连连看棋盘，共 72 个格子。
- 25 种动物图标；简单/中等/困难分别使用 10/15/25 种图标。
- 随机发牌，匹配成功后消除。
- 遵守连连看规则：路径不可穿过未消除图标，且最多 2 个拐点。
- 胜负判断、耗时和步数统计、通关排行榜。
- 限时倒计时：简单 5 分钟，中等 4 分钟，困难 3 分钟；超时进入失败页。
- 游戏中实时显示分数、步数和已消除进度；无操作 5 秒自动提示一组可连接对子。
- 剩余 30 秒时倒计时变红，并发送倒计时提醒通知。
- 检测到剩余棋盘无可消除对子时，按死局失败处理并进入失败页。
- 长按游戏区域打开上下文菜单：打乱重排、提示、重新开局。
- 系统选项菜单可切换难度、开关背景音乐、进入设置。
- 底部导航菜单切换 Fragment：游戏、说明、设置、排行。
- Intent：启动时检测数据版本，版本较低时跳转升级提示页。
- Broadcast：通关和失败都会发送结果广播，传递分数、用时、步数、排名/剩余对子等数据，接收器打开祝贺页或失败页。
- Notification：连续游戏超过 2 分钟弹出时间提醒。
- Activity、BroadcastReceiver、Service、ContentProvider 四类组件均已使用。
- 背景音乐 Service、点击音效、匹配连线绘制、棋盘动画。
- SQLite 持久化排行榜（玩家名、难度、分数、用时、步数、时间）；SharedPreferences 保存用户设置和暂停棋局。
- ContentProvider 对外提供排行榜数据：`content://com.example.linklink.rankings/rankings`。

## 构建

```powershell
& "$env:USERPROFILE\.gradle\wrapper\dists\gradle-9.3.1-bin\23ovyewtku6u96viwx3xl3oks\gradle-9.3.1\bin\gradle.bat" :app:assembleDebug
```

已验证可离线复跑：

```powershell
& "$env:USERPROFILE\.gradle\wrapper\dists\gradle-9.3.1-bin\23ovyewtku6u96viwx3xl3oks\gradle-9.3.1\bin\gradle.bat" :app:assembleDebug --offline
```

Debug APK 输出位置：

`app/build/outputs/apk/debug/app-debug.apk`

## 实验要求对应说明

### 核心游戏要求

| 需求点 | 项目实现 |
| --- | --- |
| 手机端独立应用 | 项目为原生 Android Java 应用，可在 Android Studio 中运行，不是微信小程序。 |
| 8 x 9 连连看棋盘 | `GameBoard` 定义 8 行 9 列，共 72 个格子；`LinkGameView` 负责绘制棋盘和动物图标。 |
| 25 种动物或图标 | `AnimalIcons` 提供 25 种动物图标；困难模式使用全部 25 种。 |
| 随机开局 | 每次新游戏都会随机生成成对动物，并保证开局至少存在一组可连接对子。 |
| 难度选择 | 简单 10 种动物、中等 15 种动物、困难 25 种动物；难度可在系统菜单和设置页切换。 |
| 连连看规则 | 点击两个相同动物后，程序判断路径是否无遮挡且拐点不超过 2 个，满足条件才消除。 |
| 胜负判断 | 全部动物消除后胜利；倒计时结束或出现死局时失败，并进入对应结果页面。 |

### 统一功能知识点

| 技术点 | 对应功能实现 |
| --- | --- |
| Activity | `MainActivity` 是主窗口；`CelebrationActivity` 显示胜利页面；`FailureActivity` 显示失败页面；`UpgradeActivity` 演示版本检查页面。 |
| Fragment | `GameFragment`、`HelpFragment`、`SettingsFragment`、`RankingFragment` 分别负责游戏、说明、设置、排行榜。 |
| Navigation | 主界面底部导航栏可切换游戏主界面、游戏说明、参数设置和排行榜。 |
| 上下文菜单/弹出菜单 | 长按游戏棋盘可打开上下文菜单，支持打乱重排、提示、重新开局；“更多”按钮使用弹出菜单。 |
| 选项菜单 | 系统选项菜单支持新游戏、难度切换、背景音乐开关、参数设置和版本检查。 |
| Intent | 启动时进行版本检查，版本较低时通过 Intent 跳转到升级页面；菜单中也可手动进入版本检查。 |
| Broadcast | 胜利和失败都会发送游戏结果广播，广播携带分数、用时、步数、难度、排名或剩余对子等数据。 |
| Notification | 游戏超过 2 分钟发送时间提醒；倒计时剩余 30 秒发送紧急提醒。 |
| Service | `MusicService` 负责后台播放背景音乐。 |
| BroadcastReceiver | `GameResultReceiver` 接收游戏结果广播并打开结果页；`HeadsetReceiver` 在耳机拔出时关闭背景音乐。 |
| ContentProvider | `RankingProvider` 对外提供排行榜数据，URI 为 `content://com.example.linklink.rankings/rankings`。 |
| 多媒体技术 | 包含背景音乐、点击音效、匹配成功/失败音效、匹配连线绘制、连线动画和倒计时颜色变化。 |
| 持久化存储 | SQLite 保存排行榜；SharedPreferences 保存用户设置和暂停棋局；设置页支持清除暂停棋局，方便验收演示。 |
| Preference 存储 | `SettingsStore` 保存默认难度、背景音乐开关、音效开关、玩家名称和版本提示状态。 |

### 四次实验阶段对应

| 阶段 | 要求 | 当前完成情况 |
| --- | --- | --- |
| 实验一 | 核心游戏主界面、游戏运行、胜负判断、难度选择、Fragment、Navigation、Activity、游戏成功广播。 | 已完成：可正常开局、匹配消除、胜利判定、难度切换、底部导航、Fragment 页面和胜利广播。 |
| 实验二 | 其余页面 Fragment、选项菜单、上下文菜单、难度选择和参数设置。 | 已完成：说明页、设置页、排行榜页、系统选项菜单、棋盘上下文菜单、设置持久化。 |
| 实验三 | 多媒体技术、Preference 存储、Service、ContentProvider、BroadcastReceiver。 | 已完成：背景音乐服务、音效、动画、SharedPreferences、排行榜 Provider、耳机接收器、结果接收器。 |
| 实验四 | 持久化数据存储，提交整体完整项目。 | 已完成：SQLite 排行榜、暂停棋局保存/清除、完整 Gradle 工程、README 需求说明。 |

### 录屏验收建议

1. 启动应用，展示主游戏界面和 8 x 9 棋盘。
2. 在系统菜单中切换简单、中等、困难三种难度。
3. 点击两个可连接的相同动物，展示匹配消除和连线动画。
4. 长按棋盘，展示上下文菜单中的打乱重排、提示、重新开局。
5. 切换底部导航，展示说明、设置、排行榜页面。
6. 在设置页修改玩家名称、默认难度、背景音乐和音效开关。
7. 通过系统菜单打开版本检查页面，展示 Intent 跳转。
8. 完成一局后展示广播触发的胜利页面和排行榜记录。
9. 等待倒计时结束或触发死局，展示失败页面。
