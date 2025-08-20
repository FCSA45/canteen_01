// 菜单切换功能调试脚本
// 可以在浏览器控制台中运行此脚本来测试API调用

console.log('=== 菜单切换功能调试开始 ===');

// 测试API调用的函数
async function testSwitchMenuAPI() {
    // 首先获取当前窗口的菜单数据
    console.log('1. 获取当前窗口菜单数据...');
    
    try {
        // 假设当前选择的窗口ID为1，日期为今天
        const today = new Date().toISOString().split('T')[0];
        const windowId = 1;
        const mealType = 'lunch';
        
        const menusResponse = await fetch(`/admin/menus?windowId=${windowId}&date=${today}&mealType=${mealType}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
            }
        });
        
        if (!menusResponse.ok) {
            console.error('获取菜单失败，状态码:', menusResponse.status);
            return;
        }
        
        const menusData = await menusResponse.json();
        console.log('菜单数据响应:', menusData);
        
        if (menusData.code !== 200 || !menusData.data || menusData.data.length === 0) {
            console.log('没有找到菜单数据');
            return;
        }
        
        console.log('找到菜单数量:', menusData.data.length);
        
        // 查找备用菜单（is_active = false）
        const standbyMenu = menusData.data.find(menu => menu.is_active === false);
        const activeMenu = menusData.data.find(menu => menu.is_active === true);
        
        console.log('当前活跃菜单:', activeMenu);
        console.log('当前备用菜单:', standbyMenu);
        
        if (!standbyMenu) {
            console.log('没有找到备用菜单，无法进行切换测试');
            return;
        }
        
        // 测试切换API
        console.log('2. 开始测试菜单切换...');
        console.log('即将切换的菜单ID:', standbyMenu.id);
        
        const switchResponse = await fetch(`/admin/menus/${standbyMenu.id}/switch-active`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            }
        });
        
        console.log('切换API响应状态:', switchResponse.status);
        
        const switchData = await switchResponse.json();
        console.log('切换API响应数据:', switchData);
        
        if (switchData.code === 200) {
            console.log('✅ API调用成功！菜单切换成功');
            
            // 再次获取菜单数据验证切换结果
            console.log('3. 验证切换结果...');
            const verifyResponse = await fetch(`/admin/menus?windowId=${windowId}&date=${today}&mealType=${mealType}`, {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json',
                }
            });
            
            const verifyData = await verifyResponse.json();
            console.log('验证数据:', verifyData);
            
            if (verifyData.code === 200) {
                const newActiveMenu = verifyData.data.find(menu => menu.is_active === true);
                const newStandbyMenu = verifyData.data.find(menu => menu.is_active === false);
                
                console.log('切换后的活跃菜单:', newActiveMenu);
                console.log('切换后的备用菜单:', newStandbyMenu);
                
                if (newActiveMenu && newActiveMenu.id === standbyMenu.id) {
                    console.log('✅ 切换验证成功！原备用菜单已变为活跃菜单');
                } else {
                    console.log('❌ 切换验证失败！菜单状态未正确更新');
                }
            }
        } else {
            console.log('❌ API调用失败:', switchData.message || '未知错误');
        }
        
    } catch (error) {
        console.error('❌ 测试过程中发生错误:', error);
    }
}

// 测试前端事件流程的函数
function testFrontendEventFlow() {
    console.log('=== 测试前端事件流程 ===');
    
    // 检查Vue应用是否存在
    if (typeof window.app !== 'undefined' || document.querySelector('#app').__vue__) {
        console.log('✅ Vue应用已检测到');
        
        // 尝试模拟点击切换按钮
        const switchButton = document.querySelector('[class*="header-right"] button[type="success"]');
        if (switchButton) {
            console.log('✅ 找到切换按钮');
            console.log('按钮文本:', switchButton.textContent);
            
            // 添加事件监听器来跟踪点击
            switchButton.addEventListener('click', function(e) {
                console.log('🔥 切换按钮被点击了！');
                console.log('点击事件:', e);
            });
            
        } else {
            console.log('❌ 未找到切换按钮');
        }
    } else {
        console.log('❌ 未检测到Vue应用');
    }
}

// 运行测试
console.log('请在菜单管理页面的控制台中运行以下命令：');
console.log('1. testSwitchMenuAPI() - 测试API调用');
console.log('2. testFrontendEventFlow() - 测试前端事件流程');

// 导出函数到全局作用域
window.testSwitchMenuAPI = testSwitchMenuAPI;
window.testFrontendEventFlow = testFrontendEventFlow;

console.log('=== 调试脚本加载完成 ===');
