# 阅读器 · Mochi Reader

一个轻量、本地优先、iOS 风格的 Android 文档阅读器。支持 **Word / Excel / PPT / PDF / TXT**，无账号、无广告、无云端，所有文档只在本机处理。

> 项目地址：https://github.com/Aries-by/mochi-reader

## 功能

- **Word / Excel / PPT**：本地 Office 引擎，保留「适应手机 / 全屏 / 编辑 / 分享 / 打印」，移除全部夸克账号与云端入口。
- **PDF**：系统 `PdfRenderer` 渲染，支持 100% / 150% / 200% 缩放、翻页、系统分享，并记住上次阅读页码。
- **TXT**：自动识别 UTF-8 / UTF-16LE / UTF-16BE / GB18030，6 档字号调节，记住字号与滚动位置，支持系统分享。
- **最近打开**：
  - 从文件管理器、聊天软件或应用内选择器打开文档都会记录；
  - 首页展示最近 5 条，记录超过 5 条时出现「查看全部」；
  - 完整列表每页 15 条，带上一页 / 下一页分页；
  - 长按任意记录可移除单条，右上角可清空全部；
  - 最多保留 200 条（按最近打开时间淘汰），失效文件打开时自动移除并提示。
- **系统分享**：PDF / TXT / Office 文档均可通过系统分享面板发送给微信、QQ 等应用。
- **深色模式**：自动跟随系统，采用 iOS 深色语义色（纯黑背景、`#1C1C1E` 卡片、系统蓝）。
- **iOS / Mochi 风格界面**：分组背景、圆角卡片、iOS 语义标签色、系统蓝强调色、悬浮胶囊工具条。
- **正式版细节**：自适应图标（Adaptive Icon）、精简权限（仅存储读写）、无测试文案。

## 版本

当前版本：**4.1.0**（versionCode 6）

完整变更见 [CHANGELOG.md](CHANGELOG.md)。

## 界面与实现

界面参考 [feice11/mochi-compose](https://github.com/feice11/mochi-compose) 的 iOS 主题规范，使用纯 Android View + Canvas 自绘实现，不引入 Compose 运行时，以保持安装包轻量。

核心源码位于 `app/src/main/java/com/uc/office/reader/`：

| 文件 | 说明 |
| --- | --- |
| `MainActivity.java` | 首页：文档入口、最近打开预览、关于 / GitHub 地址 |
| `RecentActivity.java` | 完整最近打开列表（每页 15 条、分页、长按删除） |
| `RecentStore.java` | 最近打开记录存储、去重、上限、时间格式化 |
| `RecentViews.java` | 最近记录行与公共 iOS 列表视图 |
| `ReaderEntryActivity.java` | 外部/内部文件入口、复制到私有目录、类型分发、记录最近打开 |
| `IosUi.java` | iOS 浅色/深色语义色与通用 UI 工具 |
| `IconView.java` | Canvas 自绘线性图标 |
| `IosPdfReaderActivity.java` | PDF 阅读器与阅读进度 |
| `IosTxtReaderActivity.java` | TXT 阅读器、编码识别、字号与滚动进度 |
| `ProgressStore.java` | 阅读进度持久化 |
| `StandaloneOfficeProxyHandler.java` | Office 独立版代理：仅保留本地功能，屏蔽夸克云端能力 |

## 构建说明（重要）

本仓库**只开源本项目自写的阅读器外壳、界面与 PDF/TXT/最近记录等代码**。

Word / Excel / PPT 的本地渲染引擎来自第三方专有组件（从用户自行提供的夸克安装包中提取），受原权利人版权保护，**不包含在本仓库中**，也不随仓库分发。构建完整 APK 需要你自行合法获取相应基础包，并按 [docs/BUILDING.md](docs/BUILDING.md) 的说明合并与编译。

PDF / TXT / 首页 / 最近打开等代码不依赖专有引擎，可直接阅读、复用。

## 许可证

本项目自写代码采用 [MIT License](LICENSE)。第三方引擎、字体与资源不在许可范围内。

## 免责声明

本项目为个人学习与本地工具项目，与夸克、UC 及相关公司无任何关联。请勿将第三方组件用于侵犯版权或其他违法用途。
