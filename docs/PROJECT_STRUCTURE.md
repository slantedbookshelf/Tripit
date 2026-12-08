# 项目目录

```text
Travel App 工程根目录
├── .gitattributes
├── .gitignore
├── AGENTS.md
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── androidTest/java/com/example/travelapp/NavigationTest.kt
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/example/travelapp/
│           │   ├── MainActivity.kt / TravelApplication.kt
│           │   ├── navigation/TravelApp.kt
│           │   ├── core/
│           │   │   ├── common/          # AppError、AppLog、UiState
│           │   │   ├── database/        # Room 接入说明
│           │   │   ├── designsystem/    # 主题、通用页面和状态渲染
│           │   │   ├── model/           # WGS 84 坐标模型
│           │   │   └── network/         # Hilt 网络模块、请求结果与错误映射
│           │   └── feature/
│           │       ├── home/            # HomeScreen、HomeViewModel、data/HomeRepository
│           │       ├── discover/        # 发现页
│           │       ├── map/             # 地图页、MapCameraController
│           │       ├── itinerary/       # 行程页
│           │       ├── community/       # 社区页
│           │       └── profile/         # 我的页
│           └── res/
│               ├── drawable/            # 启动器与底栏图标
│               ├── values/              # 文本和浅色窗口主题
│               ├── values-night/        # 深色窗口主题
│               └── xml/                 # Android 12+ 的备份与设备数据迁移规则
└── docs/
```

`src/main/java` 是当前 Android 源码根目录，Kotlin 文件也由这里编译。实际源码只有一个 Gradle 应用模块。

## 新增文件放置方式

| 类别 | 位置 |
|---|---|
| 新页面 | 相应的 `feature/<name>/<Name>Screen.kt`。有业务状态时使用同包 ViewModel，由导航层注册路由 |
| 新业务 | 在 `feature` 下按领域命名。业务数据访问逐步放入 `data` 子包，已有首页可参考 |
| 公共组件 | `core/designsystem`，如状态页面、按钮样式和主题 |
| Retrofit 共用配置 | `core/network` |
| 业务接口和 DTO | 该业务的 `feature/<name>/data/remote`，接口和 DTO 随业务创建 |
| 业务模型 | 单业务留在对应 feature，跨业务模型迁至 `core/model` |
| Room | 需要离线能力后把 DAO、Entity、数据库和迁移放入 `core/database` |
| Android 资源 | `app/src/main/res/` |
| 设备测试与 JVM 测试 | 设备测试放 `app/src/androidTest/`，增加 JVM 测试时使用 `app/src/test/` |
