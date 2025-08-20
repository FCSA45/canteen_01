package com.example.demo01.controller;

import com.example.demo01.dto.DishDTO;
import com.example.demo01.service.DishesService;
import com.example.demo01.constant.ImagePathConstants;
import com.example.demo01.util.ExcelUtil;
import com.example.demo01.util.MinioImageUploadUtil;
import com.minio.service.FileStorageService;
import com.minio.vo.FileUploadResult;
import com.result.Result;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 菜品管理控制器
 */
@RestController
@RequestMapping("/admin/dishes")
public class DishesController {

    private static final Logger log = LoggerFactory.getLogger(DishesController.class);

    @Autowired
    private DishesService dishesService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private MinioImageUploadUtil imageUploadUtil;

    @Autowired
    private ExcelUtil excelUtil;

    /**
     * 获取菜品列表
     * @param params 查询条件
     * @return 菜品列表
     */
    @GetMapping("/list")
    public Result<?> getList(@RequestParam Map<String, Object> params) {
        return dishesService.getList(params);
    }

    /**
     * 根据窗口ID获取菜品列表
     * @param windowId 窗口ID
     * @return 菜品列表
     */
    @GetMapping("/getByWindow")
    public Result<?> getByWindow(@RequestParam Long windowId) {
        return dishesService.getByWindow(windowId);
    }

    /**
     * 上传菜品图片
     * @param file 图片文件
     * @param dishName 菜品名称（可选，用于指定文件名）
     * @return 上传结果
     */
    @PostMapping("/upload-image")
    public Result<Map<String, Object>> uploadDishImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "dishName", required = false) String dishName) {
        try {
            // 验证图片文件
            imageUploadUtil.validateImageFile(file);
            
            // 生成唯一文件名
            String fileName;
            if (dishName != null && !dishName.trim().isEmpty()) {
                // 如果提供了菜品名称，使用菜品名称作为前缀
                fileName = imageUploadUtil.generateUniqueFileName(file.getOriginalFilename(), 
                    dishName.replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5]", "_"));
            } else {
                // 否则使用默认前缀
                fileName = imageUploadUtil.generateUniqueFileName(file.getOriginalFilename(), "dish");
            }
            
            // 上传到MinIO的菜品图片目录
            FileUploadResult result = fileStorageService.uploadFile(file, ImagePathConstants.DISH_IMAGES, fileName);
            
            // 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("url", result.getFileUrl());
            data.put("fileName", result.getFileName());
            data.put("originalName", result.getOriginalName());
            data.put("fileSize", result.getFileSize());
            data.put("objectName", result.getObjectName());
            
            return Result.success(data, "菜品图片上传成功");
        } catch (Exception e) {
            return Result.error("菜品图片上传失败：" + e.getMessage());
        }
    }

    /**
     * 删除菜品图片
     * @param imageUrl 图片URL
     * @return 删除结果
     */
    @DeleteMapping("/delete-image")
    public Result<?> deleteDishImage(@RequestParam String imageUrl) {
        try {
            // 从URL中提取object name
            String objectName = imageUploadUtil.extractObjectNameFromUrl(imageUrl);
            if (objectName == null) {
                return Result.error("无效的图片URL");
            }
            
            // 删除文件
            boolean success = fileStorageService.deleteFile(objectName);
            if (success) {
                return Result.success(null, "菜品图片删除成功");
            } else {
                return Result.error("菜品图片删除失败");
            }
        } catch (Exception e) {
            return Result.error("菜品图片删除失败：" + e.getMessage());
        }
    }

    /**
     * 添加菜品
     * @param dishDTO 菜品数据
     * @return 添加结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody DishDTO dishDTO) {
        return dishesService.add(dishDTO);
    }

    /**
     * 更新菜品
     * @param id 菜品ID
     * @param dishDTO 菜品数据
     * @return 更新结果
     */
    @PutMapping("/update/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody DishDTO dishDTO) {
        dishDTO.setId(id);
        return dishesService.update(dishDTO);
    }

    /**
     * 删除菜品
     * @param id 菜品ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        return dishesService.delete(id);
    }

    /**
     * 批量删除菜品
     * @param data 包含ids的数据
     * @return 删除结果
     */
    @DeleteMapping("/batchDelete")
    public Result<?> batchDelete(@RequestBody Map<String, List<Long>> data) {
        List<Long> ids = data.get("ids");
        return dishesService.batchDelete(ids);
    }

    /**
     * 批量更新菜品状态
     * @param data 包含ids和status的数据
     * @return 更新结果
     */
    @PostMapping("/batchUpdateStatus")
    public Result<?> batchUpdateStatus(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) data.get("ids");
        Integer status = (Integer) data.get("status");
        return dishesService.batchUpdateStatus(ids, status);
    }

    /**
     * 批量更新菜品价格
     * @param data 包含ids、adjustType和adjustValue的数据
     * @return 更新结果
     */
    @PostMapping("/batchUpdatePrice")
    public Result<?> batchUpdatePrice(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) data.get("ids");
        String adjustType = (String) data.get("adjustType");
        Double adjustValue = ((Number) data.get("adjustValue")).doubleValue();
        return dishesService.batchUpdatePrice(ids, adjustType, adjustValue);
    }

    /**
     * 获取菜品分类
     * @return 分类列表
     */
    @GetMapping("/categories")
    public Result<?> getCategories() {
        return dishesService.getCategories();
    }

    /**
     * 更新菜品状态
     * @param id 菜品ID
     * @param data 包含status的数据
     * @return 更新结果
     */
    @PutMapping("/{id}/status")
    public Result<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        Object statusObj = data.get("status");
        Integer status;
        
        // 处理前端发送的字符串或整数状态值
        if (statusObj instanceof String) {
            status = Integer.valueOf((String) statusObj);
        } else if (statusObj instanceof Integer) {
            status = (Integer) statusObj;
        } else if (statusObj instanceof Number) {
            status = ((Number) statusObj).intValue();
        } else {
            status = 0; // 默认值
        }
        
        return dishesService.updateStatus(id, status);
    }

    /**
     * 更新菜品排序
     * @param id 菜品ID
     * @param data 包含sort的数据
     * @return 更新结果
     */
    @PutMapping("/{id}/sort")
    public Result<?> updateSort(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        Integer sort = (Integer) data.get("sort");
        return dishesService.updateSort(id, sort);
    }

    /**
     * 获取菜品统计数据
     * @param params 查询条件
     * @return 统计数据
     */
    @GetMapping("/statistics")
    public Result<?> getStatistics(@RequestParam Map<String, Object> params) {
        return dishesService.getStatistics(params);
    }

    /**
     * 导出菜品数据
     * @param params 查询条件
     * @return 导出结果
     */
    @GetMapping("/export")
    public Result<?> export(@RequestParam Map<String, Object> params) {
        return dishesService.export(params);
    }

    /**
     * 导入菜品数据（JSON格式）
     * @param dishList 菜品数据列表
     * @return 导入结果
     */
    @PostMapping("/import")
    public Result<?> importDishes(@RequestBody List<DishDTO> dishList) {
        return dishesService.importDishes(dishList);
    }

    /**
     * 导入菜品数据（Excel文件）
     * @param file Excel文件
     * @return 导入结果
     */
    @PostMapping("/import/excel")
    public Result<?> importDishesFromExcel(@RequestParam("file") MultipartFile file) {
        return dishesService.importDishesFromExcel(file);
    }

    /**
     * 批量分配菜品到窗口
     * @param data 包含ids和windowId的数据
     * @return 分配结果
     */
    @PostMapping("/batchAssign")
    public Result<?> batchAssignToWindow(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) data.get("ids");
        Long windowId = ((Number) data.get("windowId")).longValue();
        return dishesService.batchAssignToWindow(ids, windowId);
    }

    /**
     * 下载Excel导入模板
     * @param response HTTP响应
     */
    @GetMapping("/template/excel")
    public void downloadExcelTemplate(HttpServletResponse response) {
        try {
            log.info("开始生成Excel模板下载");
            
            // 创建Excel模板
            Workbook workbook = excelUtil.createExcelTemplate();
            log.info("Excel模板创建成功");
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=dish_template.xlsx");
            
            // 添加CORS头 - 使用具体域名而不是通配符
            response.setHeader("Access-Control-Allow-Origin", "http://localhost:5173");
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition, Content-Type, Content-Length");
            
            log.info("开始写入Excel文件到响应流");
            
            // 写入响应流
            workbook.write(response.getOutputStream());
            response.getOutputStream().flush();
            
            // 关闭工作簿
            workbook.close();
            
            log.info("Excel模板下载完成");
            
        } catch (Exception e) {
            log.error("Excel模板下载失败", e);
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\":\"模板下载失败：" + e.getMessage() + "\"}");
            } catch (IOException ex) {
                log.error("写入错误响应失败", ex);
            }
        }
    }
} 