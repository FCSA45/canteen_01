<template>
  <div class="points-rules-container">
    <back-header title="积分规则" />
    
    <div class="page-content">
      <div class="page-header">
        <h2 class="page-title">积分规则说明</h2>
        <p class="page-subtitle">了解如何获取和使用您的积分</p>
      </div>
      
      <el-card class="rules-card earning-card">
        <template #header>
          <div class="card-header">
            <el-icon><Trophy /></el-icon>
            <span>如何获得积分</span>
          </div>
        </template>
        
        <div class="rules-content">
          <el-timeline>
            <el-timeline-item
              v-for="(rule, index) in earningRules"
              :key="index"
              :type="rule.type"
              :color="getTypeColor(rule.type)"
              :size="'large'"
              :hollow="true"
            >
              <div class="timeline-content">
                <div class="rule-header">
                  <h4 class="rule-title">{{ rule.title }}</h4>
                  <div class="points-badge">+{{ rule.points }} 积分</div>
                </div>
                <p class="rule-description">{{ rule.description }}</p>
              </div>
            </el-timeline-item>
          </el-timeline>
        </div>
      </el-card>
      
      <el-card class="rules-card usage-card">
        <template #header>
          <div class="card-header">
            <el-icon><InfoFilled /></el-icon>
            <span>积分使用说明</span>
          </div>
        </template>
        
        <div class="rules-content">
          <el-collapse>
            <el-collapse-item
              v-for="(item, index) in usageRules"
              :key="index"
              :title="item.title"
              :name="index"
            >
              <div class="usage-content">
                <el-icon class="usage-icon"><Document /></el-icon>
                <p>{{ item.content }}</p>
              </div>
            </el-collapse-item>
          </el-collapse>
        </div>
      </el-card>
      
      <div class="points-tips">
        <div class="tip-header">
          <el-icon><QuestionFilled /></el-icon>
          <span>常见问题</span>
        </div>
        <div class="tip-content">
          <p>积分可以在哪些地方使用？</p>
          <p class="tip-answer">积分可以在"积分兑换"页面兑换优惠券和礼品。</p>
          
          <p>积分会过期吗？</p>
          <p class="tip-answer">是的，积分有效期为一年，请及时使用。</p>
          
          <p>如何查看我的积分历史？</p>
          <p class="tip-answer">可以在"我的-积分历史"中查看积分的获取和使用记录。</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { Trophy, InfoFilled, Document, QuestionFilled } from '@element-plus/icons-vue'
import BackHeader from '../components/BackHeader.vue'

export default {
  name: 'PointsRules',
  components: { 
    BackHeader,
    Trophy,
    InfoFilled,
    Document,
    QuestionFilled
  },
  
  setup() {
    const earningRules = ref([
      {
        title: '完成订单',
        description: '成功完成一笔订单可获得订单金额1%的积分',
        points: '1-100',
        type: 'primary'
      },
      {
        title: '评价订单',
        description: '对已完成的订单进行评价',
        points: '5',
        type: 'success'
      },
      {
        title: '首次使用',
        description: '首次使用智慧食堂系统',
        points: '20',
        type: 'warning'
      },
      {
        title: '分享菜品',
        description: '分享菜品到推荐广场',
        points: '3',
        type: 'info'
      },
      {
        title: '连续使用',
        description: '连续7天使用智慧食堂',
        points: '30',
        type: 'success'
      }
    ])
    
    const usageRules = ref([
      {
        title: '积分有效期',
        content: '积分有效期为一年，请在有效期内使用。过期积分将自动清零。'
      },
      {
        title: '积分兑换',
        content: '积分可用于兑换优惠券、礼品等奖励，具体兑换规则请查看积分兑换页面。'
      },
      {
        title: '积分查询',
        content: '可在"我的-积分历史"中查看积分明细，包括获取和使用记录。'
      },
      {
        title: '特殊说明',
        content: '积分不可转让，不可提现，仅限本人使用。'
      }
    ])
    
    const getTypeColor = (type) => {
      const colors = {
        primary: '#409EFF',
        success: '#67C23A',
        warning: '#E6A23C',
        info: '#909399'
      }
      return colors[type] || colors.primary
    }
    
    return {
      earningRules,
      usageRules,
      getTypeColor
    }
  }
}
</script>

<style scoped>
.points-rules-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.page-content {
  padding: 16px;
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px;
}

.page-subtitle {
  font-size: 16px;
  color: #606266;
  margin: 0;
}

.rules-card {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  overflow: hidden;
}

.rules-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.card-header .el-icon {
  margin-right: 8px;
  font-size: 20px;
  color: #409EFF;
}

.rules-content {
  padding: 16px 0;
}

.timeline-content {
  padding: 0 0 16px;
}

.rule-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.rule-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.points-badge {
  background: #f0f7ff;
  color: #409EFF;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 16px;
  font-size: 14px;
}

.rule-description {
  color: #606266;
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
}

.usage-content {
  display: flex;
  align-items: flex-start;
  color: #606266;
  font-size: 15px;
  line-height: 1.6;
  padding: 8px 0;
}

.usage-icon {
  color: #409EFF;
  margin-right: 10px;
  margin-top: 3px;
  flex-shrink: 0;
}

.usage-content p {
  margin: 0;
}

.points-tips {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-top: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.05);
}

.tip-header {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.tip-header .el-icon {
  color: #E6A23C;
  margin-right: 8px;
}

.tip-content p {
  font-weight: 600;
  color: #303133;
  margin: 16px 0 8px;
  font-size: 15px;
}

.tip-answer {
  color: #606266;
  font-weight: normal;
  margin: 8px 0 16px;
  font-size: 14px;
  line-height: 1.6;
  padding-left: 16px;
  border-left: 3px solid #ebeef5;
}

:deep(.el-timeline-item__node) {
  background-color: transparent;
  border: 2px solid var(--el-color-primary);
}

:deep(.el-timeline-item__tail) {
  border-left: 2px solid #e4e7ed;
}

:deep(.el-timeline-item__wrapper) {
  padding-left: 20px;
}

:deep(.el-collapse-item__header) {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  padding: 12px 0;
}

:deep(.el-collapse-item__content) {
  padding-bottom: 16px;
}

@media (max-width: 768px) {
  .page-content {
    padding: 12px;
  }
  
  .page-title {
    font-size: 22px;
  }
  
  .page-subtitle {
    font-size: 15px;
  }
}

@media (max-width: 480px) {
  .rule-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .points-badge {
    align-self: flex-start;
  }
  
  .points-tips {
    padding: 16px;
  }
}
</style>