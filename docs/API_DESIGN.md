# REST API 契约 v1

本文用于 Android、未来 Web 客户端和后端实施。路径相对于服务根 URL。客户端工程目前配置了 Retrofit，表中业务接口属于待实现契约。

## 通用规则

- 路径以 `/api/v1` 开头。请求 JSON 和响应 JSON 使用 UTF-8。CDN 下载和对象存储直传使用各自 URL。
- 表中的 **公开** 可匿名访问。登录后同一路径可返回调用者相关状态。**用户** 需传 `Authorization: Bearer <accessToken>`，且资源操作校验所有权。**会话** 使用请求体内的 Refresh Token。
- UUID 用标准字符串，时间戳用 ISO 8601 UTC，日期用 YYYY-MM-DD，坐标用 WGS 84。对象路径参数用 `{id}` 表示。
- 列表查询使用 `limit`（默认 20，范围 1–50）与不透明 `cursor`。排序按业务主键加 ID 固定，`nextCursor: null` 表示尾页。同一个游标只在相同过滤条件下使用。
- 表中示例 URL 的 `{user}`、`{city}`、`{guide}`、`{place}`、`{route}`、`{trip}`、`{day}`、`{comment}`、`{upload}` 表示实际 UUID。正文里的 `"CITY"` 等大写值同样表示实际 UUID。
- 响应表列描述下方统一信封中的 `data` 示例。创建通常返回 201，读取、修改和删除返回 200。删除和登出成功返回 `data: null`。请求体示例为 `—` 时传空体。
- 攻略发布、路线发布、行程创建含路线复制、评论和申请上传使用 `Idempotency-Key`。同一用户、操作、键和载荷 24 小时内返回原结果。键相同而载荷变化返回 409。
- 客户端用稳定的错误码分支，再根据 HTTP 状态做通用回退。`message` 用于诊断，用户文案由客户端本地化。

```json
{
  "code": "OK",
  "message": null,
  "requestId": "01f7e52b4b2f",
  "data": {
    "items": [
      {"id": "a931968a-41bd-4760-8798-2844f8ae2366", "name": "杭州"}
    ],
    "nextCursor": null
  }
}
```

```json
{
  "code": "VALIDATION_ERROR",
  "message": "Title is required",
  "requestId": "72f5f2b18caa",
  "data": null,
  "fieldErrors": {"title": "REQUIRED"}
}
```

| HTTP | 错误码 | 场景 |
|---|---|---|
| 400 | `VALIDATION_ERROR`、`INVALID_CURSOR` | 无效字段、日期、排序或分页条件 |
| 401 | `UNAUTHENTICATED`、`INVALID_CREDENTIALS`、`SESSION_EXPIRED` | 认证缺失或 token 失效 |
| 403 | `FORBIDDEN` | 禁止操作当前资源 |
| 404 | `NOT_FOUND` | 无有效可见记录。未授权可见的私有资源读取也返回 404 |
| 409 | `CONFLICT`、`REVISION_MISMATCH`、`IDEMPOTENCY_CONFLICT` | 重复注册、行程过期版本或幂等键冲突 |
| 413 | `FILE_TOO_LARGE` | 媒体超过最大大小 |
| 415 | `UNSUPPORTED_MEDIA_TYPE` | 未允许的文件类型 |
| 422 | `MEDIA_NOT_READY`、`INVALID_PLACE` | 媒体未就绪或地点不符合业务约束 |
| 429 | `RATE_LIMITED` | 限流，按 `Retry-After` 退避 |
| 500 / 503 | `INTERNAL_ERROR`、`UNAVAILABLE` | 服务错误或暂不可用 |

各表列出需特别处理的业务失败。所有请求都可能遇到通用验证、限流或服务错误。以下表路径省略共同前缀 `/api/v1`。

## 用户

账号示例按邮箱和密码规划，产品需要在阶段 3 确认登录方式。密码只在认证请求体传送。公开用户概要不返回邮箱、登录字段或私有数据。登录和刷新响应携带 Access 与 Refresh Token，以及 Access Token 有效秒数。

| 方法和请求示例 | 参数或请求体示例 | 响应 data 示例 | 认证 | 特有错误 |
|---|---|---|---|---|
| POST `/auth/register` | `{"email":"reader@example.com","password":"example-passphrase","displayName":"行旅者"}` | `{"id":"USER","displayName":"行旅者"}` | 公开 | CONFLICT |
| POST `/auth/login` | `{"email":"reader@example.com","password":"example-passphrase"}` | `{"accessToken":"access","refreshToken":"refresh","expiresIn":900}` | 公开 | INVALID_CREDENTIALS |
| POST `/auth/refresh` | `{"refreshToken":"refresh"}` | `{"accessToken":"new-access","refreshToken":"new-refresh","expiresIn":900}` | 会话 | SESSION_EXPIRED |
| POST `/auth/logout` | `{"refreshToken":"new-refresh"}` | `null` | 会话 | VALIDATION_ERROR |
| GET `/users/me` | — | `{"id":"USER","displayName":"行旅者","email":"reader@example.com"}` | 用户 | UNAUTHENTICATED |
| PATCH `/users/me` | `{"displayName":"新名字","bio":"周末旅行","avatarAssetId":"ASSET"}` | `{"id":"USER","displayName":"新名字","bio":"周末旅行","avatarUrl":"https://images.example.invalid/avatar.webp"}` | 用户 | MEDIA_NOT_READY |
| GET `/users/{user}` | — | `{"id":"USER","displayName":"行旅者","bio":"周末旅行"}` | 公开 | NOT_FOUND |

## 目的地

列表参数 `parentId`、`kind`、`q` 可组合。按归一化名称和 ID 排序。详情可返回经纬度方便衔接地图。

| 方法和请求示例 | 参数或请求体示例 | 响应 data 示例 | 认证 | 特有错误 |
|---|---|---|---|---|
| GET `/destinations?kind=city&q=杭州&limit=20` | kind 为 country、region 或 city，q 是名称关键词 | `{"items":[{"id":"CITY","kind":"city","name":"杭州"}],"nextCursor":null}` | 公开 | INVALID_CURSOR |
| GET `/destinations/{city}` | — | `{"id":"CITY","name":"杭州","kind":"city","latitude":30.27,"longitude":120.15}` | 公开 | NOT_FOUND |

## 攻略

列表按 `publishedAt DESC, id DESC` 排序，可用 destinationId 和 authorId 过滤。标题、正文和 imageAssetIds 分别规划最多 120 字、20,000 字和 9 张图。服务端仅接受归属当前用户的已验收图片。可选的 `places` 为有序地点引用，每项包含 `attractionId` 或 `foodPlaceId`，在行程编辑时可复用同一地点 ID。`publicationStatus` 用于显式提交发布，审核启用时可返回 pendingReview。

| 方法和请求示例 | 参数或请求体示例 | 响应 data 示例 | 认证 | 特有错误 |
|---|---|---|---|---|
| GET `/guides?destinationId={city}&limit=20` | destinationId、authorId、分页 | `{"items":[{"id":"GUIDE","title":"周末杭州","publishedAt":"2026-12-06T01:00:00Z"}],"nextCursor":null}` | 公开 | INVALID_CURSOR |
| GET `/users/me/guides?status=draft&limit=20` | status 可省略，按最近编辑排序 | `{"items":[{"id":"GUIDE","publicationStatus":"draft","title":"周末杭州"}],"nextCursor":null}` | 用户 | INVALID_CURSOR |
| GET `/guides/{guide}` | — | `{"id":"GUIDE","authorId":"USER","destinationId":"CITY","title":"周末杭州","body":"推荐沿湖步行","images":[],"places":[{"attractionId":"PLACE"}],"likedByMe":false,"favoritedByMe":false}` | 公开 | NOT_FOUND |
| POST `/guides` | `{"destinationId":"CITY","title":"周末杭州","body":"推荐沿湖步行","imageAssetIds":["ASSET"],"places":[{"attractionId":"PLACE"}],"publicationStatus":"published"}` | `{"id":"GUIDE","title":"周末杭州","publicationStatus":"published"}` | 用户 | MEDIA_NOT_READY、INVALID_PLACE、IDEMPOTENCY_CONFLICT |
| PATCH `/guides/{guide}` | `{"title":"杭州两日游","imageAssetIds":[]}`，按字段修改 | `{"id":"GUIDE","title":"杭州两日游","publicationStatus":"published"}` | 用户 | NOT_FOUND、FORBIDDEN、MEDIA_NOT_READY |
| DELETE `/guides/{guide}` | — | `null` | 用户 | NOT_FOUND、FORBIDDEN |

公开详情允许作者读取自己的草稿。匿名详情中 `likedByMe` 与 `favoritedByMe` 固定为 false。需要重复提交在编辑阶段发布的 PATCH 时同样传幂等键。

## 景点与美食

列表默认按名称与 ID 排序。附近模式提供 latitude、longitude、radiusMeters 三项，半径 100–20,000 米。加上目的地筛选时两者同时生效。此模式按距离升序和 ID 排序，并返回 distanceMeters。

| 方法和请求示例 | 参数或请求体示例 | 响应 data 示例 | 认证 | 特有错误 |
|---|---|---|---|---|
| GET `/attractions?destinationId={city}&limit=20` | destinationId、附近三项、分页 | `{"items":[{"id":"PLACE","name":"西湖","latitude":30.24,"longitude":120.15}],"nextCursor":null}` | 公开 | INVALID_CURSOR、VALIDATION_ERROR |
| GET `/attractions/{place}` | — | `{"id":"PLACE","name":"西湖","summary":"湖滨风景区","latitude":30.24,"longitude":120.15}` | 公开 | NOT_FOUND |
| GET `/food-places?latitude=30.24&longitude=120.15&radiusMeters=2000` | destinationId、category、附近三项、分页 | `{"items":[{"id":"PLACE","name":"湖滨面馆","category":"local-food","distanceMeters":420}],"nextCursor":null}` | 公开 | INVALID_CURSOR、VALIDATION_ERROR |
| GET `/food-places/{place}` | — | `{"id":"PLACE","name":"湖滨面馆","category":"local-food","latitude":30.24,"longitude":120.16}` | 公开 | NOT_FOUND |

## 路线

路线按天组织地点。每个站点选择 `attractionId`、`foodPlaceId` 或自定义 `location` 其一。未发布路线仅作者可见，列表按发布时间和 ID 排序。

| 方法和请求示例 | 参数或请求体示例 | 响应 data 示例 | 认证 | 特有错误 |
|---|---|---|---|---|
| GET `/routes?destinationId={city}` | destinationId、分页 | `{"items":[{"id":"ROUTE","title":"西湖一日"}],"nextCursor":null}` | 公开 | INVALID_CURSOR |
| GET `/routes/{route}` | — | `{"id":"ROUTE","title":"西湖一日","stops":[{"dayNumber":1,"position":0,"attractionId":"PLACE","label":"西湖"}]}` | 公开 | NOT_FOUND |
| POST `/routes` | `{"destinationId":"CITY","title":"西湖一日","summary":"步行线","stops":[{"dayNumber":1,"position":0,"attractionId":"PLACE","label":"西湖"}]}` | `{"id":"ROUTE","title":"西湖一日","publicationStatus":"published"}` | 用户 | INVALID_PLACE、IDEMPOTENCY_CONFLICT |
| PATCH `/routes/{route}` | `{"title":"西湖步行一日"}`，提供 stops 时整体替换 | `{"id":"ROUTE","title":"西湖步行一日"}` | 用户 | FORBIDDEN、NOT_FOUND、INVALID_PLACE |
| DELETE `/routes/{route}` | — | `null` | 用户 | FORBIDDEN、NOT_FOUND |

## 行程

行程只对所有者可访问。创建时可传 `sourceRouteId`，按路线生成独立地点快照和每日安排。行程更新和每日编辑需要当前 revision，服务器提交后返回新版本。每日地点整体替换，数组序号即展示顺序。已保存地点继续提交原 stopId，新地点省略 stopId。日期始终用行程的 timeZone 解析。

| 方法和请求示例 | 参数或请求体示例 | 响应 data 示例 | 认证 | 特有错误 |
|---|---|---|---|---|
| GET `/itineraries?limit=20` | 分页，按出发日和 ID 降序 | `{"items":[{"id":"TRIP","title":"我的杭州行"}],"nextCursor":null}` | 用户 | INVALID_CURSOR |
| POST `/itineraries` | `{"title":"我的杭州行","startOn":"2026-12-20","endOn":"2026-12-21","timeZone":"Asia/Shanghai","sourceRouteId":"ROUTE"}` | `{"id":"TRIP","title":"我的杭州行","revision":1}` | 用户 | NOT_FOUND、VALIDATION_ERROR、IDEMPOTENCY_CONFLICT |
| GET `/itineraries/{trip}` | — | `{"id":"TRIP","title":"我的杭州行","revision":1,"days":[{"id":"DAY","tripDate":"2026-12-20","stops":[]}]}` | 用户 | NOT_FOUND |
| PATCH `/itineraries/{trip}` | `{"title":"杭州周年旅行","revision":1}` | `{"id":"TRIP","title":"杭州周年旅行","revision":2}` | 用户 | NOT_FOUND、REVISION_MISMATCH |
| PUT `/itineraries/{trip}/days/{day}` | `{"revision":2,"note":"沿湖走","stops":[{"attractionId":"PLACE","label":"西湖","plannedTime":"09:00"}]}` | `{"id":"DAY","tripDate":"2026-12-20","revision":3,"stops":[{"id":"STOP","label":"西湖","plannedTime":"09:00"}]}` | 用户 | NOT_FOUND、INVALID_PLACE、REVISION_MISMATCH |
| DELETE `/itineraries/{trip}` | — | `null` | 用户 | NOT_FOUND |

日期范围调整时添加新日期对应的空日。缩短范围会丢失已有日期安排时返回 CONFLICT，由客户端引导用户先移动或删除地点。

## 评论、收藏、点赞

评论按创建时间和 ID 正序排列，最多 1000 字。点赞和收藏 PUT、DELETE 都是幂等写操作。只有当前用户能读取自己的收藏列表。

| 模块 · 方法和请求示例 | 参数或请求体示例 | 响应 data 示例 | 认证 | 特有错误 |
|---|---|---|---|---|
| 评论 · GET `/guides/{guide}/comments?limit=20` | 分页 | `{"items":[{"id":"COMMENT","authorId":"USER","body":"适合春游"}],"nextCursor":null}` | 公开 | NOT_FOUND、INVALID_CURSOR |
| 评论 · POST `/guides/{guide}/comments` | `{"body":"适合春游"}` | `{"id":"COMMENT","authorId":"USER","body":"适合春游"}` | 用户 | NOT_FOUND、IDEMPOTENCY_CONFLICT |
| 评论 · DELETE `/guides/{guide}/comments/{comment}` | — | `null` | 用户 | NOT_FOUND、FORBIDDEN |
| 收藏 · GET `/users/me/favorites?limit=20` | 分页，按收藏时间与攻略 ID 降序 | `{"items":[{"guideId":"GUIDE","title":"周末杭州"}],"nextCursor":null}` | 用户 | INVALID_CURSOR |
| 收藏 · PUT `/guides/{guide}/favorite` | — | `{"favoritedByMe":true}` | 用户 | NOT_FOUND |
| 收藏 · DELETE `/guides/{guide}/favorite` | — | `null` | 用户 | NOT_FOUND |
| 点赞 · PUT `/guides/{guide}/like` | — | `{"likedByMe":true,"likeCount":1}` | 用户 | NOT_FOUND |
| 点赞 · DELETE `/guides/{guide}/like` | — | `null` | 用户 | NOT_FOUND |

## 文件上传

上传限 JPEG、PNG、WebP，初始最大 10 MiB。预签 URL 有短时效，仅授权指定对象。客户端发送原始二进制和响应提供的签名头。签名过期后重新申请，上传完成的幂等确认可重复。服务端验收后返回可绑定的 assetId。

| 方法和请求示例 | 参数或请求体示例 | 响应示例 | 认证 | 特有错误 |
|---|---|---|---|---|
| POST `/uploads` | `{"purpose":"guideImage","contentType":"image/jpeg","sizeBytes":840319}` | data `{"uploadId":"UPLOAD","uploadUrl":"https://objects.example.invalid/upload","headers":{"Content-Type":"image/jpeg"},"expiresAt":"2026-12-06T08:05:00Z"}` | 用户 | FILE_TOO_LARGE、UNSUPPORTED_MEDIA_TYPE、IDEMPOTENCY_CONFLICT |
| PUT 返回的 `uploadUrl` | 原始文件，带 upload 响应中的 headers | 对象存储 200，空响应 | 预签名 | 403 签名过期或失配 |
| POST `/uploads/{upload}/complete` | — | data `{"assetId":"ASSET","status":"ready"}` | 用户 | MEDIA_NOT_READY、NOT_FOUND、FORBIDDEN |

对象未通过大小、类型或归属校验时不发放可绑定的 assetId。后续引入异步媒体处理时增加状态查询接口与前端提交等待流程。
