# 繁星诗点 Android

本仓库使用 Android WebView 将 `app/src/main/assets/index.html` 封装为 Android 应用。

## 云端构建 APK

每次推送到 `main` 分支，或在 GitHub Actions 页面手动运行 **Build Android APK**，都会构建一个 Debug APK。

构建成功后，在对应工作流运行记录底部的 **Artifacts** 中下载 `FanxingShidian-debug-apk`，解压后安装 `app-debug.apk`。

- 应用名称：繁星诗点
- 最低 Android 版本：Android 6.0（API 23）
- 构建类型：Debug（可直接安装测试，不是 Play 商店发布签名包）
- 诗歌数据保存在应用本地 WebView 存储中；卸载应用或清除应用数据可能导致本地诗歌丢失，请定期备份。
