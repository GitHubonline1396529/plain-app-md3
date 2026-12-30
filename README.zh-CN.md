# PlainApp MD3

[English](README.md) · 简体中文

PlainApp 的非官方分支，专注于提供一致、完整的 **Material Design 3 / Material You** 体验。

除配色系统外，其余内容均继承自上游 **v4.0.17**；本分支未改动的部分以[上游 README](https://github.com/plainhub/plain-app#readme)为准。所有原创成果归原作者所有。

- **基线版本：** 上游 **v4.0.17**，即其最新正式发布的 tag。只有上游发布新 tag 时本分支才会跟进，不会跟随 `main` 的提交；维护细节见 [UPSTREAM.md](UPSTREAM.md)。
- **配色系统——仅 Material 3：** 始终启用 Material 3，不再提供单独的动态取色 / MD3 开关。
  - Android 12+ 自动使用 Material You 壁纸动态取色。
  - Android 9–11 以及仅保留源码但不发布的 iOS 回退到 Material 3 自带的浅色/深色基线方案，不再维护手工品牌色板。
  - 上游 v4.0.17 相比 v3.3.25 引入了更多手工维护的品牌色辅助色；本分支将其移除，而不是再维护一套并行色板：界面统一遵循 Material 3 颜色角色和组件默认值。
  - Material 3 没有 `success` 和 `warning` 角色，因此这两组语义色是本分支唯一保留的固定扩展色；`error` 使用 Material 3 方案自带角色。其余 UI 颜色不再包含硬编码色值。新增界面也应遵循这一规则——只有媒体遮罩、语法高亮和插画属于内容层面的例外。
  - 深色主题和 AMOLED 深色主题开关保留。
  - **动态取色覆盖范围：** Compose 界面，以及 Android 12+ 的启动页。它**不会**重染色桌面图标——Android 没有提供相应 API，因此图标保留上游自己的颜色；在支持主题图标的 Android 13+ 启动器上，图标单色层会由启动器自行染色。
- **版本命名：** `<upstream-tag>-md3.<n>`，例如 `4.0.17-md3.1`。
- **安装：** 本构建使用与上游不同的签名密钥，但使用相同的 application id，因此**请先卸载上游版本**。覆盖安装会失败并提示 `INSTALL_FAILED_UPDATE_INCOMPATIBLE`。安装本分支后，后续分支版本可正常覆盖升级。
- **更新：** 应用内更新检查读取的是本分支自己的 Release，因此不会向你推荐上游 APK——它们无法覆盖安装当前构建。它也不会自动提示后续的 `-md3.N` 版本；请手动查看 [Releases](https://github.com/GitHubonline1396529/plain-app-md3/releases)。
- **平台：** Android 9 及以上（沿用上游 v4.0.17 的最低要求）。iOS 源码保留在仓库中，但既不构建也不发布。
- **许可证：** AGPL-3.0，与上游相同。

## 维护周期

本分支利用业余时间尽力维护。我会尽量以上游最新 tag 为基线并及时发布 Release，但有时工作或生活一忙，可能会长时间漏掉上游更新，或者发布流程生成的 **Draft** 一直没被我注意到。草稿在正式发布前不会公开。

如果 [Releases](https://github.com/GitHubonline1396529/plain-app-md3/releases) 页面看起来已经滞后、而你需要最新构建，请不要默认项目已经弃坑，直接来催我：[提交 Issue](https://github.com/GitHubonline1396529/plain-app-md3/issues) 或发送邮件到我的 [GitHub 主页](https://github.com/GitHubonline1396529) 上公开的邮箱即可。通常提醒一声就能让我把 Draft 发布出来。

分支仓库：[GitHubonline1396529](https://github.com/GitHubonline1396529)/[plain-app-md3](https://github.com/GitHubonline1396529/plain-app-md3)。
