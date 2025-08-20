<template>
  <transition name="fade">
    <div class="about-page">
      <back-header title="关于我们" />
      <div class="about-us-container">
        <div class="logo-section">
          <div class="logo-img">
            <img src="@/assets/logo.png" alt="智慧食堂" class="app-logo" />
            <div class="logo-shine"></div>
          </div>
          <h1 class="animate__animated animate__fadeInUp">关于我们</h1>
          <p class="subtitle animate__animated animate__fadeInUp animate__delay-1">桂林电子科技大学智慧食堂</p>
        </div>
        
        <div class="content-section">
          <div class="section-card animate__animated animate__fadeInUp animate__delay-2">
            <div class="section-header">
              <div class="icon-container">
                <el-icon class="section-icon"><InfoFilled /></el-icon>
              </div>
              <h2>系统简介</h2>
            </div>
            <div class="section-content">
              <p>欢迎使用桂林电子科技大学智慧食堂点餐系统！作为校园数字化建设的重要组成部分，我们致力于为全校师生提供更加便捷、高效的就餐体验。</p>
            </div>
          </div>
          
          <div class="section-card animate__animated animate__fadeInUp animate__delay-3">
            <div class="section-header">
              <div class="icon-container golden">
                <el-icon class="section-icon"><Star /></el-icon>
              </div>
              <h2>我们的特色</h2>
            </div>
            <div class="section-content">
              <ul class="feature-list">
                <li class="feature-item">
                  <div class="feature-icon blue">
                    <el-icon><Food /></el-icon>
                  </div>
                  <div class="feature-info">
                    <strong>便捷点餐</strong>
                    <p>支持多个校区食堂在线点餐，轻松解决就餐需求</p>
                  </div>
                </li>
                <li class="feature-item">
                  <div class="feature-icon purple">
                    <el-icon><Promotion /></el-icon>
                  </div>
                  <div class="feature-info">
                    <strong>智能推荐</strong>
                    <p>基于您的就餐习惯，为您推荐可能喜欢的美食</p>
                  </div>
                </li>
                <li class="feature-item">
                  <div class="feature-icon green">
                    <el-icon><Apple /></el-icon>
                  </div>
                  <div class="feature-info">
                    <strong>营养均衡</strong>
                    <p>提供营养成分展示，助力健康饮食</p>
                  </div>
                </li>
                <li class="feature-item">
                  <div class="feature-icon orange">
                    <el-icon><DataAnalysis /></el-icon>
                  </div>
                  <div class="feature-info">
                    <strong>实时查询</strong>
                    <p>随时查看食堂实时就餐人数，合理安排就餐时间</p>
                  </div>
                </li>
              </ul>
            </div>
          </div>

          <div class="section-card animate__animated animate__fadeInUp animate__delay-4">
            <div class="section-header">
              <div class="icon-container teal">
                <el-icon class="section-icon"><Phone /></el-icon>
              </div>
              <h2>联系我们</h2>
            </div>
            <div class="section-content">
              <p>如果您在使用过程中遇到任何问题或有建议，欢迎通过以下方式联系我们：</p>
              <ul class="contact-list">
                <li>
                  <div class="contact-icon-container">
                    <el-icon><Clock /></el-icon>
                  </div>
                  <span>服务时间：周一至周日 6:30-22:30</span>
                </li>
                <li>
                  <div class="contact-icon-container">
                    <el-icon><ChatDotSquare /></el-icon>
                  </div>
                  <span>意见反馈：可在"反馈与建议"中提交</span>
                </li>
                <li>
                  <div class="contact-icon-container">
                    <el-icon><Service /></el-icon>
                  </div>
                  <span>技术支持：校园网络信息中心</span>
                </li>
              </ul>
            </div>
          </div>

          <div class="version-info animate__animated animate__fadeInUp animate__delay-5">
            <div class="version-content">
              <div class="version-items">
                <div class="version-item">
                  <el-icon><Document /></el-icon>
                  <span>当前版本：V1.0.0</span>
                </div>
                <div class="version-item">
                  <el-icon><Calendar /></el-icon>
                  <span>最后更新：2024年3月</span>
                </div>
              </div>
              <p class="copyright">Copyright © 2024 桂林电子科技大学. All Rights Reserved.</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </transition>
</template>

<script>
import BackHeader from '@/views/student/components/BackHeader.vue';
import { 
  InfoFilled, 
  Star, 
  Phone, 
  Food, 
  Promotion,
  Apple, 
  DataAnalysis, 
  Clock, 
  ChatDotSquare,
  Service,
  Document,
  Calendar
} from '@element-plus/icons-vue';

export default {
  name: 'AboutUs',
  components: { 
    BackHeader,
    InfoFilled,
    Star,
    Phone,
    Food,
    Promotion,
    Apple,
    DataAnalysis,
    Clock,
    ChatDotSquare,
    Service,
    Document,
    Calendar
  }
}
</script>

<style scoped>
/* 引入animate.css效果 */
@import url('https://cdnjs.cloudflare.com/ajax/libs/animate.css/4.1.1/animate.min.css');

.about-page {
  min-height: 100vh;
  background-color: #f7f9fc;
  padding-bottom: 40px;
  position: relative;
  overflow-y: auto;  /* 添加这个属性 */
}

.about-us-container {
  padding: 0 20px;
  max-width: 800px;
  margin: 0 auto;
}

.logo-section {
  text-align: center;
  padding: 40px 0;
  position: relative;
}

.logo-img {
  width: 220px;          /* 调整为更合适的大小 */
  height: 220px;         /* 保持正方形比例 */
  margin: 0 auto 24px;   /* 增加底部间距 */
  padding: 20px;         /* 增加内边距 */
  background: linear-gradient(135deg, #ffffff, #f0f2f5);
  border-radius: 24px;
  box-shadow: 
    0 10px 20px rgba(0, 0, 0, 0.1),
    0 6px 6px rgba(0, 0, 0, 0.05),
    inset 0 -2px 5px rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  transition: all 0.5s ease;
}

.logo-img:hover {
  transform: translateY(-5px) scale(1.05);
  box-shadow: 
    0 15px 30px rgba(0, 0, 0, 0.12),
    0 8px 8px rgba(0, 0, 0, 0.08),
    inset 0 -2px 5px rgba(0, 0, 0, 0.05);
}

.logo-shine {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: linear-gradient(
    90deg,
    rgba(255, 255, 255, 0) 35%,
    rgba(255, 255, 255, 0.4) 50%,
    rgba(255, 255, 255, 0) 65%
  );
  animation: shine 3s infinite;
  pointer-events: none;
}

@keyframes shine {
  0% {
    transform: translateX(-100%) rotate(25deg);
  }
  20%, 100% {
    transform: translateX(100%) rotate(25deg);
  }
}

.app-logo {
  width: 200%;
  height: auto;
  object-fit: contain;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
}

h1 {
  font-size: 32px;
  margin-bottom: 12px;
  color: #303133;
  font-weight: 700;
  background: linear-gradient(45deg, #3a8ee6, #53a8ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  animation-duration: 0.8s;
}

.subtitle {
  font-size: 18px;
  color: #606266;
  margin-bottom: 0;
  animation-duration: 1s;
}

.content-section {
  padding: 10px 0;
}

.section-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 28px;
  margin-bottom: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  transition: all 0.4s ease;
  position: relative;
  overflow: hidden;
  animation-duration: 1s;
}

.section-card::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 5px;
  background: linear-gradient(90deg, #3a8ee6, #53a8ff);
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.4s ease;
}

.section-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
}

.section-card:hover::after {
  transform: scaleX(1);
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.icon-container {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #ecf5ff, #e0edff);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  box-shadow: 0 6px 12px rgba(58, 142, 230, 0.15);
  transition: all 0.3s ease;
}

.icon-container.golden {
  background: linear-gradient(135deg, #ffefd1, #ffe4ba);
  box-shadow: 0 6px 12px rgba(230, 162, 60, 0.15);
}

.icon-container.teal {
  background: linear-gradient(135deg, #e5f6fc, #d6eef9);
  box-shadow: 0 6px 12px rgba(0, 164, 190, 0.15);
}

.section-icon {
  font-size: 24px;
  color: #409eff;
  transition: all 0.3s ease;
}

.icon-container.golden .section-icon {
  color: #e6a23c;
}

.icon-container.teal .section-icon {
  color: #00a4be;
}

.section-card:hover .icon-container {
  transform: rotateY(180deg);
}

.section-card:hover .section-icon {
  transform: rotateY(180deg);
}

h2 {
  font-size: 22px;
  color: #303133;
  margin: 0;
  font-weight: 600;
}

.section-content p {
  font-size: 16px;
  line-height: 1.8;
  color: #606266;
  margin: 0;
}

.feature-list {
  list-style: none;
  padding: 0;
  margin: 16px 0 0;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  padding: 20px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
  border: 1px solid #f0f2f5;
}

.feature-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.feature-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
  position: relative;
  overflow: hidden;
}

.feature-icon::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: currentColor;
  opacity: 0.1;
  z-index: 0;
}

.feature-icon .el-icon {
  font-size: 24px;
  position: relative;
  z-index: 1;
}

.feature-icon.blue {
  color: #409eff;
}

.feature-icon.purple {
  color: #8557f2;
}

.feature-icon.green {
  color: #67c23a;
}

.feature-icon.orange {
  color: #e6a23c;
}

.feature-info {
  flex: 1;
}

.feature-info strong {
  display: block;
  font-size: 17px;
  color: #303133;
  margin-bottom: 8px;
}

.feature-info p {
  font-size: 14px;
  color: #606266;
  margin: 0;
  line-height: 1.6;
}

.contact-list {
  list-style: none;
  padding: 0;
  margin: 20px 0 0;
}

.contact-list li {
  display: flex;
  align-items: center;
  padding: 12px 0;
  color: #606266;
  font-size: 15px;
  transition: all 0.3s ease;
  border-bottom: 1px dashed #ebeef5;
}

.contact-list li:last-child {
  border-bottom: none;
}

.contact-list li:hover {
  color: #409eff;
  transform: translateX(5px);
}

.contact-icon-container {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #ecf5ff;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  color: #409eff;
  transition: all 0.3s ease;
}

.contact-list li:hover .contact-icon-container {
  transform: scale(1.1);
  box-shadow: 0 4px 8px rgba(64, 158, 255, 0.2);
}

.contact-list li:nth-child(2) .contact-icon-container {
  background: #fdf6ec;
  color: #e6a23c;
}

.contact-list li:nth-child(3) .contact-icon-container {
  background: #f0f9eb;
  color: #67c23a;
}

.version-info {
  border-radius: 16px;
  margin-top: 30px;
  animation-duration: 1.2s;
  position: relative;
  overflow: hidden;
}

.version-info::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e6ec 100%);
  opacity: 0.6;
  z-index: -1;
}

.version-content {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 16px;
  padding: 24px;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.version-items {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 24px;
  margin-bottom: 16px;
}

.version-item {
  display: flex;
  align-items: center;
  color: #606266;
  font-size: 14px;
  background: white;
  padding: 8px 16px;
  border-radius: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.version-item .el-icon {
  color: #909399;
  margin-right: 8px;
}

.copyright {
  margin: 16px 0 0;
  font-size: 13px;
  color: #909399;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 添加动画延迟 */
.animate__delay-1 {
  animation-delay: 0.2s;
}

.animate__delay-2 {
  animation-delay: 0.4s;
}

.animate__delay-3 {
  animation-delay: 0.6s;
}

.animate__delay-4 {
  animation-delay: 0.8s;
}

.animate__delay-5 {
  animation-delay: 1s;
}

@media (max-width: 768px) {
  .feature-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .about-us-container {
    padding: 0 16px;
  }
  
  .logo-section {
    padding: 30px 0;
  }
  
  .logo-img {
    width: 80px;
    height: 80px;
  }
  
  h1 {
    font-size: 28px;
  }
  
  .subtitle {
    font-size: 16px;
  }
  
  .section-card {
    padding: 20px;
  }
  
  h2 {
    font-size: 20px;
  }
  
  .icon-container {
    width: 40px;
    height: 40px;
  }
  
  .section-icon {
    font-size: 20px;
  }
  
  .section-content p {
    font-size: 15px;
  }
  
  .feature-item {
    padding: 16px;
  }
  
  .feature-icon {
    width: 36px;
    height: 36px;
  }
  
  .feature-icon .el-icon {
    font-size: 18px;
  }
  
  .feature-info strong {
    font-size: 16px;
  }
  
  .version-item {
    padding: 6px 12px;
    font-size: 13px;
  }
  
  .version-items {
    gap: 12px;
  }
  
  .version-content {
    padding: 20px;
  }
}
</style>