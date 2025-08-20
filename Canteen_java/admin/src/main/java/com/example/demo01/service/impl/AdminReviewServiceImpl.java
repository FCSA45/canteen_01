package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.system.Reviews;
import com.example.demo01.mapper.ReviewsMapper;
import com.example.demo01.mapper.ReviewReplyMapper;
import com.example.demo01.pojo.ReviewReply;
import com.example.demo01.service.AdminReviewService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 管理员评价业务服务实现类
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Slf4j
@Service
public class AdminReviewServiceImpl extends ServiceImpl<ReviewsMapper, Reviews> implements AdminReviewService {

    @Autowired
    private ReviewsMapper reviewsMapper;

    @Autowired
    private ReviewReplyMapper reviewReplyMapper;

    // ==================== 评价查询功能 ====================

    @Override
    public IPage<Map<String, Object>> getAllReviewsPage(Integer current, Integer size, Map<String, Object> params) {
        try {
            log.info("查询所有评价列表，current: {}, size: {}, params: {}", current, size, params);
            
            // 创建分页对象
            Page<Map<String, Object>> page = new Page<>(current, size);
            
            // 执行分页查询
            IPage<Map<String, Object>> result = reviewsMapper.selectAllReviewsPage(page, params);
            
            // 如果分页插件没有正确计算总数，手动计算
            if (result.getTotal() == 0 && !result.getRecords().isEmpty()) {
                log.warn("分页插件返回total=0但有数据，手动计算总数");
                
                // 手动计算总数
                Long totalCount = reviewsMapper.countAllReviews(params);
                
                // 创建新的分页结果
                Page<Map<String, Object>> fixedPage = new Page<>(current, size, totalCount);
                fixedPage.setRecords(result.getRecords());
                
                log.info("手动修复分页结果: total={}, records={}", totalCount, result.getRecords().size());
                return fixedPage;
            }
            
            return result;
        } catch (Exception e) {
            log.error("查询所有评价列表失败", e);
            throw new RuntimeException("查询评价列表失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getReviewDetail(Long reviewId) {
        try {
            log.info("查询评价详情，reviewId: {}", reviewId);
            Map<String, Object> reviewDetail = reviewsMapper.selectReviewDetailById(reviewId);
            if (reviewDetail != null) {
                // 获取回复列表
                List<Map<String, Object>> replies = reviewReplyMapper.selectByReviewId(reviewId);
                reviewDetail.put("replies", replies);
                reviewDetail.put("replyCount", replies.size());
            }
            return reviewDetail;
        } catch (Exception e) {
            log.error("查询评价详情失败", e);
            throw new RuntimeException("查询评价详情失败: " + e.getMessage());
        }
    }

    @Override
    public IPage<Map<String, Object>> getRestaurantReviewsPage(Integer current, Integer size, Long restaurantId, Map<String, Object> params) {
        try {
            log.info("查询餐厅评价列表，current: {}, size: {}, restaurantId: {}", current, size, restaurantId);
            Page<Map<String, Object>> page = new Page<>(current, size);
            return reviewsMapper.selectRestaurantReviewsPage(page, restaurantId, params);
        } catch (Exception e) {
            log.error("查询餐厅评价列表失败", e);
            throw new RuntimeException("查询餐厅评价列表失败: " + e.getMessage());
        }
    }

    @Override
    public IPage<Map<String, Object>> getWindowReviewsPage(Integer current, Integer size, Long windowId, Map<String, Object> params) {
        try {
            log.info("查询窗口评价列表，current: {}, size: {}, windowId: {}", current, size, windowId);
            Page<Map<String, Object>> page = new Page<>(current, size);
            return reviewsMapper.selectWindowReviewsPage(page, windowId, params);
        } catch (Exception e) {
            log.error("查询窗口评价列表失败", e);
            throw new RuntimeException("查询窗口评价列表失败: " + e.getMessage());
        }
    }

    @Override
    public IPage<Map<String, Object>> getPendingReviewsPage(Integer current, Integer size, Map<String, Object> params) {
        try {
            log.info("查询待审核评价列表，current: {}, size: {}", current, size);
            params.put("status", "pending");
            Page<Map<String, Object>> page = new Page<>(current, size);
            return reviewsMapper.selectPendingReviewsPage(page, params);
        } catch (Exception e) {
            log.error("查询待审核评价列表失败", e);
            throw new RuntimeException("查询待审核评价列表失败: " + e.getMessage());
        }
    }

    @Override
    public IPage<Map<String, Object>> getReportedReviewsPage(Integer current, Integer size, Map<String, Object> params) {
        try {
            log.info("查询举报评价列表，current: {}, size: {}", current, size);
            params.put("isReported", true);
            Page<Map<String, Object>> page = new Page<>(current, size);
            return reviewsMapper.selectReportedReviewsPage(page, params);
        } catch (Exception e) {
            log.error("查询举报评价列表失败", e);
            throw new RuntimeException("查询举报评价列表失败: " + e.getMessage());
        }
    }

    // ==================== 评价审核功能 ====================

    @Override
    @Transactional
    public Boolean approveReview(Long reviewId, Long adminId, String comment) {
        try {
            log.info("审核通过评价，reviewId: {}, adminId: {}", reviewId, adminId);
            
            Reviews review = this.getById(reviewId);
            if (review == null) {
                log.warn("评价不存在，reviewId: {}", reviewId);
                return false;
            }

            review.setStatus("approved");
            review.setUpdatedAt(LocalDateTime.now());

            return this.updateById(review);
        } catch (Exception e) {
            log.error("审核通过评价失败", e);
            throw new RuntimeException("审核通过评价失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean rejectReview(Long reviewId, Long adminId, String reason) {
        try {
            log.info("审核拒绝评价，reviewId: {}, adminId: {}", reviewId, adminId);
            
            Reviews review = this.getById(reviewId);
            if (review == null) {
                log.warn("评价不存在，reviewId: {}", reviewId);
                return false;
            }

            review.setStatus("rejected");
            review.setUpdatedAt(LocalDateTime.now());

            return this.updateById(review);
        } catch (Exception e) {
            log.error("审核拒绝评价失败", e);
            throw new RuntimeException("审核拒绝评价失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean batchApproveReviews(List<Long> reviewIds, String action, Long adminId, String reason) {
        try {
            log.info("批量审核评价，reviewIds: {}, action: {}, adminId: {}", reviewIds, action, adminId);
            
            for (Long reviewId : reviewIds) {
                if ("approve".equals(action)) {
                    approveReview(reviewId, adminId, reason);
                } else if ("reject".equals(action)) {
                    rejectReview(reviewId, adminId, reason);
                }
            }
            return true;
        } catch (Exception e) {
            log.error("批量审核评价失败", e);
            throw new RuntimeException("批量审核评价失败: " + e.getMessage());
        }
    }

    // ==================== 评价状态管理 ====================

    @Override
    @Transactional
    public Boolean updateReviewStatus(Long reviewId, String status) {
        try {
            log.info("更新评价状态，reviewId: {}, status: {}", reviewId, status);
            Integer result = reviewsMapper.updateReviewStatus(reviewId, status, LocalDateTime.now());
            return result > 0;
        } catch (Exception e) {
            log.error("更新评价状态失败", e);
            throw new RuntimeException("更新评价状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean batchUpdateReviewStatus(List<Long> reviewIds, String status) {
        try {
            log.info("批量更新评价状态，reviewIds: {}, status: {}", reviewIds, status);
            Integer result = reviewsMapper.batchUpdateReviewStatus(reviewIds, status, LocalDateTime.now());
            return result > 0;
        } catch (Exception e) {
            log.error("批量更新评价状态失败", e);
            throw new RuntimeException("批量更新评价状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean hideReview(Long reviewId, Long adminId, String reason) {
        try {
            log.info("隐藏评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Integer result = reviewsMapper.hideReview(reviewId, LocalDateTime.now());
            return result > 0;
        } catch (Exception e) {
            log.error("隐藏评价失败", e);
            throw new RuntimeException("隐藏评价失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean restoreReview(Long reviewId, Long adminId) {
        try {
            log.info("恢复评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Integer result = reviewsMapper.restoreReview(reviewId, LocalDateTime.now());
            return result > 0;
        } catch (Exception e) {
            log.error("恢复评价失败", e);
            throw new RuntimeException("恢复评价失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean deleteReview(Long reviewId, Long adminId, String reason) {
        try {
            log.info("删除评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Integer result = reviewsMapper.deleteReview(reviewId, LocalDateTime.now());
            return result > 0;
        } catch (Exception e) {
            log.error("删除评价失败", e);
            throw new RuntimeException("删除评价失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean pinReview(Long reviewId, Long adminId) {
        try {
            log.info("置顶评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Integer result = reviewsMapper.pinReview(reviewId, true, LocalDateTime.now());
            return result > 0;
        } catch (Exception e) {
            log.error("置顶评价失败", e);
            throw new RuntimeException("置顶评价失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean unpinReview(Long reviewId, Long adminId) {
        try {
            log.info("取消置顶评价，reviewId: {}, adminId: {}", reviewId, adminId);
            Integer result = reviewsMapper.pinReview(reviewId, false, LocalDateTime.now());
            return result > 0;
        } catch (Exception e) {
            log.error("取消置顶评价失败", e);
            throw new RuntimeException("取消置顶评价失败: " + e.getMessage());
        }
    }

    // ==================== 评价回复功能 ====================

    @Override
    @Transactional
    public Boolean replyToReview(Long reviewId, Long adminId, String content) {
        try {
            log.info("管理员回复评价，reviewId: {}, adminId: {}", reviewId, adminId);
            
            ReviewReply reply = ReviewReply.createAdminReply(reviewId, adminId, content);
            boolean insertSuccess = reviewReplyMapper.insert(reply) > 0;
            
            if (insertSuccess) {
                // 更新评价回复数
                reviewsMapper.updateReplyCount(reviewId, 1);
            }
            
            return insertSuccess;
        } catch (Exception e) {
            log.error("管理员回复评价失败", e);
            throw new RuntimeException("管理员回复评价失败: " + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getReviewReplies(Long reviewId) {
        try {
            log.info("查询评价回复列表，reviewId: {}", reviewId);
            return reviewReplyMapper.selectByReviewId(reviewId);
        } catch (Exception e) {
            log.error("查询评价回复列表失败", e);
            throw new RuntimeException("查询评价回复列表失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean deleteReviewReply(Long replyId, Long adminId) {
        try {
            log.info("删除评价回复，replyId: {}, adminId: {}", replyId, adminId);
            
            ReviewReply reply = reviewReplyMapper.selectById(replyId);
            if (reply == null) {
                log.warn("回复不存在，replyId: {}", replyId);
                return false;
            }

            boolean deleteSuccess = reviewReplyMapper.softDeleteByIds(Arrays.asList(replyId), LocalDateTime.now()) > 0;
            
            if (deleteSuccess) {
                // 更新评价回复数
                reviewsMapper.updateReplyCount(reply.getReviewId(), -1);
            }
            
            return deleteSuccess;
        } catch (Exception e) {
            log.error("删除评价回复失败", e);
            throw new RuntimeException("删除评价回复失败: " + e.getMessage());
        }
    }

    // ==================== 搜索功能 ====================

    @Override
    public List<Map<String, Object>> searchReviewsByKeyword(String keyword, Integer limit) {
        try {
            log.info("搜索评价，keyword: {}, limit: {}", keyword, limit);
            return reviewsMapper.searchReviewsByKeyword(keyword, limit);
        } catch (Exception e) {
            log.error("搜索评价失败", e);
            throw new RuntimeException("搜索评价失败: " + e.getMessage());
        }
    }

    // ==================== 数据验证 ====================

    @Override
    public Boolean checkReviewExists(Long reviewId) {
        try {
            return reviewsMapper.checkReviewExists(reviewId);
        } catch (Exception e) {
            log.error("检查评价是否存在失败", e);
            return false;
        }
    }

    @Override
    public Boolean checkReviewBelongsToRestaurant(Long reviewId, Long restaurantId) {
        try {
            return reviewsMapper.checkReviewBelongsToRestaurant(reviewId, restaurantId);
        } catch (Exception e) {
            log.error("检查评价是否属于餐厅失败", e);
            return false;
        }
    }

    @Override
    public Boolean checkReviewBelongsToWindow(Long reviewId, Long windowId) {
        try {
            return reviewsMapper.checkReviewBelongsToWindow(reviewId, windowId);
        } catch (Exception e) {
            log.error("检查评价是否属于窗口失败", e);
            return false;
        }
    }

    // ==================== 数据导出功能 ====================

    @Override
    public Map<String, Object> exportReviews(Map<String, Object> params, String format) {
        try {
            log.info("导出评价数据，params: {}, format: {}", params, format);
            
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("message", "数据导出已开始");
            result.put("format", format);
            result.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            // 获取要导出的评价数据
            List<Map<String, Object>> reviewData = reviewsMapper.selectExportReviews(params);
            
            // 生成文件名
            String fileName = "reviews_export_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            
            if ("csv".equalsIgnoreCase(format)) {
                // 导出CSV格式
                String csvFilePath = generateCsvFile(reviewData, fileName);
                result.put("fileUrl", csvFilePath);
                result.put("fileName", fileName + ".csv");
            } else if ("excel".equalsIgnoreCase(format)) {
                // 导出Excel格式
                String excelFilePath = generateExcelFile(reviewData, fileName);
                result.put("fileUrl", excelFilePath);
                result.put("fileName", fileName + ".xlsx");
            } else {
                throw new IllegalArgumentException("不支持的导出格式: " + format);
            }
            
            result.put("recordCount", reviewData.size());
            
            return result;
        } catch (Exception e) {
            log.error("导出评价数据失败", e);
            throw new RuntimeException("导出评价数据失败: " + e.getMessage());
        }
    }

    /**
     * 生成CSV文件
     */
    private String generateCsvFile(List<Map<String, Object>> data, String fileName) {
        try {
            // 创建导出目录
            String exportDir = System.getProperty("java.io.tmpdir") + "/canteen_exports/";
            java.io.File dir = new java.io.File(exportDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            String filePath = exportDir + fileName + ".csv";
            
            try (FileWriter writer = new FileWriter(filePath, java.nio.charset.StandardCharsets.UTF_8)) {
                // CSV表头
                writer.write("评价ID,餐厅名称,窗口名称,用户ID,评分,评价内容,状态,创建时间\n");
                
                // 数据行
                for (Map<String, Object> row : data) {
                    String content = row.get("content") != null ? row.get("content").toString().replace("\"", "\"\"") : "";
                    writer.write(String.format("%s,%s,%s,%s,%s,\"%s\",%s,%s\n",
                        row.get("id") != null ? row.get("id") : "",
                        row.get("restaurant_name") != null ? row.get("restaurant_name") : "",
                        row.get("window_name") != null ? row.get("window_name") : "",
                        row.get("user_id") != null ? row.get("user_id") : "",
                        row.get("rating") != null ? row.get("rating") : "",
                        content,
                        row.get("status") != null ? row.get("status") : "",
                        row.get("created_at") != null ? row.get("created_at") : ""
                    ));
                }
            }
            
            log.info("CSV文件生成成功，路径: {}, 数据量: {}", filePath, data.size());
            return filePath;
        } catch (Exception e) {
            log.error("生成CSV文件失败", e);
            throw new RuntimeException("生成CSV文件失败: " + e.getMessage());
        }
    }

    /**
     * 生成Excel文件
     */
    private String generateExcelFile(List<Map<String, Object>> data, String fileName) {
        try {
            // 创建导出目录
            String exportDir = System.getProperty("java.io.tmpdir") + "/canteen_exports/";
            java.io.File dir = new java.io.File(exportDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            String filePath = exportDir + fileName + ".xlsx";
            
            // 创建工作簿和工作表
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("评价数据");
                
                // 创建标题样式
                CellStyle headerStyle = workbook.createCellStyle();
                Font headerFont = workbook.createFont();
                headerFont.setBold(true);
                headerFont.setFontHeightInPoints((short) 12);
                headerStyle.setFont(headerFont);
                headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
                headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                headerStyle.setBorderBottom(BorderStyle.THIN);
                headerStyle.setBorderTop(BorderStyle.THIN);
                headerStyle.setBorderRight(BorderStyle.THIN);
                headerStyle.setBorderLeft(BorderStyle.THIN);
                
                // 创建数据样式
                CellStyle dataStyle = workbook.createCellStyle();
                dataStyle.setBorderBottom(BorderStyle.THIN);
                dataStyle.setBorderTop(BorderStyle.THIN);
                dataStyle.setBorderRight(BorderStyle.THIN);
                dataStyle.setBorderLeft(BorderStyle.THIN);
                dataStyle.setWrapText(true);
                
                // 创建表头
                Row headerRow = sheet.createRow(0);
                String[] headers = {"评价ID", "餐厅名称", "窗口名称", "用户ID", "评分", "评价内容", "状态", "创建时间"};
                
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(headers[i]);
                    cell.setCellStyle(headerStyle);
                }
                
                // 填充数据
                int rowNum = 1;
                for (Map<String, Object> row : data) {
                    Row dataRow = sheet.createRow(rowNum++);
                    
                    // 评价ID
                    Cell cell0 = dataRow.createCell(0);
                    cell0.setCellValue(row.get("id") != null ? row.get("id").toString() : "");
                    cell0.setCellStyle(dataStyle);
                    
                    // 餐厅名称
                    Cell cell1 = dataRow.createCell(1);
                    cell1.setCellValue(row.get("restaurant_name") != null ? row.get("restaurant_name").toString() : "");
                    cell1.setCellStyle(dataStyle);
                    
                    // 窗口名称
                    Cell cell2 = dataRow.createCell(2);
                    cell2.setCellValue(row.get("window_name") != null ? row.get("window_name").toString() : "");
                    cell2.setCellStyle(dataStyle);
                    
                    // 用户ID
                    Cell cell3 = dataRow.createCell(3);
                    cell3.setCellValue(row.get("user_id") != null ? row.get("user_id").toString() : "");
                    cell3.setCellStyle(dataStyle);
                    
                    // 评分
                    Cell cell4 = dataRow.createCell(4);
                    if (row.get("rating") != null) {
                        try {
                            cell4.setCellValue(Double.parseDouble(row.get("rating").toString()));
                        } catch (NumberFormatException e) {
                            cell4.setCellValue(row.get("rating").toString());
                        }
                    }
                    cell4.setCellStyle(dataStyle);
                    
                    // 评价内容
                    Cell cell5 = dataRow.createCell(5);
                    cell5.setCellValue(row.get("content") != null ? row.get("content").toString() : "");
                    cell5.setCellStyle(dataStyle);
                    
                    // 状态
                    Cell cell6 = dataRow.createCell(6);
                    cell6.setCellValue(row.get("status") != null ? row.get("status").toString() : "");
                    cell6.setCellStyle(dataStyle);
                    
                    // 创建时间
                    Cell cell7 = dataRow.createCell(7);
                    cell7.setCellValue(row.get("created_at") != null ? row.get("created_at").toString() : "");
                    cell7.setCellStyle(dataStyle);
                }
                
                // 自动调整列宽
                for (int i = 0; i < headers.length; i++) {
                    sheet.autoSizeColumn(i);
                    // 设置最小列宽
                    if (sheet.getColumnWidth(i) < 2000) {
                        sheet.setColumnWidth(i, 2000);
                    }
                    // 设置最大列宽
                    if (sheet.getColumnWidth(i) > 15000) {
                        sheet.setColumnWidth(i, 15000);
                    }
                }
                
                // 冻结首行
                sheet.createFreezePane(0, 1);
                
                // 保存文件
                try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
                    workbook.write(outputStream);
                }
            }
            
            log.info("Excel文件生成成功，路径: {}, 数据量: {}", filePath, data.size());
            return filePath;
        } catch (Exception e) {
            log.error("生成Excel文件失败", e);
            throw new RuntimeException("生成Excel文件失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> generateReviewReport(Map<String, Object> params) {
        try {
            log.info("生成评价报告，params: {}", params);
            
            Map<String, Object> report = new HashMap<>();
            
            // 基础统计
            Map<String, Object> stats = reviewsMapper.selectPlatformReviewStats(params);
            report.put("statistics", stats);
            
            // 趋势分析
            List<Map<String, Object>> trends = reviewsMapper.selectReviewTrends(params);
            report.put("trends", trends);
            
            // 评分分布
            List<Map<String, Object>> distribution = reviewsMapper.selectRatingDistribution(params);
            report.put("ratingDistribution", distribution);
            
            // 热门标签
            List<Map<String, Object>> tags = reviewsMapper.selectPopularTags(params);
            report.put("popularTags", tags);
            
            // 餐厅排名
            List<Map<String, Object>> ranking = reviewsMapper.selectRestaurantRanking(params);
            report.put("restaurantRanking", ranking);
            
            report.put("generateTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            return report;
        } catch (Exception e) {
            log.error("生成评价报告失败", e);
            throw new RuntimeException("生成评价报告失败: " + e.getMessage());
        }
    }

    // ==================== 基础数据获取 ====================

    @Override
    public List<Map<String, Object>> getRestaurantList() {
        try {
            log.info("获取餐厅列表");
            
            // 使用Mapper查询餐厅列表，而不是通过Reviews实体
            return reviewsMapper.selectDistinctRestaurants();
        } catch (Exception e) {
            log.error("获取餐厅列表失败", e);
            // 如果Mapper方法不存在，返回空列表作为备选方案
            log.warn("使用备选方案：返回空餐厅列表");
            return new ArrayList<>();
        }
    }

    @Override
    public List<Map<String, Object>> getWindowList(Long restaurantId) {
        try {
            log.info("获取窗口列表，restaurantId: {}", restaurantId);
            
            // 使用Mapper查询窗口列表，而不是通过Reviews实体
            return reviewsMapper.selectDistinctWindows(restaurantId);
        } catch (Exception e) {
            log.error("获取窗口列表失败", e);
            // 如果Mapper方法不存在，返回空列表作为备选方案
            log.warn("使用备选方案：返回空窗口列表");
            return new ArrayList<>();
        }
    }

    @Override
    public List<Map<String, Object>> getReplyHistory(Long reviewId) {
        try {
            log.info("获取回复历史，reviewId: {}", reviewId);
            return reviewReplyMapper.selectByReviewId(reviewId);
        } catch (Exception e) {
            log.error("获取回复历史失败", e);
            throw new RuntimeException("获取回复历史失败: " + e.getMessage());
        }
    }
} 