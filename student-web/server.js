const express = require('express');
const path = require('path');
const history = require('connect-history-api-fallback');

const app = express();
const PORT = process.env.PORT || 8082;

// SPA应用的history模式支持
app.use(history({
  // 排除API请求和静态资源
  rewrites: [
    { from: /^\/student\/.*$/, to: function(context) {
      return context.parsedUrl.pathname;
    }},
    { from: /^\/api\/.*$/, to: function(context) {
      return context.parsedUrl.pathname;
    }}
  ]
}));

// 托管静态文件
app.use(express.static(path.join(__dirname, 'dist')));

// 处理所有路由，返回index.html（SPA应用）
app.get('*', (req, res) => {
  res.sendFile(path.join(__dirname, 'dist', 'index.html'));
});

app.listen(PORT, '0.0.0.0', () => {
  console.log(`🎓 GUET智慧食堂学生端已启动`);
  console.log(`📍 访问地址: http://localhost:${PORT}`);
  console.log(`🔗 外网地址: http://60.205.136.133:${PORT}`);
  console.log(`🎯 API地址: http://60.205.136.133:8080/student`);
  console.log(`⏰ 启动时间: ${new Date().toLocaleString()}`);
});

// 优雅关闭
process.on('SIGTERM', () => {
  console.log('👋 接收到SIGTERM信号，正在关闭学生端服务器...');
  process.exit(0);
});

process.on('SIGINT', () => {
  console.log('👋 接收到SIGINT信号，正在关闭学生端服务器...');
  process.exit(0);
}); 