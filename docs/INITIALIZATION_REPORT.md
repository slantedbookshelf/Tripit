# 初始化执行报告

## 开工前的现状

2026-12-06 检查 `D:/Files/WorkSpace/vibe-coding/Tripit`。目录为空，既无上一层 Git 工作树，也无 Android 工程、源码或 Gradle 配置。本次初始化本地 Git 仓库，当前分支为 `main`，项目文件等待首次提交。

| 项目 | 检查结果 |
|---|---|
| JDK | `JAVA_HOME` 下有 Microsoft OpenJDK 17.0.15，Wrapper 确认运行在该 JDK 上 |
| Gradle | PATH 无全局 Gradle。本机分发缓存含 9.7.1，生成并验证了标准 Wrapper |
| Android Studio | 常见安装目录、注册表及 PATH 未找到可用安装 |
| Android SDK | 常见 SDK 位置未发现安装，`ANDROID_HOME` / `ANDROID_SDK_ROOT` 无值 |
| 设备工具 | PATH 无 Android Emulator 或官方 Platform-Tools，常见位置未找到 AVD |
| 文档和仓库访问 | Context7 MCP 没有暴露在本会话，直连 Context7 未成功。用 Android Developers、Kotlin、各库发布页和 Maven 元数据核对。Google Maven 与 Maven Central 在允许联网的构建环境可访问 |

用户确认 Google SDK 许可后，通过官方 Android CLI 在项目内的 `.android-sdk/` 安装 Android SDK Platform 37.0、37.1 和 Build-Tools 36.0.0，并生成本机 `local.properties`。Gradle 随后补装了 Platform-Tools 37.0.3。这两处路径由 Git 忽略。

## 最终选型与取舍

- **单模块 `:app`**。按 feature 和 core 分包，尽早建立单向依赖，控制学习和构建成本。保留将来按业务拆模块的路径。
- **AGP 9.4.1、Gradle 9.7.1、JDK 17、Kotlin 2.5.0**。AGP 9.4 支持 API 37，最低要求 Gradle 9.6 和 JDK 17。Kotlin 官方把 AGP 9.4.1 和 Gradle 9.7.1 列入该版本兼容范围。AGP 内建 Kotlin 与同版 Compose Compiler、Serialization 插件配套。Gradle 版本选用本机已有且处于兼容范围的稳定版本。 [AGP 9.4](https://developer.android.com/build/releases/agp-9-4-0-release-notes) · [Kotlin 兼容矩阵](https://kotlinlang.org/docs/gradle-configure-project.html) · [Gradle 校验值](https://gradle.org/release-checksums/)
- **Compose BOM 2026.11.01、Material 3、Navigation Compose 2.10.2**。使用 BOM 协调 Compose 依赖。构建时根据 AAR 声明确定 min 24、compile 37.1、target 37。 [Compose UI 版本说明](https://developer.android.com/jetpack/androidx/releases/compose-ui) · [AndroidX 版本](https://developer.android.com/jetpack/androidx/versions)
- **Hilt 2.61 和 KSP 2.3.15**。应用和 ViewModel 使用构造器依赖注入。用 Kotlin 2.5.0 的编译器和插件，应用语言和 API 级别固定为 2.4，匹配实测 Hilt 元数据上限。 [Hilt 发布记录](https://github.com/google/dagger/releases) · [KSP 发布记录](https://github.com/google/ksp/releases) · [Kotlin 编译选项](https://kotlinlang.org/docs/compiler-reference.html)
- **Retrofit 3.0.0、OkHttp 5.5.1、Kotlinx Serialization 1.13.0、Coil 3.6.3**。保留声明式 API、统一 HTTP 和 Kotlin JSON 序列化。再通过 Coil 为后续 Compose 图片提供加载能力。 [Retrofit Converter](https://central.sonatype.com/artifact/com.squareup.retrofit2/converter-kotlinx-serialization) · [OkHttp](https://central.sonatype.com/artifact/com.squareup.okhttp3/okhttp/5.5.1) · [Serialization](https://github.com/Kotlin/kotlinx.serialization/releases) · [Coil](https://coil-kt.github.io/coil/changelog/)
- **Room 2.8.5 和 DataStore 1.3.0**。只预留版本目录和本地数据职责。随业务落地时再接入数据库、DAO 和偏好实例。 [AndroidX 版本](https://developer.android.com/jetpack/androidx/versions)

## 创建文件

| 范围 | 文件 |
|---|---|
| 工程根目录 | `.gitattributes`、`.gitignore`、`AGENTS.md`、`README.md`、`settings.gradle.kts`、`build.gradle.kts`、`gradle.properties`、`gradlew`、`gradlew.bat` |
| 依赖和 Wrapper | `gradle/libs.versions.toml`、`gradle/wrapper/gradle-wrapper.properties`、`gradle/wrapper/gradle-wrapper.jar` |
| 应用与入口 | `app/build.gradle.kts`、`app/src/main/AndroidManifest.xml`、`MainActivity.kt`、`TravelApplication.kt` |
| 共用代码 | `core/common/AppError.kt`、`AppLog.kt`、`UiState.kt`，`core/database/README.md`，`core/model/GeoPoint.kt`，`core/network/NetworkModule.kt`、`NetworkResult.kt`，`core/designsystem/TravelTheme.kt`、`ScreenContent.kt`、`StateContent.kt` |
| 页面与导航 | `navigation/TravelApp.kt`，`feature/home/HomeScreen.kt`、`HomeViewModel.kt`、`data/HomeRepository.kt`，`feature/discover/DiscoverScreen.kt`，`feature/map/MapScreen.kt`、`MapCameraController.kt`，`feature/itinerary/ItineraryScreen.kt`，`feature/community/CommunityScreen.kt`，`feature/profile/ProfileScreen.kt` |
| 资源与测试 | `values/strings.xml`、浅色与深色 `themes.xml`、`drawable/ic_{travel,home,discover,map,itinerary,community,profile}.xml`、`xml/data_extraction_rules.xml`、`NavigationTest.kt` |
| 文档 | `docs/` 下的产品需求、技术架构、项目结构、数据库、API、开发计划、编码规范、变更日志和本报告。作用见 [README 的文档索引](../README.md#文档索引) |

源码和测试的完整目录见 [项目结构](PROJECT_STRUCTURE.md)。

## 初始化内容

- Android 启动入口、Debug 和 Release 构建配置、浅色及深色主题、占位包名和图标。
- 六个底部入口和共享返回栈，首页可通过本地 Repository 展示两个快捷动作。其余五页提供各业务的页面落点。
- 首页演示 Hilt、ViewModel、StateFlow 与 Compose 生命周期状态收集。通用组件覆盖 Loading、Success、Error、Empty。
- Hilt 网络配置、基础错误映射与 Debug 状态码日志，Coil、持久化预留和供应商无关的地图坐标与相机接口。

## 实际验证

| 检查项 | 结果 |
|---|---|
| `gradlew.bat --version` | 通过，Gradle 9.7.1 / JDK 17.0.15。Wrapper JAR 的 SHA-256 与官方一致 |
| `:app:tasks --all` | 通过，Gradle 解析构建插件并载入 Debug、Release、KSP、Hilt 与测试任务 |
| `debugRuntimeClasspath`、`debugAndroidTestRuntimeClasspath` | 依赖报告通过。Compose、Navigation、OkHttp、Coil 和设备测试依赖均已解析，依赖树中无 FAILED 项 |
| 静态检查 | 校验 Kotlin 文件包与目录、Android XML、字符串与图标引用、版本目录、49 段 API JSON 示例、文档本地链接与 Wrapper 校验值 |
| Android Studio Gradle Sync | 本机没有找到可用 Studio，通过命令行完成项目配置阶段检查 |
| `:app:assembleDebug` | 通过，生成 `app/build/outputs/apk/debug/app-debug.apk`，已核对入口和包名并通过签名校验 |
| `:app:assembleRelease` | 通过，R8、资源压缩和 Release 致命问题 Lint 完成。产物为 `app/build/outputs/apk/release/app-release-unsigned.apk` |
| `:app:lintDebug` | 通过，0 个错误、2 个警告。HTML 报告在 `app/build/reports/lint-results-debug.html` |
| `:app:testDebugUnitTest` | Gradle 报 `NO-SOURCE`，当前只有设备测试用例 |
| `:app:assembleDebugAndroidTest` | 通过，生成 `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`，签名校验通过 |
| `:app:connectedDebugAndroidTest` | 已有两个用例，覆盖六个标签、首页快捷入口和返回首页。ADB 未发现已连接设备，Android CLI 未发现 AVD，设备测试尚未执行 |

构建排查中补齐 SDK，并在网络连接重置后重试依赖下载。使用当前 Compose 的最低编译与设备 API 要求，通过 Kotlin 2.4 元数据兼容 Hilt。测试代码使用 Compose Testing v2，处理了旧测试 API 分析时的 Lint 异常。修正了本机 SDK 路径的 Windows 属性转义、冲突的字符串资源和备份规则。

最终验证的五项 Gradle 命令整体返回 `BUILD SUCCESSFUL`。Lint 提示有更新的 Gradle 版本可用，工程保留已验证的 9.7.1。另一项提示 Android 11 及以下应声明备份内容，当前清单已显式设为 `android:fullBackupContent="false"`，保留该提示供后续制定备份策略时查看。

## 待完成与下一步

在 Android Studio 打开根目录，用 JDK 17 完成 Sync。通过 Device Manager 创建 API 37 AVD 或连接 API 24 及以上的真机，依 [README](../README.md#编译运行与测试) 的命令安装 APK 与运行设备测试。项目首次在其他机器打开时也需要配置 Android SDK Platform 37.1、Build-Tools 36.0.0 和 Platform-Tools。这个阶段无需 API 密钥。

首发市场、正式应用 ID 和品牌由项目负责人确认。后端、数据库实施、账号、攻略发布、地图 SDK 和真实持久化按开发计划落地。接入时再配置 API 地址、地图 key、后端侧密钥和正式签名。

阶段 2 建议先做**发现页目的地列表 → 目的地详情 → 返回并保留列表位置**。以本地样例覆盖 Loading、Empty、Error 与 Success，完成设备端导航验收后再接入真实数据。
