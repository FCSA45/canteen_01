package com.example.demo01.controller;

import com.example.demo01.service.WindowsService;
import com.entity.canteen.Windows;
import com.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 窗口管理控制器
 */
@RestController
@RequestMapping("/admin/windows")
public class WindowsController {

    @Autowired
    private WindowsService windowsService;

    /**
     * 获取所有窗口列表
     * @param params 查询参数
     * @return 窗口列表
     */
    @GetMapping
    public Result<List<Windows>> getAllWindows(@RequestParam(required = false) Map<String, Object> params) {
        try {
            List<Windows> windows = windowsService.getAllWindows(params);
            return Result.success(windows, "获取窗口列表成功");
        } catch (Exception e) {
            return Result.error("获取窗口列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取窗口详情
     * @param id 窗口ID
     * @return 窗口详情
     */
    @GetMapping("/{id}")
    public Result<Windows> getWindowById(@PathVariable Long id) {
        try {
            Windows window = windowsService.getById(id);
            if (window != null) {
                return Result.success(window, "获取窗口详情成功");
            } else {
                return Result.error("窗口不存在");
            }
        } catch (Exception e) {
            return Result.error("获取窗口详情失败: " + e.getMessage());
        }
    }

    /**
     * 获取窗口统计信息
     * @return 统计信息
     */
    @GetMapping("/statistics")
    public Result<?> getStatistics() {
        try {
            Map<String, Object> statistics = windowsService.getStatistics();
            return Result.success(statistics, "获取窗口统计成功");
        } catch (Exception e) {
            return Result.error("获取窗口统计失败: " + e.getMessage());
        }
    }
} 