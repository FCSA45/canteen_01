import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
import fs from 'fs'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  base: process.env.NODE_ENV === 'production' ? '/' : '/', // 确保静态资源路径为根路径
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  build: {
    // 生产环境构建优化
    outDir: 'dist',
    sourcemap: false,
    minify: 'esbuild',
    target: 'es2015',
    rollupOptions: {
      output: {
        // 优化的分包策略，避免循环依赖
        manualChunks(id) {
          // Element Plus相关
          if (id.includes('element-plus')) {
            return 'element-plus';
          }
          // Vue核心库
          if (id.includes('vue') && !id.includes('node_modules')) {
            return 'vue';
          }
          if (id.includes('vue-router')) {
            return 'vue-router';
          }
          if (id.includes('pinia')) {
            return 'pinia';
          }
          // 图表库
          if (id.includes('echarts') || id.includes('chart.js')) {
            return 'charts';
          }
          // 工具库
          if (id.includes('axios') || id.includes('lodash')) {
            return 'utils';
          }
          // 大型依赖库单独打包
          if (id.includes('node_modules')) {
            return 'vendor';
          }
        }
      }
    }
  },
  server: {
    // 添加端口配置
    port: 3002,
    // 添加对HTML5 history模式的支持
    historyApiFallback: {
      rewrites: [
        { from: /^\/admin\/.*$/, to: '/index.html' },
        { from: /./, to: '/index.html' }
      ]
    },
    proxy: {
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
        configure: (proxy, options) => {
          // 为代理添加错误处理
          proxy.on('error', (err, req, res) => {
            console.log(`[Vite Proxy] API错误: ${err.code} - ${req.url}`);
            
            // 对API请求返回标准错误响应
            res.statusCode = 503;
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify({
              code: 503,
              message: 'API请求失败',
              error: err.code
            }));
          });
        }
      },
      // 采用更精确的API路径匹配，避免与前端路由冲突
      '^/admin/(menus|dishes|restaurants|windows|floors|staff|dashboard|upload|auth|inventory)/.*$': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        ws: true,
        // 特别处理文件下载和blob响应
        onProxyRes: (proxyRes, req, res) => {
          // 为Excel和其他二进制文件保留原始响应头
          if (req.url.includes('/template/excel') || 
              req.url.includes('/export') ||
              proxyRes.headers['content-type']?.includes('application/vnd.openxmlformats-officedocument.spreadsheetml.sheet')) {
            // 确保CORS头正确设置
            proxyRes.headers['Access-Control-Allow-Origin'] = '*';
            proxyRes.headers['Access-Control-Allow-Methods'] = 'GET, POST, PUT, DELETE, OPTIONS';
            proxyRes.headers['Access-Control-Allow-Headers'] = '*';
            proxyRes.headers['Access-Control-Expose-Headers'] = 'Content-Disposition, Content-Type, Content-Length';
          }
        },
        configure: (proxy, options) => {
          // 为代理添加错误处理
          proxy.on('error', (err, req, res) => {
            console.log(`[Vite Proxy] API请求错误: ${err.code} - ${req.url}`);
            
            // API请求返回错误信息
            res.statusCode = 503;
            res.setHeader('Content-Type', 'application/json');
            res.end(JSON.stringify({
              code: 503,
              message: 'API请求失败',
              error: err.code
            }));
          });
        }
      }
    }
  }
})
