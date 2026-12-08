# PostgreSQL 与 PostGIS 设计

本文件规划 Spring Boot 后端的数据结构。迁移脚本、数据库实例和 Android Room schema 随对应业务阶段交付。

## 类型与约定

- 主键用 PostgreSQL `uuid`。业务时间用 `timestamptz` 并按 UTC 传输，旅行日用 `date`。旅行行程保存 IANA 时区名。
- 下表以 PK 和 FK 标识主键和外键。业务表默认有 `created_at` 和 `updated_at`。必需关系为 NOT NULL，可选关系明确标注。
- 内容状态使用带 CHECK 的 `text`。发布内容保存 `published_at`，隐藏或删除保存状态及可选 `deleted_at`，公开查询统一过滤不可见内容。
- 普通外键按访问路径补索引，唯一索引已覆盖的前导列无需重复索引。更新多条有顺序的记录时用事务，必要时使用可推迟的唯一约束。

## 账户、目的地和地点

| 表 | 字段与关系 | 约束与索引 |
|---|---|---|
| `users` | `id uuid PK`、`email_normalized text`、`password_hash text`、`display_name text`、`bio text`、`avatar_asset_id uuid FK media_assets`（可空）、`status text` | UNIQUE(email_normalized)。状态支持 active、disabled、deleted |
| `user_follows` | `follower_id uuid FK users`、`followee_id uuid FK users`、`created_at timestamptz` | PK(follower_id, followee_id)，CHECK 两列不同。反查索引 (followee_id, created_at DESC, follower_id)。后续阶段启用 |
| `destinations` | `id uuid PK`、`parent_id uuid FK destinations`（可空）、`kind text`、`name text`、`slug text`、`country_code char(2)`、`center geography(Point,4326)`（可空）、`summary text` | UNIQUE(slug)，索引 (parent_id, name, id)，GiST(center)。kind 限定 country、region、city，服务层校验层级和环 |
| `attractions` | `id uuid PK`、`destination_id uuid FK destinations`、`name text`、`address text`、`location geography(Point,4326)`、`summary text`、`status text` | 索引 (destination_id, name, id)，GiST(location)。公开列表只读取 active |
| `food_places` | `id uuid PK`、`destination_id uuid FK destinations`、`name text`、`category text`、`address text`、`location geography(Point,4326)`、`summary text`、`status text` | 索引 (destination_id, category, name, id) 和 GiST(location) |

地点按景点和美食场所建立两张表。目的地承载国家、区域和城市。地域合并或名称调整由运营侧更新规范 ID 与元数据。

## 攻略、图片和互动

| 表 | 字段与关系 | 约束与索引 |
|---|---|---|
| `media_assets` | `id uuid PK`、`owner_id uuid FK users`、`object_key text`、`content_type text`、`size_bytes bigint`、`width int` 与 `height int`（待校验时可空）、`upload_expires_at timestamptz`、`status text` | UNIQUE(object_key)，CHECK size_bytes > 0，索引 (owner_id, created_at DESC, id) 和 (status, upload_expires_at)。状态 pending、ready、failed、expired |
| `guides` | `id uuid PK`、`author_id uuid FK users`、`destination_id uuid FK destinations`、`title text`、`body text`、`status text`、`published_at timestamptz`（可空）、`deleted_at timestamptz`（可空） | 索引 (author_id, updated_at DESC, id)，公开部分索引 (destination_id, published_at DESC, id DESC) 和 (published_at DESC, id DESC)，条件 status = 'published' |
| `guide_images` | `guide_id uuid FK guides`、`asset_id uuid FK media_assets`、`position int`、`alt_text text`（可空） | PK(guide_id, asset_id)，UNIQUE(guide_id, position)，CHECK position >= 0，索引 (asset_id) |
| `guide_places` | `id uuid PK`、`guide_id uuid FK guides`、`attraction_id uuid FK attractions`（可空）、`food_place_id uuid FK food_places`（可空）、`position int` | CHECK 两类地点恰好一项且 position >= 0，UNIQUE(guide_id, position)，对两类地点外键各建反查索引 |
| `guide_comments` | `id uuid PK`、`guide_id uuid FK guides`、`author_id uuid FK users`、`body text`、`status text`、`deleted_at timestamptz`（可空） | 索引 (guide_id, created_at, id)、(author_id, created_at DESC, id)。MVP 平铺，后续按实际需要加回复层级 |
| `guide_likes` | `user_id uuid FK users`、`guide_id uuid FK guides`、`created_at timestamptz` | PK(user_id, guide_id)，索引 (guide_id) |
| `guide_favorites` | `user_id uuid FK users`、`guide_id uuid FK guides`、`created_at timestamptz` | PK(user_id, guide_id)，索引 (user_id, created_at DESC, guide_id DESC)、(guide_id) |

发布事务校验媒体归属和 ready 状态，再写入攻略与有序媒体关系。收藏保留为用户私有数据。点赞与收藏依赖唯一键，写入使用冲突忽略，重复删除按成功处理。隐藏攻略从公开评论、收藏读模型和详情入口过滤。

迁移应先创建用户和媒体记录，再追加可空的头像外键。清理头像媒体时可将用户的头像引用置空，保证账号仍可使用。

## 路线、行程和足迹

| 表 | 字段与关系 | 约束与索引 |
|---|---|---|
| `routes` | `id uuid PK`、`author_id uuid FK users`、`destination_id uuid FK destinations`、`title text`、`summary text`、`status text`、`published_at timestamptz`（可空） | (author_id, updated_at DESC, id)，公开索引 (destination_id, published_at DESC, id DESC) |
| `route_stops` | `id uuid PK`、`route_id uuid FK routes`、`day_number smallint`、`position int`、`attraction_id uuid FK attractions`、`food_place_id uuid FK food_places`、`custom_location geography(Point,4326)`、`label text`、`note text` | 后三类地点引用择一。UNIQUE(route_id, day_number, position)，CHECK day_number >= 1、position >= 0。对两种地点 FK 补反查索引 |
| `itineraries` | `id uuid PK`、`owner_id uuid FK users`、`source_route_id uuid FK routes`（可空）、`title text`、`start_on date`、`end_on date`、`time_zone text`、`revision bigint` | CHECK end_on >= start_on、revision >= 1，索引 (owner_id, start_on DESC, id DESC) 和 (source_route_id) |
| `itinerary_days` | `id uuid PK`、`itinerary_id uuid FK itineraries`、`trip_date date`、`note text` | UNIQUE(itinerary_id, trip_date)。事务内校验当天日期落在行程范围内 |
| `itinerary_day_stops` | `id uuid PK`、`day_id uuid FK itinerary_days`、`position int`、`attraction_id uuid FK attractions`（可空）、`food_place_id uuid FK food_places`（可空）、`label_snapshot text`、`location_snapshot geography(Point,4326)`、`planned_time time`（可空）、`note text` | UNIQUE(day_id, position)，CHECK position >= 0，至多一个地点 FK。两种地点 FK 各有反查索引 |
| `footprints` | `id uuid PK`、`owner_id uuid FK users`、`destination_id uuid FK destinations`、`itinerary_id uuid FK itineraries`（可空）、`visited_on date`、`position geography(Point,4326)`（可空）、`visibility text` | (owner_id, visited_on DESC, id DESC)、(destination_id)、(itinerary_id)，位置查询需要时再加 GiST。默认 private，后续阶段启用 |

复制路线时在一个事务内创建行程、每天和地点快照。路线变化或清理不破坏已经复制的行程，来源 FK 可置空。行程编辑对 header 和日期、地点使用同一个 revision，校验通过后原子更新。行程删除级联清理 day 和 stop，足迹中的可选来源置空。文件和用户的数据清理需要保留审核和业务归属规则，发布期前确定保留时限。

## 空间查询与支持表

启用 PostGIS 后，数据库点的坐标次序为经度、纬度。使用 `ST_MakePoint(lng, lat)` 并设置 SRID 4326 后转为 geography。附近查询先以 `ST_DWithin(location, center, radius_m)` 使用空间索引过滤，再按距离和 ID 排序。API 明确返回 latitude 和 longitude。坐标解析、范围检查和供应商坐标转换在接入时验证。

登录刷新会话存用户 FK、Token 哈希、过期和撤销时间，按用户查找会话。API 幂等记录用 (user_id, operation, key) 唯一约束，保存请求摘要、响应引用和到期时间。精确位置及私有行程由访问授权和保留规则统一保护。
