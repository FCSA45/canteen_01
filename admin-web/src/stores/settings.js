import { defineStore } from 'pinia'

// Export as default to ensure compatibility
const useSettingsStore = defineStore('settings', {
  state: () => ({
    // 基本设置
    basicSettings: JSON.parse(localStorage.getItem('basicSettings')) || {
      defaultPage: '/admin/home',
      collapseSidebar: false,
      tableDensity: 'default',
      enableTransition: true,
      transitionType: 'fade'
    },
    
    // 主题设置
    themeSettings: (() => {
      try {
        const saved = localStorage.getItem('themeSettings');
        if (saved) {
          const parsed = JSON.parse(saved);
          // 确保所有必需字段都存在且有效
          return {
            mode: parsed.mode || 'light',
            primaryColor: parsed.primaryColor || '#FF9E2C',
            navBackground: parsed.navBackground || '#304156',
            contentBackground: parsed.contentBackground || '#f5f7fa',
            borderRadius: parsed.borderRadius || 4,
            shadowLevel: parsed.shadowLevel || 'medium'
          };
        }
      } catch (e) {
        console.warn('主题设置数据读取失败，使用默认值:', e);
      }
      // 返回默认值
      return {
        mode: 'light',
        primaryColor: '#FF9E2C',
        navBackground: '#304156',
        contentBackground: '#f5f7fa',
        borderRadius: 4,
        shadowLevel: 'medium'
      };
    })(),
    
    // 通知设置
    notificationSettings: JSON.parse(localStorage.getItem('notificationSettings')) || {
      desktopNotification: true,
      soundNotification: true,
      newOrderNotification: true,
      orderStatusNotification: true,
      dailyReport: false,
      weeklyReport: true,
      monthlyReport: true
    }
  }),

  actions: {
    // 保存基本设置
    setBasicSettings(settings) {
      // 检查侧边栏折叠状态是否有变化
      const sidebarChanged = this.basicSettings.collapseSidebar !== settings.collapseSidebar 
        && settings.collapseSidebar !== undefined;
      
      // 更新设置
      this.basicSettings = { ...this.basicSettings, ...settings };
      localStorage.setItem('basicSettings', JSON.stringify(this.basicSettings));
      
      // 应用设置
      this.applyBasicSettings();
      
      // 如果侧边栏状态变化，触发事件
      if (sidebarChanged) {
        const event = new CustomEvent('sidebar-collapse-changed', {
          detail: this.basicSettings.collapseSidebar
        });
        document.dispatchEvent(event);
      }
    },
    
    // 保存主题设置
    setThemeSettings(settings) {
      // 验证和清理设置数据
      const cleanedSettings = {
        mode: settings.mode || this.themeSettings.mode || 'light',
        primaryColor: settings.primaryColor || this.themeSettings.primaryColor || '#FF9E2C',
        navBackground: settings.navBackground || this.themeSettings.navBackground || '#304156',
        contentBackground: settings.contentBackground || this.themeSettings.contentBackground || '#f5f7fa',
        borderRadius: settings.borderRadius !== undefined ? settings.borderRadius : (this.themeSettings.borderRadius || 4),
        shadowLevel: settings.shadowLevel || this.themeSettings.shadowLevel || 'medium'
      };
      
      this.themeSettings = { ...this.themeSettings, ...cleanedSettings }
      localStorage.setItem('themeSettings', JSON.stringify(this.themeSettings))
      this.applyThemeSettings(this.themeSettings)
      
      // 立即触发主题变更事件，通知所有组件
      const event = new CustomEvent('theme-settings-changed', {
        detail: this.themeSettings
      });
      document.dispatchEvent(event);
      console.log('Store: 主题设置已更新并触发事件', this.themeSettings);
    },
    
    // 保存通知设置
    setNotificationSettings(settings) {
      this.notificationSettings = { ...settings }
      localStorage.setItem('notificationSettings', JSON.stringify(this.notificationSettings))
      this.applyNotificationSettings()
    },
    
    // 重置所有设置
    resetAllSettings() {
      // 重置基本设置
      this.basicSettings = {
        defaultPage: '/admin/home',
        collapseSidebar: false,
        tableDensity: 'default',
        enableTransition: true,
        transitionType: 'fade'
      }
      localStorage.setItem('basicSettings', JSON.stringify(this.basicSettings))
      
      // 重置主题设置
      this.themeSettings = {
        mode: 'light',
        primaryColor: '#FF9E2C',
        navBackground: '#304156',
        contentBackground: '#f5f7fa',
        borderRadius: 4,
        shadowLevel: 'medium'
      }
      localStorage.setItem('themeSettings', JSON.stringify(this.themeSettings))
      
      // 重置通知设置
      this.notificationSettings = {
        desktopNotification: true,
        soundNotification: true,
        newOrderNotification: true,
        orderStatusNotification: true,
        dailyReport: false,
        weeklyReport: true,
        monthlyReport: true
      }
      localStorage.setItem('notificationSettings', JSON.stringify(this.notificationSettings))
      
      // 应用所有设置
      this.applyAllSettings()
    },
    
    // 应用基本设置到整个应用
    applyBasicSettings() {
      // 1. 语言设置已移除，系统固定使用中文
      console.log('应用基本设置 - 语言切换功能已移除')
      
             // 2. 应用页面过渡动画设置
       if (typeof window.__VUE_APP_PAGE_TRANSITION === 'function') {
         const transitionType = this.basicSettings.enableTransition 
           ? (this.basicSettings.transitionType || 'fade') 
           : 'none'
         window.__VUE_APP_PAGE_TRANSITION(transitionType)
       }
      
      // 3. 应用表格密度设置到Element Plus的配置
      document.body.setAttribute('data-el-table-size', this.basicSettings.tableDensity)
      
      // 4. 应用表格密度CSS类
      const densityClasses = ['table-density-default', 'table-density-medium', 'table-density-small']
      densityClasses.forEach(cls => document.body.classList.remove(cls))
      document.body.classList.add(`table-density-${this.basicSettings.tableDensity}`)
      
      // 5. 触发侧边栏变化事件
      window.dispatchEvent(new CustomEvent('sidebar-collapse-change', { 
        detail: { collapsed: this.basicSettings.collapseSidebar } 
      }))
      
             // 6. 应用页面过渡动画类型
       const transitionType = this.basicSettings.enableTransition 
         ? (this.basicSettings.transitionType || 'fade') 
         : 'none'
       document.body.setAttribute('data-page-transition', transitionType)
      
      // 7. 存储默认页面设置到全局
      if (this.basicSettings.defaultPage) {
        window.__DEFAULT_PAGE = this.basicSettings.defaultPage
      }
      
      console.log('Basic settings applied:', this.basicSettings)
    },
    
    // 应用主题设置到整个应用
    applyThemeSettings(settings = null) {
      const themeSettings = settings || this.themeSettings;
      
      // 添加主题切换动画
      document.documentElement.style.setProperty('--theme-transition', 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)');
      
      // 应用主色及其变体
      if (themeSettings.primaryColor) {
        document.documentElement.style.setProperty('--primary-color', themeSettings.primaryColor);
        
        // 生成主色的亮暗变体
        const lightenColor = (color, percent) => {
          const num = parseInt(color.replace('#', ''), 16),
            amt = Math.round(2.55 * percent),
            R = (num >> 16) + amt,
            G = (num >> 8 & 0x00FF) + amt,
            B = (num & 0x0000FF) + amt;
          return '#' + (0x1000000 + (R < 255 ? R < 1 ? 0 : R : 255) * 0x10000 +
            (G < 255 ? G < 1 ? 0 : G : 255) * 0x100 +
            (B < 255 ? B < 1 ? 0 : B : 255))
            .toString(16)
            .slice(1);
        }
        
        const darkenColor = (color, percent) => {
          const num = parseInt(color.replace('#', ''), 16),
            amt = Math.round(2.55 * percent),
            R = (num >> 16) - amt,
            G = (num >> 8 & 0x00FF) - amt,
            B = (num & 0x0000FF) - amt;
          return '#' + (0x1000000 + (R > 0 ? R : 0) * 0x10000 +
            (G > 0 ? G : 0) * 0x100 +
            (B > 0 ? B : 0))
            .toString(16)
            .slice(1);
        }
        
        document.documentElement.style.setProperty('--primary-light', lightenColor(themeSettings.primaryColor, 20));
        document.documentElement.style.setProperty('--primary-dark', darkenColor(themeSettings.primaryColor, 20));
        
        // 更新hover状态颜色 - 基于主色半透明
        const menuHoverColor = `rgba(${this.hexToRgb(themeSettings.primaryColor)}, 0.2)`;
        document.documentElement.style.setProperty('--hover-color', menuHoverColor);
        document.documentElement.style.setProperty('--menu-hover', menuHoverColor);
      }
      
      // 应用背景色设置
      if (themeSettings.navBackground) {
        document.documentElement.style.setProperty('--nav-background', themeSettings.navBackground);
        document.documentElement.style.setProperty('--dark-bg', themeSettings.navBackground);
      }
      
      if (themeSettings.contentBackground) {
        document.documentElement.style.setProperty('--content-background', themeSettings.contentBackground);
        document.documentElement.style.setProperty('--light-bg', themeSettings.contentBackground);
      }
      
      // 应用圆角设置
      if (themeSettings.borderRadius !== undefined) {
        document.documentElement.style.setProperty('--border-radius', `${themeSettings.borderRadius}px`);
      }
      
      // 应用阴影设置
      if (themeSettings.shadowLevel) {
        let shadowValue = '0 2px 12px 0 rgba(0, 0, 0, 0.1)';
        switch (themeSettings.shadowLevel) {
          case 'none':
            shadowValue = 'none';
            break;
          case 'light':
            shadowValue = '0 2px 8px 0 rgba(0, 0, 0, 0.05)';
            break;
          case 'medium':
            shadowValue = '0 4px 16px 0 rgba(0, 0, 0, 0.1)';
            break;
          case 'strong':
            shadowValue = '0 8px 24px 0 rgba(0, 0, 0, 0.15)';
            break;
        }
        document.documentElement.style.setProperty('--box-shadow', shadowValue);
        document.documentElement.style.setProperty('--card-shadow', shadowValue);
      }
      
      // 处理深色/浅色模式切换
      if (themeSettings.mode === 'dark') {
        document.documentElement.classList.add('dark-mode');
        document.documentElement.classList.remove('light-mode');
        // 深色模式下的颜色调整
        document.documentElement.style.setProperty('--text-primary', '#ffffff');
        document.documentElement.style.setProperty('--text-secondary', '#cccccc');
        document.documentElement.style.setProperty('--border-color', '#333333');
      } else if (themeSettings.mode === 'light') {
        document.documentElement.classList.add('light-mode');
        document.documentElement.classList.remove('dark-mode');
        // 浅色模式下的颜色调整
        document.documentElement.style.setProperty('--text-primary', '#303133');
        document.documentElement.style.setProperty('--text-secondary', '#606266');
        document.documentElement.style.setProperty('--border-color', '#DCDFE6');
      } else if (themeSettings.mode === 'auto') {
        // 根据系统主题设置
        const prefersDarkMode = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
        if (prefersDarkMode) {
          document.documentElement.classList.add('dark-mode');
          document.documentElement.classList.remove('light-mode');
          document.documentElement.style.setProperty('--text-primary', '#ffffff');
          document.documentElement.style.setProperty('--text-secondary', '#cccccc');
          document.documentElement.style.setProperty('--border-color', '#333333');
        } else {
          document.documentElement.classList.add('light-mode');
          document.documentElement.classList.remove('dark-mode');
          document.documentElement.style.setProperty('--text-primary', '#303133');
          document.documentElement.style.setProperty('--text-secondary', '#606266');
          document.documentElement.style.setProperty('--border-color', '#DCDFE6');
        }
        
        // 监听系统主题变化
        if (!this._systemThemeListener) {
          this._systemThemeListener = (e) => {
            if (this.themeSettings.mode === 'auto') {
              if (e.matches) {
                document.documentElement.classList.add('dark-mode');
                document.documentElement.classList.remove('light-mode');
                document.documentElement.style.setProperty('--text-primary', '#ffffff');
                document.documentElement.style.setProperty('--text-secondary', '#cccccc');
                document.documentElement.style.setProperty('--border-color', '#333333');
              } else {
                document.documentElement.classList.add('light-mode');
                document.documentElement.classList.remove('dark-mode');
                document.documentElement.style.setProperty('--text-primary', '#303133');
                document.documentElement.style.setProperty('--text-secondary', '#606266');
                document.documentElement.style.setProperty('--border-color', '#DCDFE6');
              }
            }
          };
          window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', this._systemThemeListener);
        }
      }
      
      // 触发自定义事件，通知其他组件
      const event = new CustomEvent('theme-settings-changed', {
        detail: themeSettings
      });
      document.dispatchEvent(event);
    },
    
    // 应用通知设置到整个应用
    applyNotificationSettings() {
      // 桌面通知权限
      if (this.notificationSettings.desktopNotification && 'Notification' in window) {
        if (Notification.permission !== 'granted' && Notification.permission !== 'denied') {
          Notification.requestPermission()
        }
      }
      
      // 触发通知设置变化事件
      window.dispatchEvent(new CustomEvent('notification-settings-changed', { 
        detail: this.notificationSettings 
      }))
    },
    
    // 应用所有设置到整个应用
    applyAllSettings() {
      this.applyBasicSettings()
      this.applyThemeSettings()
      this.applyNotificationSettings()
    },
    
    // 辅助函数：将16进制颜色转换为RGB
    hexToRgb(hex) {
      // 参数验证：如果颜色为空或无效，返回默认RGB值
      if (!hex || typeof hex !== 'string') {
        return '255, 158, 44'; // 默认橙色的RGB值
      }
      
      // 移除#号
      hex = hex.replace('#', '');
      
      // 验证十六进制格式
      if (!/^[0-9A-Fa-f]{3}$|^[0-9A-Fa-f]{6}$/.test(hex)) {
        return '255, 158, 44'; // 无效格式时返回默认值
      }
      
      // 处理简写形式，例如 #FFF 转为 #FFFFFF
      if (hex.length === 3) {
        hex = hex.split('').map(h => h + h).join('');
      }
      
      // 解析RGB值
      const r = parseInt(hex.substring(0, 2), 16);
      const g = parseInt(hex.substring(2, 4), 16);
      const b = parseInt(hex.substring(4, 6), 16);
      
      return `${r}, ${g}, ${b}`;
    }
  },
  
  getters: {
    // 获取基本设置
    getBasicSettings() {
      return this.basicSettings
    },
    
    // 获取主题设置
    getThemeSettings() {
      return this.themeSettings
    },
    
    // 获取通知设置
    getNotificationSettings() {
      return this.notificationSettings
    }
  }
})

// Export both ways for compatibility
export { useSettingsStore }
export default useSettingsStore 