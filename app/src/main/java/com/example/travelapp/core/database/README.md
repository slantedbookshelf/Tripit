# 本地数据

Room 和 DataStore 的坐标已在 [版本目录](../../../../../../../../../gradle/libs.versions.toml) 预留。首个离线功能落地时，将 Room 数据库、DAO、Entity 和迁移放在本包下，业务 Repository 负责映射业务模型。偏好存储实现放在 `core/datastore`，通过注入的单例 DataStore 访问。
