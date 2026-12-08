# Travel App 开发指南

Travel App 面向自由行用户，支持从发现攻略、规划行程到分享经验。工程初始化已通过构建和 Lint，已有首页入口和五个占位页，设备运行验收待完成。真实用户、业务 API、地图和本地持久化均在后续阶段接入。

## 架构和目录

- Android 原生单模块 `:app`，Kotlin、Compose Material 3、Navigation Compose、Hilt、KSP。
- Composable 接收状态和回调。ViewModel 通过只读 StateFlow 暴露 UI 状态，经 Repository 访问数据。网络层使用 Retrofit、OkHttp 与 Kotlinx Serialization，图片用 Coil。
- 基础包位于 `app/src/main/java/com/example/travelapp/`。页面进入 `feature/<name>`，共享组件进入 `core/designsystem`，基础网络进入 `core/network`，顶层导航进入 `navigation`。
- 业务运行代码从 feature 指向 core，core 不依赖 feature。Android 模块和 API 共享边界见架构文档。

## 阅读顺序

1. [README](README.md) 获取环境和构建命令。
2. [产品范围](docs/PRODUCT.md) 与 [阶段计划](docs/DEVELOPMENT_PLAN.md) 确认当前任务。
3. [技术架构](docs/TECH_ARCHITECTURE.md)、[目录](docs/PROJECT_STRUCTURE.md) 与 [编码规范](docs/CODING_STANDARDS.md)。
4. 根据任务读取 [API](docs/API_DESIGN.md)、[数据库](docs/DATABASE_DESIGN.md) 或 [验证报告](docs/INITIALIZATION_REPORT.md)。

## 开发流程

1. 检查分支、工作区与相关实现。保护已有改动。
2. 明确需求、状态和数据契约，沿现有边界实现最小可验收功能。
3. 页面文本放在资源中。跨层传递稳定 ID 和业务模型。预期失败映射为明确的业务错误，保留协程取消。
4. 使用 Wrapper 执行 `:app:assembleDebug :app:lintDebug :app:testDebugUnitTest`。导航或 UI 变更在设备上执行 `:app:connectedDebugAndroidTest` 并走通相关入口。涉及 R8、版本或签名配置时验证 Release 构建。记录实际执行结果。
5. 更新受影响的文档和 [变更日志](docs/CHANGELOG.md)。交付时说明剩余问题。

不要自动实现未经确认的后端工程、接入地图供应商或执行正式发布。删除、覆盖用户工作、购买、密钥配置与正式发布需要确认。保留真实环境配置和凭据在仓库外。

## Context7

查阅库、框架、SDK、API、CLI、云服务的配置、用法、升级和版本兼容资料时，先调用 Context7 的 `resolve-library-id`，传入库名和完整问题。已提供 `/org/project` 时直接使用。按名称、相关度、版本、来源和参考质量选取结果，再用选定 ID 和完整问题调用 `query-docs`。根据取回的文档实现和回答。Context7 不可用时记录原因，使用官方资料或本机可验证的来源。普通重构、从零编写脚本、业务逻辑排查、代码审查和通用编程概念无需走这一步。
