# 构建说明

## 仓库包含什么

- `app/src/main/java/com/uc/office/reader/`：本项目全部自写 Java 源码。

## 仓库不包含什么

- 从夸克 APK 中提取的专有 Office 引擎（`classes*.dex`、`libtiff*.so` 等原生库、Office 资源与字体）。
- `androidx` 最小桩类与签名密钥。
- 完整 APK 构建所需的中间产物。

## 复现思路

1. 自行合法准备包含本地 Office 阅读能力的基础 APK，并确认你有权对其做本地格式适配。
2. 解包基础 APK 资源，将本仓库 `com/uc/office/reader/` 源码与资源合并进工程。
3. 清单关键项：
   - 包名 `com.uc.office.reader`，`minSdk 21`，`targetSdk 30`；
   - 入口 Activity：`MainActivity`、`ReaderEntryActivity`、`IosPdfReaderActivity`、`IosTxtReaderActivity`、`RecentActivity`；
   - `FileProvider` authority：`com.uc.office.reader.fileprovider`；
   - 权限仅保留 `READ_EXTERNAL_STORAGE`、`WRITE_EXTERNAL_STORAGE`。
4. 使用 Android SDK 编译 Java 源码为 dex，与基础包合并、zipalign 并签名。

## 设计要点

- 聊天软件 / 文件管理器传入的 `content://` 流会复制到应用私有目录 `files/incoming/<时间戳>/`，最多保留 16 份；`file://` 文档直接读取。
- 最近打开记录保存为 `local_reader` SharedPreferences 中 `recent` 字段，每条记录包含 uri、显示名、类型、MIME、时间戳。
- PDF / TXT 进度按「显示名 + 文件大小」保存在 `reader_progress` 中。
