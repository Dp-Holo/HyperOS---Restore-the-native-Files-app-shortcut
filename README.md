# 文件快捷方式

一个极小的 Android 应用：请求当前桌面添加固定快捷方式，点击快捷方式直接启动系统原生「文件」。

目标组件固定为：

- 包名：`com.google.android.documentsui`
- Activity：`com.android.documentsui.LauncherActivity`

## 应用内操作

1. 打开「文件快捷方式」。
2. 点击「创建桌面快捷方式」。
3. 若当前桌面弹出确认提示，允许添加。
4. 回到桌面，点击原生图标的「文件」快捷方式。

「先打开原生文件」只用于启动测试，创建的桌面快捷方式并不经过本应用。

## 限制

- 这是 Android 固定快捷方式，不是恢复应用抽屉条目。
- 快捷方式由本应用向桌面请求，最终由当前桌面确认、保存和启动。
- 本应用不申请权限，不修改系统设置，不修改原生应用。
- 卸载本应用可能使该快捷方式失效。

## 构建

推送到 `main` 分支或手动运行 GitHub Actions 的 **Build APK** 工作流。构建产物为 `documentsui-shortcut-debug` artifact 中的 `app-debug.apk`。
