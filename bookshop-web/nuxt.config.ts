// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  ssr: true,
  devtools: { enabled: true },
  modules: [
    '@pinia/nuxt',
    '@element-plus/nuxt'
  ],
  css: [
    '~/assets/styles/global.css'
  ],
  app: {
    head: {
      title: '线上书城',
      meta: [
        { charset: 'utf-8' },
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
        { name: 'description', content: '线上书城销售系统 — 毕业设计' }
      ]
    }
  },
  runtimeConfig: {
    public: {
      apiBase: process.env.NUXT_PUBLIC_API_BASE || 'http://localhost:8080/api'
    }
  },
  devServer: {
    port: Number(process.env.WEB_PORT || 3000),
    host: '0.0.0.0'
  },
  vite: {
    optimizeDeps: {
      include: ['element-plus']
    }
  },
  compatibilityDate: '2024-08-01'
})
