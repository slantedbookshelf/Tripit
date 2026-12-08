# 技术架构

## Android 工程边界

当前使用单模块。Compose 的状态渲染接近 Vue 响应式组件，ViewModel 管理页面状态，Repository 负责数据访问，Hilt 统一组装对象。这样能从一个 Gradle 模块开始学习和调试，同时保留按业务拆分的路径。

```text
MainActivity → TravelTheme → navigation → feature/<name> 页面
                                           ↓ 事件 / ↑ 状态
                                     feature ViewModel
                                           ↓
                                     feature Repository
                                     ↓                 ↓
                              core/network       core/database、偏好存储（规划）
```

页和 ViewModel 依赖本业务 Repository。跨模块传参用 ID 或 `core/model` 模型。共享设计系统使用公共状态，公共状态与共享模型不导入业务包。DTO 由对应数据实现消费，Repository 在 API DTO、Room Entity 和业务模型之间做映射。导航层持有 NavController，把导航动作以回调交给页面。实际示例是首页 `HomeRepository → HomeViewModel → HomeScreen`。

## 状态和事件

- ViewModel 暴露只读 StateFlow，页面使用 `collectAsStateWithLifecycle()`。用户点击经事件函数进入 ViewModel。对于纯导航，页面调用由导航层提供的回调。
- `UiState` 有 Loading、Success、Error、Empty 四种状态。`StateContent` 按状态展示内容、进度、空态或重试。列表刷新、分页和表单在各自页面状态中保存已有内容和提交状态。
- 首页使用同步本地示例。以后在 ViewModel 使用 `viewModelScope`，让可取消请求随页面生命周期管理。需要在进程重建后恢复的轻量输入放入 SavedStateHandle，行程数据持久化到数据层。

## 网络、日志与错误

- Hilt 构建单例 Retrofit、OkHttp 和 Json。API 地址由 Gradle 属性设置，只接受无凭据的 HTTPS 基地址。接口按业务放在数据层，按 `api/v1/` 相对路径声明。
- Kotlinx Serialization 支持强类型 DTO，容许后端增加字段。HTTP 状态和契约中的业务错误码共同决定怎么处理失败。现有 `apiCall` 映射 401、403、其他 HTTP 状态、解码和 IO 错误，保留协程取消和未预计的编程异常。稳定错误码和 `requestId` 在真实接口接入时从失败响应体提取。
- Debug 的 HTTP 日志只记录状态码。统一网络入口不得记录 URL、请求体、账号、Token、位置或上传签名。未来按 `requestId` 和错误码定位问题。
- 发现列表和读取型请求可以按场景重试，写入请求按幂等契约处理。App UI 将错误映射为字符串资源和相应操作。

## 本地存储

- Room 计划用于离线行程、地点快照和缓存。首次接入时定义 Entity、DAO、schema 导出、迁移和数据清理。行程排序更新在事务内完成，按用户隔离缓存。
- Preferences DataStore 用于主题、筛选偏好或新手引导标记。Refresh Token 规划加密存储，由 Android Keystore 管理加密密钥。DataStore 本身不提供密钥保护。
- Coil 支持 Compose 图片占位、加载错误状态和列表尺寸约束。服务端提供明确尺寸的缩略图，避免列表加载原图。

## 地图抽象

共享 `GeoPoint` 使用 WGS 84。`MapCameraController` 预留对地图相机的操作入口。供应商适配器管理 SDK 初始化、视图生命周期、坐标与相机转换。未来按需求加入标记、点击和搜索接口。领域层与后端 API 统一传 WGS 84。高德使用的坐标要求在适配边界处理，来源和转换需要验证。首发中国市场优先评估高德，海外评估 Google Maps。发布前确认设备支持、合规要求、配额和数据许可。

## 后端、登录与上传规划

- Spring Boot 承载版本化 REST API 和授权逻辑，PostgreSQL 存储业务数据，PostGIS 支持距离查询。S3 兼容存储承载图片，DB 保存媒体元数据和对象引用。
- 登录服务签发短时 Access Token 与可轮换 Refresh Token。客户端只对自有 API 附加 Access Token，串行合并并发刷新，刷新失败清除会话并提示重新登录。服务端校验记录所有权，撤销刷新会话，按范围限流。
- 客户端先申请带大小和类型约束的预签名上传，再直传对象存储、提交完成请求。服务端校验对象大小、类型和所有权，再允许绑定内容。对象存储凭据由服务器持有。图片处理时清理可暴露精确位置的 EXIF 数据。
- 业务扩大后可以依赖同一版本目录拆成 `:core:network`、`:core:designsystem` 与 `:feature:*`。从需要独立依赖、编译或维护的边界开始拆分。

## 选型依据

AGP 9.4 支持 API 37.1，最低 Gradle 9.6 与 JDK 17。使用缓存可用的稳定 Gradle 9.7.1，配合 Kotlin 2.5.0 兼容矩阵。AGP 使用内建 Kotlin，Compose Compiler 和序列化插件均与 Kotlin 编译器版本对齐。应用源码采用 Kotlin 2.4 的语言与 API 级别，以兼容 Hilt 2.61 的元数据读取。Compose BOM 管理 Compose 与 Material 3 的兼容版本。当前 Compose 与 Navigation 依赖要求编译 API 37.1 和最低 API 24。具体锁定值以 [版本目录](../gradle/libs.versions.toml) 为准。 [AGP 9.4](https://developer.android.com/build/releases/agp-9-4-0-release-notes) · [Kotlin Gradle 兼容矩阵](https://kotlinlang.org/docs/gradle-configure-project.html) · [Kotlin 编译选项](https://kotlinlang.org/docs/compiler-reference.html) · [Compose UI 版本说明](https://developer.android.com/jetpack/androidx/releases/compose-ui)
