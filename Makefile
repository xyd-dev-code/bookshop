# 线上书城销售系统 — 开发命令入口
# 用法: make <target>

# 拒绝强制覆盖本地 .env
.env:
	@if [ ! -f .env ]; then cp .env.example .env && echo "[ok] .env 已从 .env.example 复制"; else echo "[skip] .env 已存在,跳过"; fi

# ===== 基础设施 =====
up: .env
	docker compose --env-file .env up -d
	@echo
	@echo "容器已启动,等待健康检查..."
	@sleep 5
	@docker compose --env-file .env ps

down:
	docker compose --env-file .env down

down-v:
	docker compose --env-file .env down -v

logs:
	docker compose --env-file .env logs -f --tail=100

ps:
	docker compose --env-file .env ps

restart:
	docker compose --env-file .env restart

# 单独重启某个服务,例如: make restart-mysql
restart-%:
	docker compose --env-file .env restart $*

# ===== 进入容器 =====
mysql:
	docker compose --env-file .env exec mysql mysql -uroot -p$$(grep MYSQL_ROOT_PASSWORD .env | cut -d= -f2) bookshop

redis-cli:
	docker compose --env-file .env exec redis redis-cli

rabbitmq-mgmt:
	@echo "请打开 http://localhost:15672  (用户名/密码见 .env)"

minio-mgmt:
	@echo "请打开 http://localhost:9001   (用户名/密码见 .env)"

es:
	curl -s http://localhost:9200 | head -50

# ===== 后端 =====
be-build:
	cd bookshop && mvn -B -q clean package -DskipTests

be-run:
	cd bookshop && mvn -pl bookshop-application spring-boot:run

# ===== 前端 =====
fe-install:
	cd bookshop-web && pnpm install

fe-run:
	cd bookshop-web && pnpm dev
