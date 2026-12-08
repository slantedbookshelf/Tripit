# Travel App

Travel App 是一款面向自由行用户的 Android 应用，围绕旅游内容分享与旅行规划展开。产品希望让旅行者从攻略发现目的地，把地点安排进自己的行程，再分享可以复用的经验。

MVP 聚焦目的地与攻略浏览、攻略发布、收藏、基础互动和每日行程。技术初始化版提供六个页面入口和首页示例，业务实现进度见 [产品范围](docs/PRODUCT.md)。

## 技术栈

| 用途 | 技术 |
|---|---|
| 界面与导航 | Kotlin、Jetpack Compose、Material 3、Navigation Compose |
| 状态与架构 | ViewModel、StateFlow、Coroutines、Repository、单向数据流 |
| 依赖注入 | Hilt、KSP |
| 请求与 JSON | Retrofit、OkHttp、Kotlinx Serialization |
| 图片 | Coil Compose、Coil OkHttp |
| 本地存储预留 | Room、Preferences DataStore |
| 构建与版本管理 | Gradle Wrapper、Kotlin DSL、Version Catalog、Git |

后端规划采用 Java、Spring Boot、PostgreSQL、PostGIS 和 S3 兼容对象存储。地图供应商待市场范围确认。

## 工程结构

| 路径 | 用途 |
|---|---|
| `app/` | Android 应用模块、资源和设备测试 |
| `app/src/main/java/com/example/travelapp/core/` | 公共状态、网络、共享模型、设计系统与本地存储预留 |
| `app/src/main/java/com/example/travelapp/feature/` | 首页、发现、地图、行程、社区、我的 |
| `app/src/main/java/com/example/travelapp/navigation/` | 应用导航与底部标签 |
| `gradle/` | Wrapper 与版本目录 |
| `docs/` | 需求、架构、接口、阶段规划和验证记录 |

## 开发环境

- [Android Studio](https://developer.android.com/studio)，使用 Quail 4（2026.1.4）或更新且支持 AGP 9.4 的稳定版本。通过 **File → Open** 打开仓库根目录。
- Gradle JVM 使用 JDK 17。终端使用 `JAVA_HOME`，Android Studio 在 **Settings → Build, Execution, Deployment → Build Tools → Gradle** 中设置 Gradle JDK。
- 在 SDK Manager 安装 Android SDK Platform 37.1、Android SDK Build-Tools 36.0.0 和 Platform-Tools。应用最低支持 API 24，编译 API 为 37.1，目标 API 为 37。
- 首次构建需要访问 Google Maven、Maven Central 和 Gradle Plugin Portal。Wrapper 会使用本机缓存或下载锁定版本。
- 在 Device Manager 创建 API 37 AVD，或连接已启用 USB 调试且运行 API 24 或更高版本的真机。测试新版系统行为时使用 API 37。
- Studio 通常会生成本机的 `local.properties`。命令行也可以通过 `ANDROID_HOME` 指定 SDK 路径。
- 本机用于初始化验证的 SDK 在 `.android-sdk/`，`local.properties` 已指向这个目录。重新克隆项目时在各自环境配置 SDK。

## 编译、运行与测试

在仓库根目录运行以下 PowerShell 命令。macOS 和 Linux 把 `.\gradlew.bat` 换成 `sh ./gradlew`。

```powershell
.\gradlew.bat --version
.\gradlew.bat :app:tasks
.\gradlew.bat :app:assembleDebug :app:lintDebug :app:testDebugUnitTest
.\gradlew.bat :app:assembleRelease
```

有设备后，在 Studio 选择 `app` 和目标设备，点击 **Run**。也可执行以下命令。

```powershell
.\gradlew.bat :app:installDebug
adb shell am start -n com.example.travelapp.debug/com.example.travelapp.MainActivity
.\gradlew.bat :app:connectedDebugAndroidTest
```

本机如未把 Platform-Tools 加入 PATH，可将上面的 `adb` 替换为 `.\.android-sdk\platform-tools\adb.exe`。

Debug APK 路径为 `app/build/outputs/apk/debug/app-debug.apk`。Release 启用 R8 和资源压缩。正式签名稍后由项目负责人配置。

## 配置和进度

- `com.example.travelapp` 是可更换的命名空间及 application ID，Debug 追加 `.debug`。发布前确认反向域名、品牌名称与图标。
- 首页使用本地数据，包含发现与行程入口。其余五页提供用途说明和导航落点。
- Retrofit 的默认地址是保留域名 `https://api.example.invalid/`。基础应用可以离线启动。后端就绪后，可用 `-PtravelApiBaseUrl=https://api.your-domain.example/` 设置公开 HTTPS 基地址。
- 现阶段启动无需 API 密钥。地图 key、后端签名密钥、对象存储凭据和正式签名待相应阶段配置。服务器凭据只由服务器侧管理。
- 环境检查、构建与运行结果见 [执行报告](docs/INITIALIZATION_REPORT.md)。

## 文档索引

| 文档 | 用途 |
|---|---|
| [AGENTS.md](AGENTS.md) | 后续 Codex 会话的开发入口 |
| [PRODUCT.md](docs/PRODUCT.md) | 目标用户、MVP 与产品路线 |
| [TECH_ARCHITECTURE.md](docs/TECH_ARCHITECTURE.md) | 依赖方向和客户端、服务端设计 |
| [PROJECT_STRUCTURE.md](docs/PROJECT_STRUCTURE.md) | 实际源码结构和新增文件位置 |
| [DATABASE_DESIGN.md](docs/DATABASE_DESIGN.md) | PostgreSQL、PostGIS 表与索引规划 |
| [API_DESIGN.md](docs/API_DESIGN.md) | 面向 Android 与未来客户端的 REST 契约 |
| [DEVELOPMENT_PLAN.md](docs/DEVELOPMENT_PLAN.md) | 八个阶段的目标、交付物、验收 |
| [CODING_STANDARDS.md](docs/CODING_STANDARDS.md) | Kotlin、Compose、日志和 Git 规范 |
| [CHANGELOG.md](docs/CHANGELOG.md) | 重要变更 |
| [INITIALIZATION_REPORT.md](docs/INITIALIZATION_REPORT.md) | 项目现状、交付文件与验证结果 |
