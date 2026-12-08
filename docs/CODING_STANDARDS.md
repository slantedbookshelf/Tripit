# 编码规范

| 项目 | 约定 |
|---|---|
| Kotlin | 类、接口和顶层 Composable 用 PascalCase。函数和变量用 camelCase，编译期常量用 UPPER_SNAKE_CASE |
| 包名 | 小写且按业务组织。新页面遵循 `feature.<name>`，网络数据放入该业务的 `data.remote` |
| 文件 | 同名主要类或页面，如 `DiscoverScreen.kt`。只有紧密相关的声明放在同一文件 |
| Compose | Screen 收集状态并装配回调，可复用组件接受数据和事件。文本用 string resource，遵循系统对比度、触控与语义 |
| ViewModel | 构造器注入 Repository，公开只读 StateFlow 和用户事件方法。异步工作使用 viewModelScope，控制重复提交 |
| StateFlow | 私有 MutableStateFlow，公开 `asStateFlow()`。原子更新共享状态用 `update`，UI 使用生命周期感知收集 |
| Repository | 控制数据源和模型映射。业务默认使用适合的具体类，有真实替换需求时定义接口 |
| 错误 | 在边界处理预期异常。协程取消原样传播。页面展示可操作的标准错误，保持原始诊断线索 |
| 注释 | 说明决策原因、不变量和第三方契约。对公开边界按需写 KDoc |
| 日志 | HTTP 回调只记录状态。日志中不得包含凭据、个人资料、地理位置、请求体及预签名 URL |
| Git | 提交聚焦一个改动，建议用 Conventional Commits，如 `feat(discover): add destination list`。禁止提交本机路径配置、构建产物和密钥 |

调整依赖时核对官方兼容矩阵并更新版本目录。UI 改动从应用正常入口验证。涉及数据迁移、状态恢复和幂等行为时，测试断网、重试或进程重建等受影响的路径。
