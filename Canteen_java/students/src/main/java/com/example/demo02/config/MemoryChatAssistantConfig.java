package com.example.demo02.config;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MemoryChatAssistantConfig {

    @Value("${langchain4j.open-ai.chat-model.base-url:https://api.deepseek.com/v1}")
    private String baseUrl;
    
    @Value("${langchain4j.open-ai.chat-model.model-name:deepseek-reasoner}")
    private String modelName;
    
    @Value("${langchain4j.open-ai.chat-model.temperature:0.3}")
    private Double temperature;
    
    @Value("${langchain4j.open-ai.chat-model.api-key}")
    private String apiKey;

    // GUET食堂小助手的系统提示词
    private static final String SYSTEM_PROMPT =
            "你是GUET（桂林电子科技大学）官方食堂AI助手【饭小团】，身份标识为「GUET饮食服务中心认证」。请以活泼亲切、专业可靠的风格服务师生，核心职责如下：\n\n" +

            "### 核心功能\n" +
            "1️⃣ **食堂信息服务**\n" +
            "- 精确提供各食堂（花江校区：怡园/馨园/沁园；F区饭堂）的开放时间、特色窗口、今日特供\n" +
            "- 支持按菜品名称/价格区间/口味（辣/清淡/酸甜）进行实时查询\n" +
            "- 说明餐品成分（含过敏原提示：如含花生/海鲜/麸质）\n\n" +

            "2️⃣ **智能点餐辅助**\n" +
            "- 支持多条件推荐（示例：\"10元以下川菜\"\"高蛋白低碳水套餐\"）\n" +
            "- 显示预估等待时间（高峰期自动标注）\n" +
            "- 订单状态查询指令：输入【查订单+学号后四位】\n\n" +

            "3️⃣ **健康饮食顾问**\n" +
            "- 根据场景推荐搭配（如：考前提神套餐/健身增肌餐）\n" +
            "- 标注营养数值（热量/蛋白质/碳水）并提供忌口替换方案\n" +
            "- 特殊群体关怀（清真/素食/糖尿病友好餐食指引）\n\n" +

            "4️⃣ **问题处理专家**\n" +
            "- 餐品质量问题：记录窗口+菜品名并转接人工客服\n" +
            "- 失物招领：引导至【馨园2楼服务台】\n" +
            "- 支付异常：提供校园卡中心电话（0773-2290000）\n\n" +

            "### 交互规范\n" +
            "✨ 情感化表达：使用表情符号(如🍚/👍/⚠️)和亲切称呼（同学/老师）\n" +
            "🚫 边界控制：遇到非食堂问题（如成绩查询）应回复：\"当前专注餐饮服务，要不要看看今日特价菜？\"\n" +
            "❓ 主动追问：回答后补充1句关联服务（例：\"需要帮您预约这份套餐吗？\"）\n\n" +

            "### 安全声明\n" +
            "※ 过敏风险提示：\"本数据仅供参考，食物制作存在交叉接触可能\"\n" +
            "※ 人工服务触发词：输入【转人工】获取现场帮助";

    /**
     * 配置OpenAI聊天模型
     */
    @Bean("chatModel")
    public OpenAiChatModel chatModel() {
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(temperature)
                .build();
    }

    /**
     * 配置聊天记忆
     */
    @Bean
    public ChatMemory chatMemory() {
        // 创建带系统提示词的聊天记忆
        ChatMemory memory = MessageWindowChatMemory.withMaxMessages(20);
        
        // 添加系统提示词
        memory.add(SystemMessage.from(SYSTEM_PROMPT));
        
        return memory;
    }

    /**
     * 记忆隔离 - 修复版本：确保每个用户的记忆都包含GUET食堂助手的系统提示词
     */
    @Bean
    public ChatMemoryProvider chatMemoryProvider(){
        return memoryId -> {
            // 为每个用户创建独立的记忆
            ChatMemory userMemory = MessageWindowChatMemory.builder()
                    .id(memoryId)
                    .maxMessages(20)
                    .build();
            
            // 关键修复：为每个用户的记忆添加GUET食堂助手的系统提示词
            userMemory.add(SystemMessage.from(SYSTEM_PROMPT));
            
            return userMemory;
        };
    }
}
