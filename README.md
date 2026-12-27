<p align="center">
  <img src="docs/logo.svg" width="68" height="68" alt="轻跳应用图标">
</p>

<h1 align="center">轻跳 QuickSkip</h1>

<p align="center">
  <strong>安卓自动跳过开屏广告</strong><br>
  你选择应用，轻跳在启动时帮你点「跳过」。
</p>

<p align="center">
  <a href="https://github.com/OrbitLoom27/QuickSkip/releases/download/v1.0/QuickSkip-1.0.apk"><strong>下载 APK · v1.0</strong></a>　·　
  <a href="#使用教程">使用教程</a>　·　
  <a href="#常见问题">常见问题</a>　·　
  <a href="https://github.com/OrbitLoom27/QuickSkip/releases/latest">版本说明</a>
</p>

<p align="center">Android 8.0 及以上　·　无需 Root　·　离线运行　·　需手动开启无障碍服务</p>

## 软件截图

<p align="center">
  <a href="docs/screenshots/home.png"><img src="docs/screenshots/home.png" width="31%" alt="轻跳首页显示服务未开启，点击前往无障碍设置"></a>
  <a href="docs/screenshots/apps.png"><img src="docs/screenshots/apps.png" width="31%" alt="选择应用页支持按名称或包名搜索，图中勾选了开屏测试"></a>
  <a href="docs/screenshots/demo.png"><img src="docs/screenshots/demo.png" width="31%" alt="模拟开屏页显示已跳过模拟开屏"></a>
</p>

<p align="center"><sub>首次打开　·　选择应用　·　模拟跳过成功</sub></p>

截图来自 Android 15 模拟器，点图可放大。图中的「开屏测试」是独立测试应用，无需安装。

## 使用教程

1. **安装轻跳。** 在安卓手机上下载 [QuickSkip-1.0.apk](https://github.com/OrbitLoom27/QuickSkip/releases/download/v1.0/QuickSkip-1.0.apk)，打开安装包并按系统提示安装。如果从 [Releases](https://github.com/OrbitLoom27/QuickSkip/releases/latest) 下载，请在 **Assets** 里选 `.apk` 文件。
2. **开启无障碍服务。** 打开轻跳，点「前往无障碍设置」。在「已下载的应用」或「已安装的服务」中找到「轻跳」，阅读系统提示后手动[开启轻跳服务](docs/screenshots/accessibility.png)。首次返回首页看到「等待选择应用」，说明服务已开启。
3. **选择生效应用。** 点「选择应用」，按应用名或包名搜索，勾选后自动保存。点「完成」返回首页，确认显示[「自动跳过已开启」](docs/screenshots/enabled.png)。默认没有勾选任何应用。
4. **试一次自动跳过。** 点首页右上角「模拟开屏」，保持不动。若 5 秒内出现「已跳过模拟开屏」，说明这个测试页可以自动跳过。手动点「跳过」也会出现相同提示。
5. **照常打开应用。** 从桌面启动已勾选的应用。遇到开屏广告时，先别点按或滑动，给轻跳一点时间识别按钮。

**暂停或关闭**　只想停用某个应用时，取消勾选即可。要完全关闭，点首页「管理无障碍服务」，在系统设置中关闭轻跳。

> [!IMPORTANT]
> 无障碍服务可以读取界面并代你点击。轻跳在本机处理控件信息，只保存所选应用的包名，不联网、不截图。识别可能出错，建议不要勾选银行、支付或密码管理应用。

## 常见问题

**系统提示「受限制的设置」，怎么办？**

部分 Android 13 及以上设备对侧载应用有限制。请先确认安装包来源并了解授权风险，再查看 [Android 官方说明](https://support.google.com/android/answer/12623953?hl=zh-Hans)。使用轻跳无需开启 USB 调试。

**模拟成功，为什么实际应用没跳过？**

先确认首页显示「自动跳过已开启」，并核对勾选的应用。短时间重复打开或回到同一个窗口时，轻跳可能不会再次尝试。可以等 10 秒后，从桌面重新启动应用。

轻跳只在识别到启动页后的 **5 秒内**，尝试点击 **一次** 屏幕角落里可识别的按钮。图片里的文字、自绘控件、页面中间的按钮或出现太晚的广告都可能跳不过。轻跳不会拦截广告请求，也不会修改其他应用。

**哪些按钮会被点击？**

轻跳会检查按钮位置、大小、文字和无障碍描述。对只有「跳过」或「Skip」的按钮，还需要开屏页面或广告控件标识等线索。遇到点击或滚动时会停止本轮检查。可查看[识别规则](src/cn/local/quickskip/Rules.java)和[无障碍服务实现](src/cn/local/quickskip/SkipService.java)。

**想反馈漏跳或误点？**

请在 [Issues](https://github.com/OrbitLoom27/QuickSkip/issues/new) 写明手机型号、Android 版本、应用名称和版本、按钮文字及位置，以及模拟开屏的结果。提交截图前请遮住账号、通知等个人信息。

## 测试与构建

v1.0 已通过 86 项规则检查，以及 APK v2 / v3 签名与对齐检查。以下场景来自 Android 15 模拟器和独立测试应用，尚未验证实体手机、厂商定制系统或商业应用。

<details>
<summary>查看模拟器实测结果和 APK 校验值</summary>

| 测试场景 | 结果 |
| --- | --- |
| 未勾选应用，角落有倒计时按钮 | 未点击 |
| 勾选后同一「跳过 5s」按钮 | 已点击 |
| 「跳过广告」文字外层的小型可点击容器 | 已点击 |
| 延迟 1.8 秒出现的「跳过广告」 | 已点击 |
| 仅无障碍描述为 Skip Ad 的按钮 | 已点击 |
| 「跳过登录」、无开屏线索的「跳过」、页面中间的「跳过广告」 | 均未点击 |
| 启动 7 秒后才出现的「跳过广告」 | 未点击 |

`QuickSkip-1.0.apk` 的 SHA-256

```text
13f092a4b8936ecda0e2a935eba00381df7f8bc6e367bc13f6296ac8f3e5a03b
```

</details>

<details>
<summary>在 Windows 上从源码构建并运行测试</summary>

准备 PowerShell 7.4 或更新版本、JDK 17 或 21、Android SDK Platform 36 和 Build Tools 36.0.0。设置 `JAVA_HOME` 和 `ANDROID_HOME` 后，在仓库根目录执行以下命令。

```powershell
.\build.ps1
```

脚本将签名 APK 写入 `build`。首次构建会为当前 Windows 用户生成本地签名密钥，并用 DPAPI 保护口令。请妥善保管密钥和凭据，勿随源码分发。自行构建使用的签名与发布版不同，通常无法直接覆盖安装。

运行规则回归测试只需要 JDK。

```powershell
& "$env:JAVA_HOME\bin\javac.exe" -encoding UTF-8 -d build\tests src\cn\local\quickskip\Rules.java tests\RulesTest.java
& "$env:JAVA_HOME\bin\java.exe" -cp build\tests cn.local.quickskip.RulesTest
```

</details>
