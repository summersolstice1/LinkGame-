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
- SQLite 持久化排行榜；SharedPreferences 保存用户设置和暂停棋局。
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
