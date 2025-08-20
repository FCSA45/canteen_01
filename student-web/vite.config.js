import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  base: '/',
  server: {
    port: 3000,
    host: '0.0.0.0',
    proxy: {
      // 学生端直接API请求代理（新增）
      '^/api/': {
        target: 'http://localhost:8080/student',
        changeOrigin: true,
        secure: false,
        ws: true,
        configure: (proxy, options) => {
          proxy.on('proxyReq', (proxyReq, req, res) => {
            console.log('🔄 代理学生端API请求:', req.method, req.url)
          })
          proxy.on('proxyRes', (proxyRes, req, res) => {
            console.log('✅ 学生端API响应:', req.url, proxyRes.statusCode)
          })
          proxy.on('error', (err, req, res) => {
            console.log('❌ 学生端API代理错误:', req.url, err.message)
          })
        }
      },
      // 文件上传代理（新增 - 直接代理/upload到/student/upload）
      '^/upload/': {
        target: 'http://localhost:8080/student',
        changeOrigin: true,
        secure: false,
        configure: (proxy, options) => {
          proxy.on('proxyReq', (proxyReq, req, res) => {
            console.log('🔄 代理文件上传请求:', req.method, req.url)
          })
          proxy.on('proxyRes', (proxyRes, req, res) => {
            console.log('✅ 文件上传响应:', req.url, proxyRes.statusCode)
          })
          proxy.on('error', (err, req, res) => {
            console.log('❌ 文件上传代理错误:', req.url, err.message)
          })
        }
      },
      // 学生端API请求代理
      '^/student/api/': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false,
        ws: true,
        configure: (proxy, options) => {
          proxy.on('proxyReq', (proxyReq, req, res) => {
            console.log('🔄 代理API请求:', req.method, req.url)
          })
          proxy.on('proxyRes', (proxyRes, req, res) => {
            console.log('✅ API响应:', req.url, proxyRes.statusCode)
          })
          proxy.on('error', (err, req, res) => {
            console.log('❌ 代理错误:', req.url, err.message)
          })
        }
      },
      // 学生端评价相关API
      '^/student/reviews/': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false,
        configure: (proxy, options) => {
          proxy.on('proxyReq', (proxyReq, req, res) => {
            console.log('🔄 代理评价API请求:', req.method, req.url)
          })
          proxy.on('proxyRes', (proxyRes, req, res) => {
            console.log('✅ 评价API响应:', req.url, proxyRes.statusCode)
          })
          proxy.on('error', (err, req, res) => {
            console.log('❌ 评价API代理错误:', req.url, err.message)
          })
        }
      },
      // 学生端文件上传相关API（保持兼容性）
      '^/student/upload/': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false,
        configure: (proxy, options) => {
          proxy.on('proxyReq', (proxyReq, req, res) => {
            console.log('🔄 代理上传API请求:', req.method, req.url)
          })
          proxy.on('proxyRes', (proxyRes, req, res) => {
            console.log('✅ 上传API响应:', req.url, proxyRes.statusCode)
          })
          proxy.on('error', (err, req, res) => {
            console.log('❌ 上传API代理错误:', req.url, err.message)
          })
        }
      },
      // 学生端认证相关
      '^/student/auth/': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      },
      // 学生端AI相关
      '^/student/ai/': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      },
      // 学生端用户信息相关
      '^/student/user-info/': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      }
    }
  },
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    chunkSizeWarningLimit: 1500,
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (id.includes('node_modules')) {
            return 'vendor'
          }
        }
      }
    }
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  }
})
