# 猫咪 🐱

一个轻量、离线优先的 Android 每日刷题计数器。

## 功能
- 一键记录完成一道题
- 支持撤销和重置当天计数
- 自动按日期切换，每天从 0 开始
- 使用本地 SharedPreferences 保存，不需要联网或注册

## 获取 APK
每次向 main 分支推送代码后，GitHub Actions 会自动构建 Debug APK。构建完成后，在仓库的 Actions 页面打开最新的 Build Android APK 工作流，在 Artifacts 中下载 maomi-debug-apk。

## 技术信息
- Android 原生 Java
- minSdk 23
- JDK 17 / Gradle 8.9 / Android Gradle Plugin 8.7.3
