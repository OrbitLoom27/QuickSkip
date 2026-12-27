<p align="center">
  <img src="docs/logo.svg" width="68" height="68" alt="轻跳应用图标">
</p>

<h1 align="center">轻跳 QuickSkip</h1>

<p align="center">
  <strong>安卓开屏广告自动跳过助手</strong><br>
  你选好应用，轻跳在启动时尝试帮你点「跳过」。
</p>

<p align="center">
  <a href="https://github.com/OrbitLoom27/QuickSkip/releases/download/v1.4/QuickSkip-1.4.apk"><strong>下载 APK · v1.4</strong></a>　·　
  <a href="docs/guide.md">图文教程</a>　·　
  <a href="#常见问题">常见问题</a>　·　
  <a href="https://github.com/OrbitLoom27/QuickSkip/releases/tag/v1.4">更新说明</a>
</p>

<p align="center">Android 8.0 及以上　·　无需 Root　·　离线运行　·　需手动开启无障碍服务</p>

> **v1.4 更新**　新增 QQ 音乐开屏识别，改进汽水音乐和学习通的检测。通用规则也能识别更多带倒计时的嵌套按钮。可随时[隐藏或恢复最近任务卡片](#隐藏最近任务卡片)。

## 使用教程

1. **安装。** 用安卓手机下载并打开 [QuickSkip-1.4.apk](https://github.com/OrbitLoom27/QuickSkip/releases/download/v1.4/QuickSkip-1.4.apk)。已安装本项目同签名旧版的用户可直接覆盖安装。
2. **开启服务。** 点「前往无障碍设置」，找到「轻跳」，阅读系统提示并确认授权。首次连接后，首页会显示「等待选择应用」。
3. **先试一次。** 点右上角「模拟开屏」，不要碰「跳过」。若自动出现「已跳过模拟开屏」，说明轻跳在测试页生效。
4. **勾选应用。** 点「选择应用」，按名称或包名搜索并勾选。返回首页确认「自动跳过已开启」，再从桌面启动所选应用。

[图文教程](docs/guide.md) · [按手机品牌设置](docs/guide.md#按手机品牌设置) · [解限操作](docs/guide.md#解限操作) · [排查没有跳过的原因](docs/guide.md#最近检测)

找不到无障碍入口？按机型查看[荣耀](docs/guide.md#荣耀)、[小米 / Redmi](docs/guide.md#小米)、[OPPO / 一加](docs/guide.md#oppo)、[真我](docs/guide.md#真我)、[vivo / iQOO](docs/guide.md#vivo)、[华为](docs/guide.md#华为)或[三星](docs/guide.md#三星)的步骤。

## 软件截图

<p align="center">
  <a href="docs/screenshots/home.png"><img src="docs/screenshots/home.png" width="31%" alt="轻跳首次打开，点前往无障碍设置"></a>
  <a href="docs/screenshots/demo.png"><img src="docs/screenshots/demo.png" width="31%" alt="内置测试页显示已跳过模拟开屏"></a>
  <a href="docs/screenshots/apps.png"><img src="docs/screenshots/apps.png" width="31%" alt="在选择应用页按名称或包名搜索并勾选"></a>
</p>

<p align="center"><sub>首次打开　·　模拟跳过成功　·　选择应用</sub></p>

以上截图来自早期版本的 Android 15 模拟器，点击可放大。图中的「开屏测试」仅供演示，无需安装。

## 开屏识别

| 应用 | v1.4 会检查哪些线索 |
| --- | --- |
| 汽水音乐 | 启动后切换到独立广告页时继续查找右上角的「跳过」，沿用原来的 5 秒时限。 |
| QQ 音乐 | 在启动页识别右上角按钮。只有「跳过」两个字时，还要确认同一页面的广告标记。 |
| 学习通 | 查找右下角的跳过按钮，兼顾延迟显示、轮播初始化和多层控件。 |
| 其他已选应用 | 检查「跳过广告」与倒计时分开显示、文字带空格或逗号、文字藏在小型可点击容器内等布局。 |

[按应用排查漏跳](docs/guide.md#按应用排查) · [查看检测提示对照表](docs/guide.md#最近检测)

## 隐藏最近任务卡片

在首页「生效应用」下方，打开 **在最近任务中隐藏轻跳**。回到桌面，打开另一个应用，再查看最近任务。这个开关默认关闭。

<p align="center">
  <a href="docs/guide.md#隐藏与恢复任务卡片"><img src="docs/recents.svg" width="400" alt="轻跳 v1.4 首页示意图，生效应用下方的隐藏任务卡片开关已打开"></a><br>
  <sub>v1.4 开关位置示意图</sub>
</p>

**恢复显示**　从桌面图标打开轻跳，关闭同一开关即可。隐藏卡片不改变无障碍服务状态，也不提供后台保活。不同手机的最近任务显示效果可能有差异。

## 常见问题

**iPhone 可以安装吗？**

轻跳使用 Android 无障碍服务，提供的是安卓 APK，目前没有 iOS 版本。

**模拟成功，为什么实际应用没有跳过？**

轻跳识别到所选应用的启动页后，最多检查 **5 秒**，只尝试点击 **一次**。图片里的文字、自绘按钮、延迟出现的广告或与其他操作共用的点击区域，都可能无法安全识别。轻跳不会修改其他应用或拦截广告请求。

使用**汽水音乐、QQ 音乐、学习通或薄荷健康**时，请在开屏后 **2 分钟内** 回到轻跳，查看「生效应用」下方的[最近检测](docs/guide.md#最近检测)。其他已勾选的应用也能用通用规则，但不会显示这行提示。

**如何暂停或关闭？**

在「选择应用」里取消勾选，即可停用单个应用。要全部暂停，点「管理无障碍服务」，在系统设置里关闭轻跳。

**如何反馈漏跳或误点？**

请在 [Issues](https://github.com/OrbitLoom27/QuickSkip/issues/new) 提供手机型号、Android 版本、轻跳和目标应用版本、按钮文字及位置、模拟结果。有「最近检测」时附上该行文字即可。分享截图前请遮住个人信息。

> [!IMPORTANT]
> 无障碍服务能读取界面并代你点击。轻跳在本机处理控件信息，不联网、不截图。持久保存的用户设置包括已选应用的包名和隐藏卡片的开关。「最近检测」只在内存中保留最近一条结果。为降低误点风险，请勿勾选银行、支付或密码管理应用。

## 测试与构建

v1.4 通过了 120 项规则检查。同一组 137 个 JVM 场景分别在模拟的 API 26、33、34、36、37 下通过，另有 50 项任务卡片开关模拟检查通过。APK 已通过 v2 / v3 签名及对齐检查。

安装包用 Android SDK 36 构建，另用 SDK 37 做了编译和资源链接检查。**本版尚未在实体手机上验证**，模拟测试无法覆盖所有厂商系统和广告样式。

[识别规则](src/cn/local/quickskip/Rules.java) · [无障碍服务](src/cn/local/quickskip/SkipService.java) · [任务卡片开关](src/cn/local/quickskip/MainActivity.java)

<details>
<summary>校验下载的 QuickSkip-1.4.apk</summary>

SHA-256

```text
1d695ae0bef7a463053afbe29891eca757600d7e3ec3887052b9fcb635c6297b
```

Windows 用户可在下载目录打开 PowerShell，运行 `Get-FileHash .\QuickSkip-1.4.apk -Algorithm SHA256` 并核对结果。

</details>

<details>
<summary>从源码构建和运行回归测试</summary>

准备 Windows、PowerShell 7.4 或更新版本、JDK 17 或 21、Android SDK Platform 36 和 Build Tools 36.0.0。设置 `JAVA_HOME` 和 `ANDROID_HOME` 后，在仓库根目录执行以下命令。

```powershell
.\build.ps1
```

脚本将签名 APK 写入 `build`。首次构建会为当前 Windows 用户生成本地签名密钥，并用 DPAPI 保护口令。请妥善保管密钥和凭据，勿随源码分发。自行构建使用的签名与发布版不同，通常无法直接覆盖安装。

运行规则检查和 JVM 模拟只需要 JDK 和 PowerShell。模拟使用自建控件树，不需要连接手机。

```powershell
& "$env:JAVA_HOME\bin\javac.exe" -encoding UTF-8 -d build\tests src\cn\local\quickskip\Rules.java tests\RulesTest.java
& "$env:JAVA_HOME\bin\java.exe" -cp build\tests cn.local.quickskip.RulesTest
.\tests\simulation\run.ps1
```

</details>
