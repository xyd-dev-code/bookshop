# bookshop-web (Nuxt 3)

线上书城销售系统 — 前端。

## 启动

```bash
pnpm install
pnpm dev          # http://localhost:3000

# 或生产构建
pnpm build
node .output/server/index.mjs
```

## 配置

环境变量写在 `.env`(从 `.env.example` 复制):

```ini
NUXT_PUBLIC_API_BASE=http://localhost:8080/api
```

> SSR 模式下,容器内部访问后端应当用容器名而不是 localhost;
> 此处用 `localhost` 假设你本地跑后端,或通过 docker 网络打通。

## 目录约定

- `pages/`     — 文件路由
- `layouts/`   — 布局
- `stores/`    — Pinia
- `composables/` — 复用逻辑
- `middleware/` — 路由守卫
- `assets/styles/` — 全局样式
