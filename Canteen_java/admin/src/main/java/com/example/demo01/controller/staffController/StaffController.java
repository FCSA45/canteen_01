package com.example.demo01.controller.staffController;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.entity.canteen.Restaurants;
import com.example.demo01.dto.StaffQueryDTO;
import com.example.demo01.dto.StaffCreateDTO;
import com.example.demo01.dto.StaffUpdateDTO;

import com.example.demo01.service.RestaurantsService;
import com.example.demo01.service.StaffService;
import com.example.demo01.service.WindowsService;
import com.entity.user.WindowStaffUsers;
import com.entity.canteen.Windows;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 员工管理控制器 (使用Swagger 3注解)
 * 
 * @author Admin
 * @since 2024-12-19
 */
@Tag(name = "员工管理", description = "员工管理相关接口，包括CRUD操作、状态管理、排班管理等功能")
@RestController
@RequestMapping("/admin/staff")
@Validated
public class StaffController {

    private static final Logger logger = LoggerFactory.getLogger(StaffController.class);

    @Autowired
    private StaffService staffService;
    
    @Autowired
    private WindowsService windowsService;

    @Autowired
    private RestaurantsService restaurantService;

    /**
     * 分页查询员工列表
     * 
     * @param queryDTO 查询条件
     * @return 员工分页数据
     */
    @Operation(summary = "分页查询员工列表", description = "根据条件分页查询员工信息，支持关键词搜索、状态筛选等")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "400", description = "参数错误"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @GetMapping("/list")
    public Result<IPage<Map<String, Object>>> getStaffList(@Valid @ModelAttribute StaffQueryDTO queryDTO) {
        try {
            // 添加调试日志
            logger.info("=== 后端接收到的查询参数 ===");
            logger.info("页码: " + queryDTO.getPage());
            logger.info("每页大小: " + queryDTO.getLimit());
            logger.info("关键词: " + queryDTO.getKeyword());
            logger.info("邮箱: " + queryDTO.getEmail());
            logger.info("性别: " + queryDTO.getGender());
            logger.info("餐厅ID: " + queryDTO.getRestaurantId());
            logger.info("窗口ID: " + queryDTO.getWindowId());
            logger.info("状态: " + queryDTO.getStatus());
            logger.info("================================");
            
            IPage<Map<String, Object>> staffPage = staffService.getStaffPageWithDetailsManual(queryDTO);
            return Result.success(staffPage);
        } catch (Exception e) {
            return Result.error("获取员工列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取员工详情
     * 
     * @param id 员工ID
     * @return 员工详情
     */
    @Operation(summary = "获取员工详情", description = "根据员工ID获取详细信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "获取成功"),
        @ApiResponse(responseCode = "404", description = "员工不存在"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @GetMapping("/{id}")
    public Result<WindowStaffUsers> getStaffDetail(
        @Parameter(description = "员工ID", required = true, example = "1") 
        @PathVariable("id") @NotNull Long id) {
        try {
            WindowStaffUsers staff = staffService.getStaffDetail(id);
            if (staff == null) {
                return Result.error("员工不存在");
            }
            return Result.success(staff);
        } catch (Exception e) {
            return Result.error("获取员工详情失败: " + e.getMessage());
        }
    }

    /**
     * 新增员工
     * 
     * @param createDTO 员工创建数据
     * @return 创建结果
     */
    @Operation(summary = "新增员工", description = "创建新员工，需要提供基本信息如姓名、工号、手机号等")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "创建成功"),
        @ApiResponse(responseCode = "400", description = "参数错误或用户名/工号已存在"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @PostMapping
    public Result<WindowStaffUsers> createStaff(@Valid @RequestBody StaffCreateDTO createDTO) {
        try {
            WindowStaffUsers staff = staffService.createStaff(createDTO);
            return Result.success(staff);
        } catch (Exception e) {
            return Result.error("创建员工失败: " + e.getMessage());
        }
    }

    /**
     * 更新员工信息
     * 
     * @param id 员工ID
     * @param updateDTO 员工更新数据
     * @return 更新结果
     */
    @Operation(summary = "更新员工信息", description = "根据员工ID更新员工基本信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "更新成功"),
        @ApiResponse(responseCode = "400", description = "参数错误"),
        @ApiResponse(responseCode = "404", description = "员工不存在"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @PutMapping("/{id}")
    public Result<WindowStaffUsers> updateStaff(
        @Parameter(description = "员工ID", required = true, example = "1") 
        @PathVariable("id") @NotNull Long id, 
        @Valid @RequestBody StaffUpdateDTO updateDTO) {
        try {
            WindowStaffUsers staff = staffService.updateStaff(id, updateDTO);
            return Result.success(staff);
        } catch (Exception e) {
            return Result.error("更新员工失败: " + e.getMessage());
        }
    }

    /**
     * 删除员工（软删除）
     * 
     * @param id 员工ID
     * @return 删除结果
     */
    @Operation(summary = "删除员工", description = "软删除员工，将员工状态设置为禁用")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "删除成功"),
        @ApiResponse(responseCode = "404", description = "员工不存在"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @DeleteMapping("/{id}")
    public Result<String> deleteStaff(
        @Parameter(description = "员工ID", required = true, example = "1") 
        @PathVariable("id") @NotNull Long id) {
        try {
            boolean success = staffService.deleteStaff(id);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error("删除员工失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除员工
     * 
     * @param ids 员工ID列表
     * @return 删除结果
     */
    @Operation(summary = "批量删除员工", description = "批量软删除多个员工")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "批量删除成功"),
        @ApiResponse(responseCode = "400", description = "参数错误"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @DeleteMapping("/batch")
    public Result<String> batchDeleteStaff(@RequestBody List<Long> ids) {
        try {
            int deletedCount = staffService.batchDeleteStaff(ids);
            return Result.success("成功删除 " + deletedCount + " 个员工");
        } catch (Exception e) {
            return Result.error("批量删除失败: " + e.getMessage());
        }
    }

    /**
     * 更新员工状态
     * 
     * @param id 员工ID
     * @param statusMap 状态Map，包含status字段
     * @return 更新结果
     */
    @Operation(summary = "更新员工状态", description = "启用或禁用员工账户")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "状态更新成功"),
        @ApiResponse(responseCode = "400", description = "状态参数错误"),
        @ApiResponse(responseCode = "404", description = "员工不存在"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @PutMapping("/{id}/status")
    public Result<String> updateStaffStatus(
        @Parameter(description = "员工ID", required = true, example = "1") 
        @PathVariable("id") @NotNull Long id, 
        @RequestBody Map<String, Integer> statusMap) {
        try {
            Integer status = statusMap.get("status");
            if (status == null || (status != 0 && status != 1)) {
                return Result.error("状态参数错误，status应为0（禁用）或1（启用）");
            }
            
            boolean success = staffService.updateStaffStatus(id, status);
            if (success) {
                return Result.success(status == 1 ? "员工已启用" : "员工已禁用");
            } else {
                return Result.error("状态更新失败");
            }
        } catch (Exception e) {
            return Result.error("更新状态失败: " + e.getMessage());
        }
    }

    /**
     * 重置员工密码
     * 
     * @param id 员工ID
     * @return 重置结果
     */
    @Operation(summary = "重置员工密码", description = "将员工密码重置为默认密码")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "密码重置成功"),
        @ApiResponse(responseCode = "404", description = "员工不存在"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @PutMapping("/{id}/reset-password")
    public Result<String> resetPassword(
        @Parameter(description = "员工ID", required = true, example = "1") 
        @PathVariable("id") @NotNull Long id) {
        try {
            String newPassword = staffService.resetPassword(id);
            return Result.success("密码重置成功，新密码为: " + newPassword);
        } catch (Exception e) {
            return Result.error("重置密码失败: " + e.getMessage());
        }
    }

    /**
     * 获取员工角色列表
     * 
     * @return 角色列表
     */
    @Operation(summary = "获取员工角色列表", description = "获取系统中所有可分配的员工角色")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "获取成功"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @GetMapping("/roles")
    public Result<List<Map<String, Object>>> getStaffRoles() {
        try {
            List<Map<String, Object>> roles = staffService.getStaffRoles();
            return Result.success(roles);
        } catch (Exception e) {
            return Result.error("获取角色列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取部门列表
     * 
     * @return 部门列表
     */
    @Operation(summary = "获取部门列表", description = "获取系统中所有部门信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "获取成功"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @GetMapping("/departments")
    public Result<List<Map<String, Object>>> getStaffDepartments() {
        try {
            List<Map<String, Object>> departments = staffService.getStaffDepartments();
            return Result.success(departments);
        } catch (Exception e) {
            return Result.error("获取部门列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取餐厅列表（用于员工分配）
     * 
     * @return 餐厅列表
     */
    @Operation(summary = "获取餐厅列表", description = "获取餐厅列表用于员工分配")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "获取成功"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @GetMapping("/restaurants")
    public Result<List<Restaurants>> getRestaurants() {
        try {
            List<Restaurants> restaurants = restaurantService.getActiveRestaurants();
            return Result.success(restaurants);
        } catch (Exception e) {
            return Result.error("获取餐厅列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取窗口列表（用于员工分配）
     * 
     * @param restaurantId 餐厅ID（可选）
     * @return 窗口列表
     */
    @Operation(summary = "获取窗口列表", description = "获取窗口列表用于员工分配，可按餐厅筛选")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "获取成功"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @GetMapping("/windows")
    public Result<List<Windows>> getWindows(
        @Parameter(description = "餐厅ID，可选", example = "1") 
        @RequestParam(value = "restaurantId", required = false) Long restaurantId) {
        try {
            List<Windows> windows;
            if (restaurantId != null) {
                windows = windowsService.getActiveWindows(restaurantId);
            } else {
                windows = windowsService.list();
            }
            return Result.success(windows);
        } catch (Exception e) {
            return Result.error("获取窗口列表失败: " + e.getMessage());
        }
    }



    /**
     * 导出员工数据
     * 
     * @param queryDTO 查询条件
     * @param response HTTP响应
     */
    @Operation(summary = "导出员工数据", description = "根据查询条件导出员工数据到Excel文件")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "导出成功"),
        @ApiResponse(responseCode = "500", description = "导出失败")
    })
    @GetMapping("/export")
    public void exportStaff(@Valid @ModelAttribute StaffQueryDTO queryDTO, HttpServletResponse response) {
        try {
            staffService.exportStaff(queryDTO, response);
        } catch (Exception e) {
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    /**
     * 下载导入模板
     * 
     * @param response HTTP响应
     */
    @Operation(summary = "下载导入模板", description = "下载员工批量导入的Excel模板文件")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "下载成功"),
        @ApiResponse(responseCode = "500", description = "下载失败")
    })
    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) {
        try {
            staffService.downloadTemplate(response);
        } catch (Exception e) {
            throw new RuntimeException("下载模板失败: " + e.getMessage());
        }
    }

    /**
     * 批量导入员工
     * 
     * @param file Excel文件
     * @return 导入结果
     */
    @Operation(summary = "批量导入员工", description = "通过Excel文件批量导入员工信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "导入成功"),
        @ApiResponse(responseCode = "400", description = "文件格式错误或数据有误"),
        @ApiResponse(responseCode = "500", description = "导入失败")
    })
    @PostMapping("/import")
    public Result<Map<String, Object>> batchImport(
        @Parameter(description = "Excel文件", required = true) 
        @RequestParam("file") MultipartFile file) {
        try {
            Map<String, Object> result = staffService.batchImport(file);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("导入失败: " + e.getMessage());
        }
    }
} 