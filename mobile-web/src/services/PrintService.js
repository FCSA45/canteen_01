/**
 * 打印服务 - 提供与后端打印系统交互的统一接口
 */
import axios from 'axios';
import { ElMessage } from 'element-plus';

/**
 * 打印服务类
 */
class PrintService {
  /**
   * 打印订单小票
   * @param {Object} order 订单数据
   * @param {Object} options 打印选项
   * @returns {Promise} 打印结果
   */
  async printOrder(order, options = {}) {
    try {
      // 在实际项目中，这里应该调用后端API
      const printOptions = {
        templateId: options.templateId || 'order-receipt', // 模板ID
        printerId: options.printerId,                      // 打印机ID
        copies: options.copies || 1,                       // 打印份数
        ...this._getContentOptions(options)                // 内容选项
      };
      
      // 模拟API调用
      console.log('打印订单:', order.orderNo, printOptions);
      
      // 在此处调用实际API
      // 例如: const response = await axios.post('/api/print/order', { order, ...printOptions });
      
      // 模拟成功响应
      await this._simulateApiCall();
      
      ElMessage.success('订单小票已发送至打印机');
      return { success: true };
    } catch (error) {
      console.error('打印订单失败:', error);
      ElMessage.error('打印失败: ' + (error.message || '未知错误'));
      return { success: false, error };
    }
  }
  
  /**
   * 打印测试页
   * @param {Object} options 打印选项
   * @returns {Promise} 打印结果
   */
  async printTestPage(options = {}) {
    try {
      ElMessage.info('正在发送测试页到打印机...');
      
      const printOptions = {
        templateId: options.templateId || 'test-page',     // 模板ID
        printerId: options.printerId,                      // 打印机ID
        copies: 1,                                         // 打印份数
        ...this._getContentOptions(options)                // 内容选项
      };
      
      // 模拟API调用
      console.log('打印测试页:', printOptions);
      
      // 在此处调用实际API
      // 例如: const response = await axios.post('/api/print/test', printOptions);
      
      // 模拟成功响应
      await this._simulateApiCall(1500);
      
      ElMessage.success('测试页已发送到打印机');
      return { success: true };
    } catch (error) {
      console.error('打印测试页失败:', error);
      ElMessage.error('打印测试页失败: ' + (error.message || '未知错误'));
      return { success: false, error };
    }
  }
  
  /**
   * 获取打印预览
   * @param {Object} order 订单数据
   * @param {Object} options 打印选项
   * @returns {Promise} 预览内容
   */
  async getPrintPreview(order, options = {}) {
    try {
      const previewOptions = {
        templateId: options.templateId || 'order-receipt', // 模板ID
        ...this._getContentOptions(options)                // 内容选项
      };
      
      // 模拟API调用
      console.log('获取打印预览:', order.orderNo, previewOptions);
      
      // 在此处调用实际API
      // 例如: const response = await axios.post('/api/print/preview', { order, ...previewOptions });
      
      // 模拟成功响应
      await this._simulateApiCall();
      
      // 返回预览HTML或URL
      return { 
        success: true, 
        previewHtml: this._getMockPreviewHtml(order, options)
      };
    } catch (error) {
      console.error('获取打印预览失败:', error);
      return { success: false, error };
    }
  }
  
  /**
   * 获取所有可用的打印模板
   * @returns {Promise} 模板列表
   */
  async getTemplates() {
    try {
      // 在此处调用实际API
      // 例如: const response = await axios.get('/api/print/templates');
      
      // 模拟成功响应
      await this._simulateApiCall();
      
      // 返回模板列表
      return { 
        success: true, 
        templates: [
          { id: 'order-receipt', name: '订单小票', description: '标准订单小票' },
          { id: 'kitchen-order', name: '厨房制作单', description: '用于后厨制作的详细单据' },
          { id: 'compact-receipt', name: '简洁小票', description: '简化版订单小票，节省纸张' }
        ]
      };
    } catch (error) {
      console.error('获取模板列表失败:', error);
      return { success: false, error };
    }
  }
  
  /**
   * 获取所有可用的打印机
   * @returns {Promise} 打印机列表
   */
  async getPrinters() {
    try {
      // 在此处调用实际API
      // 例如: const response = await axios.get('/api/print/printers');
      
      // 模拟成功响应
      await this._simulateApiCall();
      
      // 返回打印机列表
      return { 
        success: true, 
        printers: [
          { 
            id: '1', 
            name: '前台打印机', 
            type: 'thermal', 
            address: '192.168.1.100', 
            status: 'online',
            isEnabled: true,
            description: '热敏打印机，用于打印订单小票'
          },
          { 
            id: '2', 
            name: '厨房打印机', 
            type: 'thermal', 
            address: '192.168.1.101', 
            status: 'online',
            isEnabled: true,
            description: '厨房专用打印机，用于打印制作单'
          },
          { 
            id: '3', 
            name: '备用打印机', 
            type: 'laser', 
            address: '192.168.1.102', 
            status: 'offline',
            isEnabled: false,
            description: '激光打印机，备用设备'
          }
        ]
      };
    } catch (error) {
      console.error('获取打印机列表失败:', error);
      return { success: false, error };
    }
  }
  
  /**
   * 模拟API调用延迟
   * @param {number} delay 延迟时间(ms)
   * @returns {Promise} 延迟Promise
   */
  _simulateApiCall(delay = 800) {
    return new Promise(resolve => setTimeout(resolve, delay));
  }
  
  /**
   * 获取内容相关选项
   * @param {Object} options 原始选项
   * @returns {Object} 内容选项
   */
  _getContentOptions(options) {
    // 提取内容相关选项
    return {
      header: options.header,
      footer: options.footer,
      printContent: options.printContent || ['orderInfo', 'customerInfo', 'items', 'remarks'],
      showQrCode: options.printContent?.includes('qrcode') || false,
      windowInfo: options.windowInfo
    };
  }
  
  /**
   * 获取模拟预览HTML
   * @param {Object} order 订单数据
   * @param {Object} options 打印选项
   * @returns {string} 预览HTML
   */
  _getMockPreviewHtml(order, options) {
    // 这是一个模拟预览，实际项目中应由后端生成
    const windowInfo = options.windowInfo || { canteen: { name: '示例食堂' }, floor: 1, name: '示例窗口' };
    const header = options.header || `${windowInfo.canteen.name}-${windowInfo.floor}层-${windowInfo.name}`;
    
    return `
      <div style="font-family: monospace; width: 300px; padding: 10px; border: 1px solid #ddd;">
        <div style="text-align: center; font-weight: bold; padding-bottom: 10px;">${header}</div>
        <div style="border-top: 1px dashed #000; border-bottom: 1px dashed #000; padding: 10px 0;">
          <div>订单号: ${order.orderNo || 'DD00000000'}</div>
          <div>日期: ${new Date().toLocaleString()}</div>
          <div>用餐方式: ${order.diningType || '堂食'}</div>
          <div>顾客: ${order.customerName || '顾客'}</div>
        </div>
        <div style="padding: 10px 0;">
          <div style="display: flex; justify-content: space-between; font-weight: bold;">
            <span>品名</span>
            <span>数量</span>
            <span>金额</span>
          </div>
          ${(order.items || []).map(item => `
            <div style="display: flex; justify-content: space-between; padding: 5px 0;">
              <span>${item.name}</span>
              <span>x${item.quantity}</span>
              <span>¥${(item.price * item.quantity).toFixed(2)}</span>
            </div>
          `).join('')}
        </div>
        <div style="border-top: 1px dashed #000; padding-top: 10px; text-align: right; font-weight: bold;">
          总计: ¥${order.totalAmount || order.total || '0.00'}
        </div>
        ${order.remark ? `
          <div style="padding: 10px 0; border-top: 1px dashed #000;">
            <div style="font-weight: bold;">备注:</div>
            <div>${order.remark}</div>
          </div>
        ` : ''}
        <div style="text-align: center; padding-top: 10px; border-top: 1px dashed #000;">
          ${options.footer || '谢谢惠顾，欢迎再次光临!'}
        </div>
      </div>
    `;
  }
}

// 导出单例实例
export default new PrintService(); 