package com.example.demo01.util;

import com.example.demo01.dto.DishDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel文件处理工具类
 */
@Slf4j
@Component
public class ExcelUtil {
    
    /**
     * 解析Excel文件为菜品数据列表
     * @param file Excel文件
     * @return 菜品数据列表
     */
    public List<DishDTO> parseExcelToDishList(MultipartFile file) throws Exception {
        List<DishDTO> dishList = new ArrayList<>();
        
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0); // 读取第一个工作表
            
            // 跳过标题行，从第二行开始读取数据
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                DishDTO dish = new DishDTO();
                
                try {
                    // 读取各列数据 (根据Excel模板列顺序)
                    // A列: 菜品名称
                    String name = getCellValueAsString(row.getCell(0));
                    if (name == null || name.trim().isEmpty()) {
                        log.warn("第{}行菜品名称为空，跳过", i + 1);
                        continue;
                    }
                    dish.setName(name.trim());
                    
                    // B列: 菜品类别
                    String category = getCellValueAsString(row.getCell(1));
                    dish.setCategory(category != null ? category.trim() : "主食");
                    
                    // C列: 价格
                    Double price = getCellValueAsDouble(row.getCell(2));
                    dish.setPrice(price != null ? BigDecimal.valueOf(price) : BigDecimal.ZERO);
                    
                    // D列: 描述
                    String description = getCellValueAsString(row.getCell(3));
                    dish.setDescription(description != null ? description.trim() : "");
                    
                    // E列: 图片URL
                    String imageUrl = getCellValueAsString(row.getCell(4));
                    dish.setImageUrl(imageUrl != null ? imageUrl.trim() : "");
                    
                    // F列: 状态 (上架/下架)
                    String status = getCellValueAsString(row.getCell(5));
                    if ("上架".equals(status) || "1".equals(status) || "available".equals(status)) {
                        dish.setStatus("1");
                    } else {
                        dish.setStatus("0");
                    }
                    
                    // G列: 单位
                    String unit = getCellValueAsString(row.getCell(6));
                    dish.setUnit(unit != null ? unit.trim() : "份");
                    
                    // H列: 库存
                    Double stock = getCellValueAsDouble(row.getCell(7));
                    dish.setStock(stock != null ? stock.intValue() : 100);
                    
                    // I列: 预警库存
                    Double warningStock = getCellValueAsDouble(row.getCell(8));
                    dish.setWarningStock(warningStock != null ? warningStock.intValue() : 10);
                    
                    // 设置默认值
                    dish.setRestaurantId(1L);
                    dish.setWindowId(1L);
                    
                    dishList.add(dish);
                    log.debug("成功解析第{}行菜品: {}", i + 1, dish.getName());
                    
                } catch (Exception e) {
                    log.error("解析第{}行数据时出错: {}", i + 1, e.getMessage());
                    // 继续处理下一行，不中断整个导入过程
                }
            }
        }
        
        log.info("Excel解析完成，共解析出{}个菜品", dishList.size());
        return dishList;
    }
    
    /**
     * 将单元格值转换为字符串
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    // 避免科学计数法显示
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == (long) numericValue) {
                        return String.valueOf((long) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return null;
            default:
                return null;
        }
    }
    
    /**
     * 将单元格值转换为数字
     */
    private Double getCellValueAsDouble(Cell cell) {
        if (cell == null) return null;
        
        switch (cell.getCellType()) {
            case NUMERIC:
                return cell.getNumericCellValue();
            case STRING:
                try {
                    return Double.parseDouble(cell.getStringCellValue());
                } catch (NumberFormatException e) {
                    return null;
                }
            case FORMULA:
                try {
                    return cell.getNumericCellValue();
                } catch (IllegalStateException e) {
                    return null;
                }
            default:
                return null;
        }
    }
    
    /**
     * 生成Excel模板的标题行
     */
    public String[] getExcelHeaders() {
        return new String[]{
            "菜品名称*", "菜品类别", "价格*", "描述", "图片URL", 
            "状态", "单位", "库存", "预警库存"
        };
    }
    
    /**
     * 创建Excel导入模板
     */
    public Workbook createExcelTemplate() {
        log.info("开始创建Excel模板...");
        
        try {
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            log.info("创建工作簿成功");
            
            // 创建工作表
            Sheet sheet = workbook.createSheet("菜品数据");
            log.info("创建工作表成功");
            
            // 1. 创建表头行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "菜品名称*", "菜品类别", "价格*", "描述", "图片URL", 
                "状态", "单位", "库存", "预警库存"
            };
            
            // 设置表头
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                log.debug("设置表头列 {}: {}", i, headers[i]);
            }
            log.info("表头设置完成");
            
            // 2. 添加示例数据
            String[][] examples = {
                {"宫保鸡丁", "大荤", "12.5", "经典川菜", "", "上架", "份", "100", "10"},
                {"蛋炒饭", "主食", "8.0", "香喷喷蛋炒饭", "", "上架", "份", "150", "15"},
                {"青椒土豆丝", "素菜", "6.5", "清爽家常菜", "", "上架", "份", "80", "8"}
            };
            
            for (int rowNum = 0; rowNum < examples.length; rowNum++) {
                Row row = sheet.createRow(rowNum + 1);
                String[] rowData = examples[rowNum];
                
                for (int colNum = 0; colNum < rowData.length; colNum++) {
                    Cell cell = row.createCell(colNum);
                    String value = rowData[colNum];
                    
                    // 对于数字列，尝试设置为数字类型
                    if (colNum == 2 || colNum == 7 || colNum == 8) { // 价格、库存、预警库存
                        try {
                            if (value != null && !value.isEmpty()) {
                                double numValue = Double.parseDouble(value);
                                cell.setCellValue(numValue);
                            } else {
                                cell.setCellValue("");
                            }
                        } catch (NumberFormatException e) {
                            cell.setCellValue(value);
                        }
                    } else {
                        cell.setCellValue(value);
                    }
                }
                log.debug("添加示例数据行 {}", rowNum + 1);
            }
            log.info("示例数据添加完成");
            
            // 3. 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                // 设置最小宽度
                if (sheet.getColumnWidth(i) < 2000) {
                    sheet.setColumnWidth(i, 2000);
                }
                // 设置最大宽度
                if (sheet.getColumnWidth(i) > 10000) {
                    sheet.setColumnWidth(i, 10000);
                }
            }
            log.info("列宽调整完成");
            
            // 4. 创建说明页
            try {
                Sheet instructionSheet = workbook.createSheet("使用说明");
                Row row0 = instructionSheet.createRow(0);
                Cell cell0 = row0.createCell(0);
                cell0.setCellValue("菜品导入模板使用说明");
                
                Row row1 = instructionSheet.createRow(2);
                Cell cell1 = row1.createCell(0);
                cell1.setCellValue("必填字段：菜品名称、价格");
                
                Row row2 = instructionSheet.createRow(3);
                Cell cell2 = row2.createCell(0);
                cell2.setCellValue("状态字段：上架 或 下架");
                
                instructionSheet.autoSizeColumn(0);
                log.info("说明页创建完成");
            } catch (Exception e) {
                log.warn("创建说明页失败: {}", e.getMessage());
            }
            
            log.info("Excel模板创建完全成功，包含{}行示例数据", examples.length);
            return workbook;
            
        } catch (Exception e) {
            log.error("创建Excel模板时发生异常", e);
            throw new RuntimeException("Excel模板创建失败: " + e.getMessage(), e);
        }
    }
    

} 