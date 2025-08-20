package com.example.demo02.service.impl;

import com.example.demo02.constant.ImagePathConstants;
import com.example.demo02.mapper.SuggestionMapper;
import com.example.demo02.service.SuggestionService;
import com.minio.service.FileStorageService;
import com.minio.vo.FileUploadResult;
import com.result.Result;
import com.dto.suggestion.SuggestionSubmitDTO;
import com.dto.suggestion.SuggestionQueryDTO;
import com.entity.suggestion.Suggestion;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 学生端建议反馈服务实现
 */
@Service
@Slf4j
public class SuggestionServiceImpl implements SuggestionService {
    
    @Autowired
    private SuggestionMapper suggestionMapper;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // 允许的图片格式
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");
    
    // 最大文件大小 5MB
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    
    @Override
    @Transactional
    public Result<Suggestion> submitSuggestion(Long userId, SuggestionSubmitDTO submitDTO) {
        try {
            log.info("=== Service层开始处理建议提交 ===");
            log.info("输入参数: userId={}, submitDTO={}", userId, submitDTO);
            log.info("用户提交建议，用户ID: {}, 类型: {}, 标题: {}", userId, submitDTO.getType(), submitDTO.getTitle());
            
            // 验证输入参数
            log.debug("开始验证建议类型...");
            if (!isValidSuggestionType(submitDTO.getType())) {
                log.warn("无效的建议类型: {}", submitDTO.getType());
                return Result.error("无效的建议类型");
            }
            log.debug("建议类型验证通过: {}", submitDTO.getType());
            
            // 创建建议对象
            log.debug("开始创建建议对象...");
            log.debug("创建参数: userId={}, userType=campus, restaurantId={}, type={}, title={}, content={}, contactInfo={}, priority={}", 
                    userId, submitDTO.getRestaurantId(), submitDTO.getType(), submitDTO.getTitle(), 
                    submitDTO.getContent(), submitDTO.getContactInfo(), submitDTO.getPriority());
            
            Suggestion suggestion = Suggestion.createSuggestion(
                userId,
                "campus", // 学生端固定为campus类型
                submitDTO.getRestaurantId(),
                submitDTO.getType(),
                submitDTO.getTitle(),
                submitDTO.getContent(),
                submitDTO.getContactInfo(),
                submitDTO.getPriority()
            );
            log.info("建议对象创建成功: id={}, userId={}, type={}, status={}", 
                    suggestion.getId(), suggestion.getUserId(), suggestion.getType(), suggestion.getStatus());
            
            // 处理图片列表
            log.debug("开始处理图片列表...");
            if (submitDTO.getImages() != null && !submitDTO.getImages().isEmpty()) {
                log.debug("图片列表不为空，准备序列化: {}", submitDTO.getImages());
                try {
                    String imagesJson = objectMapper.writeValueAsString(submitDTO.getImages());
                    suggestion.setImages(imagesJson);
                    log.debug("图片列表序列化成功: {}", imagesJson);
                } catch (JsonProcessingException e) {
                    log.error("序列化图片列表失败", e);
                    return Result.error("图片数据处理失败");
                }
            } else {
                log.debug("图片列表为空，跳过处理");
            }
            
            // 处理标签列表
            log.debug("开始处理标签列表...");
            if (submitDTO.getTags() != null && !submitDTO.getTags().isEmpty()) {
                log.debug("标签列表不为空，准备序列化: {}", submitDTO.getTags());
                try {
                    String tagsJson = objectMapper.writeValueAsString(submitDTO.getTags());
                    suggestion.setTags(tagsJson);
                    log.debug("标签列表序列化成功: {}", tagsJson);
                } catch (JsonProcessingException e) {
                    log.error("序列化标签列表失败", e);
                    return Result.error("标签数据处理失败");
                }
            } else {
                log.debug("标签列表为空，跳过处理");
            }
            
            // 保存到数据库
            log.info("开始保存建议到数据库...");
            log.debug("保存前的建议对象完整信息: {}", suggestion);
            
            int result = suggestionMapper.insertSuggestion(suggestion);
            log.info("数据库插入操作结果: {}", result);
            
            if (result > 0) {
                log.info("建议提交成功，生成的ID: {}", suggestion.getId());
                return Result.success(suggestion, "建议提交成功，我们会认真考虑您的建议");
            } else {
                log.error("数据库插入返回0，保存失败");
                return Result.error("建议提交失败");
            }
        } catch (Exception e) {
            log.error("=== Service层处理建议提交异常 ===", e);
            log.error("异常发生时的用户ID: {}", userId);
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常消息: {}", e.getMessage());
            log.error("完整堆栈信息:", e);
            return Result.error("建议提交失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<String> uploadImage(MultipartFile file, Long userId) {
        try {
            log.info("=== Service层开始处理建议图片上传 ===");
            log.info("输入参数: userId={}, fileName={}, fileSize={}", userId, file.getOriginalFilename(), file.getSize());
            
            // 验证文件
            log.debug("开始验证文件...");
            if (file.isEmpty()) {
                log.warn("文件为空");
                return Result.error("请选择要上传的文件");
            }
            log.debug("文件大小检查: {} bytes, 限制: {} bytes", file.getSize(), MAX_FILE_SIZE);
            
            if (file.getSize() > MAX_FILE_SIZE) {
                log.warn("文件过大: {} > {}", file.getSize(), MAX_FILE_SIZE);
                return Result.error("文件大小不能超过5MB");
            }
            
            String originalFilename = file.getOriginalFilename();
            log.debug("开始验证文件格式: {}", originalFilename);
            if (!isValidImageFile(originalFilename)) {
                log.warn("文件格式无效: {}", originalFilename);
                return Result.error("只支持JPG、PNG、JPEG、GIF、WEBP格式的图片");
            }
            log.debug("文件验证通过");
            
            // 生成唯一文件名
            String extension = getFileExtension(originalFilename);
            String fileName = generateSuggestionImageFileName(extension, userId);
            log.debug("生成文件名: {}", fileName);
            
            // 使用MinIO存储服务上传到建议图片目录
            log.debug("开始上传到MinIO，存储路径: {}", ImagePathConstants.SUGGESTION_IMAGES);
            FileUploadResult uploadResult = fileStorageService.uploadFile(file, ImagePathConstants.SUGGESTION_IMAGES, fileName);
            log.debug("MinIO上传成功，文件URL: {}", uploadResult.getFileUrl());
            
            log.info("建议图片上传成功，用户ID: {}, 文件路径: {}", userId, uploadResult.getFileUrl());
            return Result.success(uploadResult.getFileUrl(), "建议图片上传成功");
            
        } catch (Exception e) {
            log.error("=== Service层处理建议图片上传异常 ===", e);
            log.error("异常发生时的用户ID: {}", userId);
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常消息: {}", e.getMessage());
            log.error("完整堆栈信息:", e);
            return Result.error("建议图片上传失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Map<String, Object>> getSuggestions(SuggestionQueryDTO queryDTO) {
        try {
            log.info("查询建议列表，查询条件: {}", queryDTO);
            
            // 构建查询参数
            Map<String, Object> params = buildQueryParams(queryDTO);
            
            // 计算分页参数
            int offset = (queryDTO.getPage() - 1) * queryDTO.getSize();
            params.put("offset", offset);
            params.put("limit", queryDTO.getSize());
            
            // 查询数据
            List<Suggestion> suggestions = suggestionMapper.getSuggestionsByQuery(params);
            Long total = suggestionMapper.countSuggestionsByQuery(params);
            
            // 处理图片和标签数据
            for (Suggestion suggestion : suggestions) {
                parseJsonFields(suggestion);
            }
            
            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("records", suggestions);
            result.put("total", total);
            result.put("page", queryDTO.getPage());
            result.put("size", queryDTO.getSize());
            result.put("pages", (total + queryDTO.getSize() - 1) / queryDTO.getSize());
            
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("查询建议列表失败", e);
            return Result.error("查询建议列表失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Suggestion> getSuggestionDetail(Long suggestionId, Long userId) {
        try {
            log.info("查询建议详情，建议ID: {}, 用户ID: {}", suggestionId, userId);
            
            Suggestion suggestion = suggestionMapper.getSuggestionDetailById(suggestionId);
            
            if (suggestion == null) {
                return Result.error("建议不存在");
            }
            
            // 验证权限（用户只能查看自己的建议）
            if (!suggestion.getUserId().equals(userId)) {
                return Result.error("无权限查看此建议");
            }
            
            // 解析JSON字段
            parseJsonFields(suggestion);
            
            return Result.success(suggestion);
            
        } catch (Exception e) {
            log.error("查询建议详情失败，建议ID: {}", suggestionId, e);
            return Result.error("查询建议详情失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<List<Map<String, Object>>> getSuggestionCategories() {
        try {
            List<Map<String, Object>> categories = new ArrayList<>();
            
            categories.add(createCategory("service", "服务建议", "工作人员服务态度、效率等相关建议", "👥"));
            categories.add(createCategory("food", "菜品建议", "菜品质量、口味、营养搭配等相关建议", "🍽️"));
            categories.add(createCategory("environment", "环境建议", "餐厅环境、设施、清洁卫生等建议", "🏢"));
            categories.add(createCategory("facility", "设施建议", "餐厅设备、硬件设施等建议", "🔧"));
            categories.add(createCategory("other", "其他建议", "其他类型的建议和意见", "💭"));
            
            return Result.success(categories);
            
        } catch (Exception e) {
            log.error("获取建议分类失败", e);
            return Result.error("获取建议分类失败：" + e.getMessage());
        }
    }
    

    
    @Override
    @Transactional
    public Result<String> deleteSuggestion(Long suggestionId, Long userId) {
        try {
            log.info("删除建议，建议ID: {}, 用户ID: {}", suggestionId, userId);
            
            // 查询建议
            Suggestion suggestion = suggestionMapper.getSuggestionById(suggestionId);
            if (suggestion == null) {
                return Result.error("建议不存在");
            }
            
            // 验证权限
            if (!suggestion.getUserId().equals(userId)) {
                return Result.error("无权限删除此建议");
            }
            
            // 验证状态（只能删除待处理的建议）
            if (!"pending".equals(suggestion.getStatus())) {
                return Result.error("只能删除待处理状态的建议");
            }
            
            // 删除建议
            int result = suggestionMapper.deleteSuggestionById(suggestionId);
            
            if (result > 0) {
                log.info("建议删除成功，ID: {}", suggestionId);
                return Result.success("建议删除成功");
            } else {
                return Result.error("建议删除失败");
            }
            
        } catch (Exception e) {
            log.error("删除建议失败，建议ID: {}", suggestionId, e);
            return Result.error("删除建议失败：" + e.getMessage());
        }
    }
    
    // ==================== 私有辅助方法 ====================
    
    /**
     * 验证建议类型是否有效
     */
    private boolean isValidSuggestionType(String type) {
        Set<String> validTypes = Set.of("service", "food", "environment", "facility", "other");
        return validTypes.contains(type);
    }
    
    /**
     * 验证是否为有效的图片文件
     */
    private boolean isValidImageFile(String filename) {
        if (!StringUtils.hasText(filename)) {
            return false;
        }
        String extension = getFileExtension(filename).toLowerCase();
        return ALLOWED_EXTENSIONS.contains(extension);
    }
    
    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (!StringUtils.hasText(filename)) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        return lastDotIndex > 0 ? filename.substring(lastDotIndex + 1) : "";
    }
    
    /**
     * 为建议图片生成唯一文件名
     */
    private String generateSuggestionImageFileName(String extension, Long userId) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return String.format("suggestion_%s_%s_%s.%s", userId, timestamp, uuid, extension);
    }
    
    /**
     * 构建查询参数
     */
    private Map<String, Object> buildQueryParams(SuggestionQueryDTO queryDTO) {
        Map<String, Object> params = new HashMap<>();
        
        if (queryDTO.getUserId() != null) {
            params.put("userId", queryDTO.getUserId());
        }
        if (StringUtils.hasText(queryDTO.getType())) {
            params.put("type", queryDTO.getType());
        }
        if (StringUtils.hasText(queryDTO.getStatus())) {
            params.put("status", queryDTO.getStatus());
        }
        if (queryDTO.getRestaurantId() != null) {
            params.put("restaurantId", queryDTO.getRestaurantId());
        }
        if (queryDTO.getPriority() != null) {
            params.put("priority", queryDTO.getPriority());
        }
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            params.put("keyword", queryDTO.getKeyword());
        }
        if (StringUtils.hasText(queryDTO.getStartTime())) {
            params.put("startTime", queryDTO.getStartTime());
        }
        if (StringUtils.hasText(queryDTO.getEndTime())) {
            params.put("endTime", queryDTO.getEndTime());
        }
        
        // 排序参数
        params.put("orderBy", StringUtils.hasText(queryDTO.getOrderBy()) ? queryDTO.getOrderBy() : "created_at");
        params.put("orderDirection", "desc".equalsIgnoreCase(queryDTO.getOrderDirection()) ? "DESC" : "ASC");
        
        return params;
    }
    
    /**
     * 解析JSON字段
     */
    private void parseJsonFields(Suggestion suggestion) {
        try {
            // 解析图片列表
            if (StringUtils.hasText(suggestion.getImages())) {
                List<String> imageList = objectMapper.readValue(suggestion.getImages(), List.class);
                suggestion.setImageList(imageList);
            }
            
            // 解析标签列表
            if (StringUtils.hasText(suggestion.getTags())) {
                List<String> tagList = objectMapper.readValue(suggestion.getTags(), List.class);
                suggestion.setTagList(tagList);
            }
        } catch (JsonProcessingException e) {
            log.error("解析JSON字段失败", e);
        }
    }
    
    /**
     * 创建分类对象
     */
    private Map<String, Object> createCategory(String id, String name, String description, String icon) {
        Map<String, Object> category = new HashMap<>();
        category.put("id", id);
        category.put("name", name);
        category.put("description", description);
        category.put("icon", icon);
        return category;
    }
} 