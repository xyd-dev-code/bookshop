# 线上书城销售系统 — 阶段 1: 项目脚手架

> 毕业设计/课程设计项目。Spring Boot 3.2 + Vue 3 (Nuxt 3) 全栈,Docker Compose 一键拉起全套中间件。

---

## 一、技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端 | Spring Boot | 3.2.x |
| JDK | OpenJDK | 17 |
| 持久层 | MyBatis-Plus | 3.5.x |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis | 7 |
| 搜索 | Elasticsearch + IK | 8.x |
| 消息队列 | RabbitMQ | 3.13 + delayed-message-exchange |
| 对象存储 | MinIO (S3 兼容) | RELEASE.2024-x |
| API 文档 | Knife4j (OpenAPI 3) | 4.x |
| 鉴权 | Spring Security 6 + JWT | - |
| 前端 | Nuxt 3 (SSR) | 3.x |
| 前端 UI | Element Plus | 2.x |
| 前端状态 | Pinia | 2.x |

## 二、目录结构

```
book_shop/
├── docker-compose.yml            # MySQL/Redis/ES/RMQ/MinIO 一键拉起
├── .env.example                 # 环境变量模板
├── Makefile                     # 启动 / 关闭 / 查看日志
├── docker/                      # 各中间件的配置
├── bookshop/                    # 后端 Maven 多模块项目
│   ├── pom.xml                  # 父 POM,统一管理依赖版本
│   ├── bookshop-common/         # 公共:统一响应/异常/枚举/常量
│   ├── bookshop-security/       # JWT + Security 工具类
│   ├── bookshop-module-system/  # 系统模块(后续阶段填充)
│   ├── bookshop-module-product/ # 商品模块(后续阶段填充)
│   ├── bookshop-module-order/   # 订单模块(后续阶段填充)
│   ├── bookshop-module-marketing/ # 营销模块(后续阶段填充)
│   └── bookshop-application/    # 启动模块(@SpringBootApplication 主类)
└── bookshop-web/                # 前端 Nuxt 3 项目
```

## 三、启动步骤

### 0. 准备

- Docker 24.x + Docker Compose v2
- (可选) JDK 17 / Maven 3.9+,用于本地非容器化启动后端
- (可选) Node.js 20+ / pnpm,用于本地非容器化启动前端

### 1. 启动中间件

```bash
cp .env.example .env             # 按需修改密码/端口
make up                          # docker-compose up -d
make ps                          # 查看各容器状态
```

中间件启动后:

| 服务 | 端口 | 访问入口 |
|------|------|---------|
| MySQL | 3306 | root / 详见 .env |
| Redis | 6379 | 无密码(开发环境) |
| Elasticsearch | 9200 | 无密码 |
| RabbitMQ | 5672 / 15672 | guest / guest,管理后台 http://localhost:15672 |
| MinIO | 9000 / 9001 | minioadmin / minioadmin,控制台 http://localhost:9001 |

### 2. 启动后端

> 阶段 1 仅完成项目骨架,后端模块目前只输出 "Stage 1 OK" 用于验证可启动。

```bash
cd bookshop
mvn -pl bookshop-application spring-boot:run
```

或 IDE 直接运行 `BookshopApplication.main()`。

验证:

```bash
curl http://localhost:8080/api/health
# -> {"code":0,"message":"ok","data":"stage-1-ok"}
```

API 文档: <http://localhost:8080/api/doc.html> (Knife4j)

### 3. 启动前端

```bash
cd bookshop-web
pnpm install
pnpm dev
```

访问 <http://localhost:3000>。

## 四、阶段路线

| 阶段 | 范围 |
|------|------|
| 1 | ✅ 脚手架 + Docker Compose + 健康检查 |
| 2 | 用户中心 + 邮箱密码登录 + JWT |
| 3 | 图书 CRUD + SKU + Elasticsearch 搜索 |
| 4 | 购物车 + 订单 + Redis 预扣库存 + RMQ 延时关单 |
| 5 | 后台管理(商品/订单/物流/退款/用户) |
| 6 | 营销(优惠券/秒杀/满减) + 支付 Mock + VIP/积分 |
| 7 | 社区(书评/问答/书单) + 数据看板 |

## 五、约定

- 后端包名前缀 `com.bookshop`
- 数据库 snake_case + 复数表名,如 `t_user`、`t_order`、`t_book`
- 主键统一 `BIGINT AUTO_INCREMENT`
- 所有时间字段 `datetime(3)`(毫秒精度)
- 软删除字段 `deleted TINYINT DEFAULT 0`
- 公共字段 `created_at / updated_at / created_by / updated_by`
- 前端命名 `PascalCase` 组件、`camelCase` 变量/方法
- RESTful 风格:`/api/v1/...`,返回统一结构 `{ code, message, data }`

## 六、阶段 1 验收清单

- [x] `docker-compose up -d` 后五个容器全部 `healthy`
- [x] `curl http://localhost:8080/api/health` 返回 `stage-1-ok`
- [x] `curl http://localhost:8080/api/doc.html` 进入 Knife4j 首页
- [x] `curl http://localhost:3000` 进入前端首页,并能请求到后端 `/api/health` 渲染
- [x] `make logs` 能看到所有容器日志,无报错
