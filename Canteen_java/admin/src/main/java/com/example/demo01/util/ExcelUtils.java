package com.example.demo01.util;

import com.example.demo01.pojo.Materials;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel 工具类，用于导入导出库存数据
 */
@Component
@Slf4j
public class ExcelUtils {
    
    /**
     * 从Excel文件解析物料数据
     *
     * @param inputStream Excel文件输入流
     * @return 物料列表
     * @throws IOException 如果解析失败
     */
    public List<Materials> parseExcelToMaterials(InputStream inputStream) throws IOException {
        List<Materials> materialsList = new ArrayList<>();
        
        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            
            // 跳过表头行
            int firstRowNum = sheet.getFirstRowNum() + 1;
            int lastRowNum = sheet.getLastRowNum();
            
            for (int i = firstRowNum; i <= lastRowNum; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                // 检查行是否为空
                if (isEmptyRow(row)) continue;
                
                Materials material = new Materials();
                
                // 解析每列数据
                // 注意：这里我们需要确保Excel模板的列顺序与我们的解析顺序一致
                try {
                    // 物料名称（必需）
                    Cell nameCell = row.getCell(0);
                    if (nameCell == null || nameCell.getCellType() == CellType.BLANK) {
                        continue; // 跳过没有名称的行
                    }
                    material.setName(getStringCellValue(nameCell));
                    
                    // 物料编码
                    Cell codeCell = row.getCell(1);
                    if (codeCell != null && codeCell.getCellType() != CellType.BLANK) {
                        material.setCode(getStringCellValue(codeCell));
                    }
                    
                    // 物料分类（必需）
                    Cell categoryCell = row.getCell(2);
                    if (categoryCell == null || categoryCell.getCellType() == CellType.BLANK) {
                        continue; // 跳过没有分类的行
                    }
                    material.setCategory(getStringCellValue(categoryCell));
                    
                    // 当前库存（必需）
                    Cell stockCell = row.getCell(3);
                    if (stockCell == null) {
                        continue; // 跳过没有库存数量的行
                    }
                    material.setCurrentStock(getNumericCellValue(stockCell));
                    
                    // 单位（必需）
                    Cell unitCell = row.getCell(4);
                    if (unitCell == null || unitCell.getCellType() == CellType.BLANK) {
                        continue; // 跳过没有单位的行
                    }
                    material.setUnit(getStringCellValue(unitCell));
                    
                    // 最小库存（必需）
                    Cell minStockCell = row.getCell(5);
                    if (minStockCell == null) {
                        continue; // 跳过没有最小库存的行
                    }
                    material.setMinStock(getNumericCellValue(minStockCell));
                    
                    // 最大库存
                    Cell maxStockCell = row.getCell(6);
                    if (maxStockCell != null) {
                        material.setMaxStock(getNumericCellValue(maxStockCell));
                    }
                    
                    // 单价
                    Cell unitPriceCell = row.getCell(7);
                    if (unitPriceCell != null) {
                        material.setUnitPrice(getNumericCellValue(unitPriceCell));
                    }
                    
                    // 供应商
                    Cell supplierCell = row.getCell(8);
                    if (supplierCell != null && supplierCell.getCellType() != CellType.BLANK) {
                        material.setSupplier(getStringCellValue(supplierCell));
                    }
                    
                    // 供应商联系方式
                    Cell supplierContactCell = row.getCell(9);
                    if (supplierContactCell != null && supplierContactCell.getCellType() != CellType.BLANK) {
                        material.setSupplierContact(getStringCellValue(supplierContactCell));
                    }
                    
                    // 保质期(天)
                    Cell shelfLifeCell = row.getCell(10);
                    if (shelfLifeCell != null) {
                        material.setShelfLife((int) getNumericCellValue(shelfLifeCell).doubleValue());
                    }
                    
                    // 储存条件
                    Cell storageConditionsCell = row.getCell(11);
                    if (storageConditionsCell != null && storageConditionsCell.getCellType() != CellType.BLANK) {
                        material.setStorageConditions(getStringCellValue(storageConditionsCell));
                    }
                    
                    // 状态
                    Cell statusCell = row.getCell(12);
                    if (statusCell != null && statusCell.getCellType() != CellType.BLANK) {
                        material.setStatus(getStringCellValue(statusCell));
                    } else {
                        material.setStatus("active"); // 默认为活跃状态
                    }
                    
                    materialsList.add(material);
                } catch (Exception e) {
                    log.error("解析第{}行数据失败: {}", i + 1, e.getMessage());
                    // 继续处理下一行
                }
            }
        }
        
        return materialsList;
    }
    
    /**
     * 检查行是否为空
     */
    private boolean isEmptyRow(Row row) {
        if (row == null) return true;
        
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 获取单元格的字符串值
     */
    private String getStringCellValue(Cell cell) {
        if (cell == null) return "";
        
        String value;
        switch (cell.getCellType()) {
            case STRING:
                value = cell.getStringCellValue();
                break;
            case NUMERIC:
                // 处理数字格式的单元格
                if (DateUtil.isCellDateFormatted(cell)) {
                    value = cell.getLocalDateTimeCellValue().toString();
                } else {
                    value = String.valueOf(cell.getNumericCellValue());
                }
                break;
            case BOOLEAN:
                value = String.valueOf(cell.getBooleanCellValue());
                break;
            case FORMULA:
                try {
                    value = cell.getStringCellValue();
                } catch (Exception e) {
                    try {
                        value = String.valueOf(cell.getNumericCellValue());
                    } catch (Exception ex) {
                        value = cell.getCellFormula();
                    }
                }
                break;
            default:
                value = "";
        }
        
        return value.trim();
    }
    
    /**
     * 获取单元格的数值
     */
    private Double getNumericCellValue(Cell cell) {
        if (cell == null) return 0.0;
        
        Double value;
        switch (cell.getCellType()) {
            case NUMERIC:
                value = cell.getNumericCellValue();
                break;
            case STRING:
                try {
                    value = Double.parseDouble(cell.getStringCellValue().trim());
                } catch (NumberFormatException e) {
                    value = 0.0;
                }
                break;
            case FORMULA:
                try {
                    value = cell.getNumericCellValue();
                } catch (Exception e) {
                    value = 0.0;
                }
                break;
            default:
                value = 0.0;
        }
        
        return value;
    }
    
    /**
     * 创建导出用的物料数据模板
     *
     * @return Excel工作簿
     */
    public Workbook createMaterialTemplate() {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("物料数据模板");
        
        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        
        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {
            "物料名称*", "物料编码", "物料分类*", "当前库存*", "单位*", "最小库存*", 
            "最大库存", "单价", "供应商", "供应商联系方式", "保质期(天)", "储存条件", "状态"
        };
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 15 * 256); // 设置列宽
        }
        
        // 创建示例数据行
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("大米");
        exampleRow.createCell(1).setCellValue("DM001");
        exampleRow.createCell(2).setCellValue("staple");
        exampleRow.createCell(3).setCellValue(100);
        exampleRow.createCell(4).setCellValue("斤");
        exampleRow.createCell(5).setCellValue(50);
        exampleRow.createCell(6).setCellValue(200);
        exampleRow.createCell(7).setCellValue(5.5);
        exampleRow.createCell(8).setCellValue("示例供应商");
        exampleRow.createCell(9).setCellValue("13800138000");
        exampleRow.createCell(10).setCellValue(180);
        exampleRow.createCell(11).setCellValue("常温干燥");
        exampleRow.createCell(12).setCellValue("active");
        
        return workbook;
    }
} 