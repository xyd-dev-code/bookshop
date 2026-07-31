# 线上书城销售系统 — 核心接口说明

> 本文档摘录系统核心 REST 接口,详细字段定义请见 Knife4j 文档:[http://localhost:8080/api/doc.html](http://localhost:8080/api/doc.html)
> 所有接口统一前缀 `http://localhost:8080/api`(由 `server.servlet.context-path=/api` 决定)
> 统一响应: `Result<T> { code, message, data }`, 0 表示成功。

---

## 1. 鉴权与用户 (`bookshop-module-system`)

| Method | URL | 鉴权 | 说明 |
|---|---|---|---|
| POST | `/auth/register` | 否 | 注册,入参 `{email,password,nickname}` |
| POST | `/auth/login` | 否 | 登录,返回 `accessToken` + `refreshToken` + `user` |
| POST | `/auth/refresh` | 否 | 刷新 access token |
| POST | `/auth/logout` | 是 | 注销,使 refresh token 失效 |
| GET | `/user/me` | 是 | 当前用户信息 |
| PUT | `/user/me` | 是 | 修改昵称/头像/手机号 |
| GET `/POST /PUT /DELETE` | `/user/addresses[/{id}]` | 是 | 增删改查收货地址 |

## 2. 图书与商品 (`bookshop-module-product`)

| Method | URL | 鉴权 | 说明 |
|---|---|---|---|
| GET | `/books` | 否 | 列表(`keyword,categoryId,pageNum,pageSize`) |
| GET | `/books/{id}` | 否 | 详情(含 SKU),基于 ES 搜索优先 |
| GET | `/books/recommend` | 否 | 推荐(按销量) |
| GET | `/categories` | 否 | 分类树 |
| **Admin** | | | |
| POST/PUT/DELETE | `/admin/books` | ADMIN | 图书 CRUD |
| POST/PUT/DELETE | `/admin/books/{id}/skus` | ADMIN | SKU CRUD |
| GET / POST / PUT / DELETE | `/admin/categories` | ADMIN | 分类管理 |

## 3. 购物车 / 订单 (`bookshop-module-order`)

| Method | URL | 鉴权 | 说明 |
|---|---|---|---|
| GET | `/cart` | 是 | 购物车(Redis hash) |
| POST | `/cart` | 是 | 加购 `{skuId, qty}` |
| PATCH | `/cart/{skuId}` | 是 | 改数量 / 选中 |
| DELETE | `/cart/{skuId}` | 是 | 移除 |
| GET | `/orders` | 是 | 我的订单 |
| GET | `/orders/{id}` | 是 | 订单详情 |
| POST | `/orders` | 是 | 下单(Redis Lua 预扣库存 + RMQ 30 分钟关单) |
| POST | `/orders/{id}/pay` | 是 | 模拟支付(已由 /payments/quick 统一) |
| POST | `/orders/{id}/cancel` | 是 | 取消未支付 |
| POST | `/orders/{id}/confirm` | 是 | 确认收货 |
| POST | `/orders/{id}/refund?reason=` | 是 | 申请退款 |
| GET | `/orders/{id}/logistics` | 是 | 物流 |
| **Admin** | | | |
| GET | `/admin/orders` | ADMIN | 全部订单 |
| POST | `/admin/orders/{id}/ship?carrier=&trackingNo=` | ADMIN | 发货 |
| POST | `/admin/orders/{id}/complete` | ADMIN | 设为完成 |
| POST | `/admin/orders/{id}/refund/approve` | ADMIN | 批准退款 |
| POST | `/admin/orders/{id}/refund/reject` | ADMIN | 驳回退款 |
| POST | `/admin/orders/{id}/cancel` | ADMIN | 管理员取消 |

## 4. 支付 (`bookshop-module-order`)

| Method | URL | 鉴权 | 说明 |
|---|---|---|---|
| POST | `/payments/create?orderId=&method=` | 是 | 创建支付单(ALIPAY/WECHAT) |
| POST | `/payments/{id}/mock-callback?tradeNo=` | 是 | 模拟回调 |
| POST | `/payments/quick?orderId=&method=` | 是 | 一键支付(开发联调用) |
| POST | `/payments/vip/upgrade?level=1/2/3` | 是 | 升级 VIP |

## 5. 营销(`bookshop-module-marketing`)

| Method | URL | 鉴权 | 说明 |
|---|---|---|---|
| GET | `/coupons` | 是 | 可领取券列表 |
| POST | `/coupons/{id}/claim` | 是 | 领取 |
| GET | `/coupons/mine?status=0` | 是 | 我的券 |
| POST | `/coupons/preview?userCouponId=&total=` | 是 | 试算优惠 |
| GET | `/flash-sale` | 否 | 秒杀活动 |
| POST | `/flash-sale/{id}/acquire` | 是 | 抢购(Redis 限 1 件/人) |
| **Admin** | | | |
| POST / GET / DELETE | `/flash-sale[/{id}]` + `/flash-sale/admin` | ADMIN | 秒杀 CRUD |

下单时 `OrderCreateReq.couponCode` 字段传 `userCouponId`(系统目前用此字段),OrderService:
- 计算 VIP 折扣(银 98 / 金 95 / 钻 90)
- 叠加优惠券
- 支付成功后:返积分(1 元 = 1 积分)、标记券已使用

## 6. 社区 (`bookshop-module-community`)

| Method | URL | 鉴权 | 说明 |
|---|---|---|---|
| GET | `/reviews/book/{bookId}` | 否 | 书评列表 |
| GET | `/reviews/latest?limit=10` | 否 | 最新书评 |
| POST | `/reviews` | 是 | 发表书评 `{bookId,rating,content}` |
| GET | `/qa?bookId=&keyword=` | 否 | 问答列表 |
| POST | `/qa` | 是 | 提问 |
| POST | `/qa/{id}/answer` | 是 | 回答(管理员) |
| GET | `/book-lists` | 否 | 公开书单 |
| GET | `/book-lists/mine` | 是 | 我的书单 |
| POST | `/book-lists` | 是 | 创建书单 `{title,description,bookIds,isPublic}` |

## 7. 数据看板 (`bookshop-module-order`)

| Method | URL | 鉴权 | 说明 |
|---|---|---|---|
| GET | `/admin/dashboard/overview` | ADMIN | 用户数/订单数/GMV 等 |
| GET | `/admin/dashboard/top-selling` | ADMIN | 销量 TOP 10 |
| GET | `/admin/dashboard/inventory-warning` | ADMIN | 库存预警(≤10) |
| GET | `/admin/dashboard/hot-keywords` | ADMIN | 热搜词 |

---

## 通用约定

- **Header**: `Authorization: Bearer <accessToken>`
- **错误码**:`ResultCode`(枚举) — `STOCK_NOT_ENOUGH(61001)`, `ORDER_STATUS_INVALID(61002)`, `CART_EMPTY(61003)`, `ADDRESS_NOT_FOUND(61004)`
- **幂等**:所有 `POST` 都不做幂等去重,需要前端自行控制
- **数据库版本**: Flyway,见 `bookshop-application/src/main/resources/db/migration/V0..V9_*.sql`
- **缓存 key**:
  - `bookshop:cart:{userId}`(hash,field=skuId)
  - `bookshop:stock:{skuId}`(Redis 库存)
  - `bookshop:flash:stock:{flashId}`(秒杀库存)
  - `bookshop:flash:user:{flashId}:{userId}`(限 1 件)
  - `bookshop:auth:refresh:{jti}`(refresh token)
- **MQ**: `bookshop.delay.exchange`(x-delayed-message)→ 30 分钟 → `bookshop.order.close.dlx` → 消费者 `OrderCloseListener` 自动关单

## 模块结构

```
bookshop/
├── bookshop-common              统一异常/Result/UserContext
├── bookshop-security            JWT 过滤器 + Redis 配置
├── bookshop-module-system       用户/地址/Auth
├── bookshop-module-product      图书 + SKU + ES + 分类
├── bookshop-module-order        购物车 + 订单 + 库存 + 支付 + 看板
├── bookshop-module-marketing    优惠券 + 秒杀 + VIP 折扣
├── bookshop-module-community    书评 + 问答 + 书单
└── bookshop-application         启动 + Flyway + Knife4j
```

## 启动

```bash
# 后端
docker compose up -d           # 启 MySQL/Redis/ES/RabbitMQ/MinIO
cd bookshop && mvn -pl bookshop-application -am spring-boot:run

# 前端
cd bookshop-web && npm install && npm run dev
```

默认账号:
- 管理员:`admin@bookshop.com` / `admin123`
- 测试用户:自行注册
