package com.example.demo01.util;

import com.example.demo01.config.RestaurantCodeConfig;
import com.example.demo01.mapper.StaffMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 员工工号生成器
 * 
 * 工号格式：{餐厅前缀}-{年份}-{序号}
 * 示例：CT01-2025-001、WY01-2025-015
 * 
 * 特点：
 * 1. 每个餐厅有独立的前缀
 * 2. 按年份分组，每年从001开始
 * 3. 并发安全，保证唯一性
 * 4. 支持配置化管理
 * 
 * @author Admin
 * @since 2024-12-19
 */
@Component
public class StaffCodeGenerator {

    private static final Logger logger = LoggerFactory.getLogger(StaffCodeGenerator.class);

    @Autowired
    private RestaurantCodeConfig restaurantCodeConfig;

    @Autowired
    private StaffMapper staffMapper;

    /**
     * 内存缓存：存储每个餐厅当年的最大序号
     * key: "餐厅ID-年份"，value: 当前最大序号
     */
    private final ConcurrentHashMap<String, AtomicInteger> cacheMap = new ConcurrentHashMap<>();

    /**
     * 工号格式正则表达式
     * 格式：前缀-年份-序号 (例如: CT01-2025-001)
     */
    private static final Pattern STAFF_CODE_PATTERN = Pattern.compile("^([A-Z0-9]{2,6})-(\\d{4})-(\\d{3,})$");

    /**
     * 生成员工工号
     * 
     * @param restaurantId 餐厅ID
     * @return 生成的员工工号
     */
    public String generateStaffCode(Long restaurantId) {
        if (restaurantId == null) {
            throw new IllegalArgumentException("餐厅ID不能为空");
        }

        try {
            // 获取餐厅代码前缀
            String prefix = restaurantCodeConfig.getCodePrefix(restaurantId);
            
            // 获取当前年份
            int currentYear = LocalDate.now().getYear();
            
            // 获取下一个序号
            int nextSequence = getNextSequence(restaurantId, currentYear);
            
            // 格式化工号
            String staffCode = String.format("%s-%d-%03d", prefix, currentYear, nextSequence);
            
            logger.info("为餐厅ID[{}]生成员工工号: {}", restaurantId, staffCode);
            return staffCode;
            
        } catch (Exception e) {
            logger.error("生成员工工号失败，餐厅ID: {}", restaurantId, e);
            throw new RuntimeException("生成员工工号失败: " + e.getMessage(), e);
        }
    }

    /**
     * 验证员工工号格式
     * 
     * @param staffCode 员工工号
     * @return 是否有效
     */
    public boolean isValidStaffCode(String staffCode) {
        if (staffCode == null || staffCode.trim().isEmpty()) {
            return false;
        }
        
        return STAFF_CODE_PATTERN.matcher(staffCode.trim()).matches();
    }

    /**
     * 解析员工工号
     * 
     * @param staffCode 员工工号
     * @return 解析结果 [前缀, 年份, 序号]
     */
    public String[] parseStaffCode(String staffCode) {
        if (!isValidStaffCode(staffCode)) {
            throw new IllegalArgumentException("无效的员工工号格式: " + staffCode);
        }
        
        Matcher matcher = STAFF_CODE_PATTERN.matcher(staffCode.trim());
        if (matcher.find()) {
            return new String[]{
                matcher.group(1), // 前缀
                matcher.group(2), // 年份
                matcher.group(3)  // 序号
            };
        }
        
        throw new IllegalArgumentException("解析员工工号失败: " + staffCode);
    }

    /**
     * 获取下一个序号（线程安全）
     * 
     * @param restaurantId 餐厅ID
     * @param year 年份
     * @return 下一个序号
     */
    private synchronized int getNextSequence(Long restaurantId, int year) {
        String cacheKey = restaurantId + "-" + year;
        
        // 从缓存获取当前最大序号
        AtomicInteger currentMax = cacheMap.get(cacheKey);
        
        if (currentMax == null) {
            // 缓存中没有，从数据库获取最大序号
            int maxFromDb = getMaxSequenceFromDatabase(restaurantId, year);
            currentMax = new AtomicInteger(maxFromDb);
            cacheMap.put(cacheKey, currentMax);
            
            logger.debug("初始化餐厅[{}]年份[{}]的序号缓存，最大序号: {}", restaurantId, year, maxFromDb);
        }
        
        // 原子递增并返回
        int nextSequence = currentMax.incrementAndGet();
        
        logger.debug("餐厅[{}]年份[{}]分配序号: {}", restaurantId, year, nextSequence);
        return nextSequence;
    }

    /**
     * 从数据库获取指定餐厅和年份的最大序号
     * 
     * @param restaurantId 餐厅ID
     * @param year 年份
     * @return 最大序号
     */
    private int getMaxSequenceFromDatabase(Long restaurantId, int year) {
        try {
            // 获取餐厅前缀
            String prefix = restaurantCodeConfig.getCodePrefix(restaurantId);
            
            // 构造工号模式：前缀-年份-%
            String codePattern = prefix + "-" + year + "-%";
            
            // 查询数据库中匹配的最大工号
            String maxStaffCode = staffMapper.getMaxStaffCodeByPattern(codePattern);
            
            if (maxStaffCode == null || maxStaffCode.trim().isEmpty()) {
                logger.debug("餐厅[{}]年份[{}]没有找到已有工号，从1开始", restaurantId, year);
                return 0; // 没有找到，从1开始（因为会递增）
            }
            
            // 解析最大工号中的序号
            String[] parts = parseStaffCode(maxStaffCode);
            int maxSequence = Integer.parseInt(parts[2]); // 序号部分
            
            logger.debug("餐厅[{}]年份[{}]数据库中最大序号: {}", restaurantId, year, maxSequence);
            return maxSequence;
            
        } catch (Exception e) {
            logger.error("从数据库获取最大序号失败，餐厅ID: {}, 年份: {}", restaurantId, year, e);
            return 0; // 出错时从1开始
        }
    }

    /**
     * 检查员工工号是否已存在
     * 
     * @param staffCode 员工工号
     * @return 是否已存在
     */
    public boolean isStaffCodeExists(String staffCode) {
        if (!isValidStaffCode(staffCode)) {
            return false;
        }
        
        try {
            return staffMapper.checkStaffIdExists(staffCode, null);
        } catch (Exception e) {
            logger.error("检查员工工号是否存在失败，工号: {}", staffCode, e);
            return true; // 出错时认为已存在，避免重复
        }
    }

    /**
     * 重新同步缓存（清空缓存，强制从数据库重新加载）
     */
    public void refreshCache() {
        cacheMap.clear();
        logger.info("员工工号序号缓存已清空，将从数据库重新加载");
    }

    /**
     * 获取指定餐厅当年已分配的员工数量
     * 
     * @param restaurantId 餐厅ID
     * @return 已分配员工数量
     */
    public int getCurrentYearStaffCount(Long restaurantId) {
        if (restaurantId == null) {
            return 0;
        }
        
        int currentYear = LocalDate.now().getYear();
        return getMaxSequenceFromDatabase(restaurantId, currentYear);
    }

    /**
     * 预生成指定数量的员工工号（用于批量导入）
     * 
     * @param restaurantId 餐厅ID
     * @param count 需要生成的数量
     * @return 生成的工号列表
     */
    public String[] batchGenerateStaffCodes(Long restaurantId, int count) {
        if (restaurantId == null || count <= 0) {
            throw new IllegalArgumentException("参数无效：餐厅ID不能为空，数量必须大于0");
        }
        
        if (count > 1000) {
            throw new IllegalArgumentException("一次批量生成数量不能超过1000个");
        }
        
        String[] codes = new String[count];
        for (int i = 0; i < count; i++) {
            codes[i] = generateStaffCode(restaurantId);
        }
        
        logger.info("为餐厅ID[{}]批量生成了{}个员工工号", restaurantId, count);
        return codes;
    }
}