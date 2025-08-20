package com.example.demo03.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.dto.WindowWithdrawApplyDTO;
import com.example.demo03.entity.WindowWithdrawRecord;
import com.example.demo03.service.WindowWithdrawService;
import com.result.Result;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Mobile端窗口提现控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/mobile/window-withdraw")
public class MobileWithdrawController {

    @Autowired
    private WindowWithdrawService windowWithdrawService;
    
    /**
     * 获取窗口的提现信息汇总（余额、提现次数等）
     * @param windowId 窗口ID
     * @return 提现信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getWithdrawInfo(@RequestParam Long windowId) {
        log.info("获取窗口提现信息，窗口ID：{}", windowId);
        return windowWithdrawService.getWithdrawInfo(windowId);
    }
    
    /**
     * 申请提现
     * @param applyDTO 提现申请DTO
     * @return 提现记录ID
     */
    @PostMapping("/apply")
    public Result<Long> applyWithdraw(@RequestBody @Valid WindowWithdrawApplyDTO applyDTO) {
        log.info("申请提现，参数：{}", applyDTO);
        return windowWithdrawService.applyWithdraw(applyDTO);
    }
    
    /**
     * 分页查询窗口提现记录
     * @param windowId 窗口ID
     * @param status 状态（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param pageNum 页码，默认1
     * @param pageSize 页大小，默认10
     * @return 提现记录分页数据
     */
    @GetMapping("/records")
    public Result<Page<WindowWithdrawRecord>> getWithdrawRecords(
            @RequestParam Long windowId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        log.info("获取窗口提现记录，窗口ID：{}，状态：{}，页码：{}，页大小：{}", windowId, status, pageNum, pageSize);
        return windowWithdrawService.getWithdrawRecords(windowId, status, startDate, endDate, pageNum, pageSize);
    }
    
    /**
     * 获取窗口最近的提现记录
     * @param windowId 窗口ID
     * @param limit 记录数量限制，默认5条
     * @return 提现记录列表
     */
    @GetMapping("/recent")
    public Result<List<WindowWithdrawRecord>> getRecentWithdrawRecords(
            @RequestParam Long windowId,
            @RequestParam(defaultValue = "5") Integer limit) {
        
        log.info("获取窗口最近提现记录，窗口ID：{}，限制条数：{}", windowId, limit);
        return windowWithdrawService.getRecentWithdrawRecords(windowId, limit);
    }
    
    /**
     * 取消提现申请
     * @param withdrawId 提现记录ID
     * @return 是否成功
     */
    @PutMapping("/cancel/{withdrawId}")
    public Result<Boolean> cancelWithdraw(@PathVariable Long withdrawId) {
        log.info("取消提现申请，提现记录ID：{}", withdrawId);
        // 这里需要从当前用户信息获取windowId，暂时先不传
        return windowWithdrawService.cancelWithdraw(null, withdrawId);
    }
    
    /**
     * 获取剩余提现次数
     * @param windowId 窗口ID
     * @return 剩余提现次数
     */
    @GetMapping("/remaining-count")
    public Result<Integer> getRemainingWithdrawCount(@RequestParam Long windowId) {
        log.info("获取剩余提现次数，窗口ID：{}", windowId);
        return windowWithdrawService.getRemainingWithdrawCount(windowId);
    }
    
    /**
     * 获取今日提现金额
     * @param windowId 窗口ID
     * @return 今日提现金额
     */
    @GetMapping("/today-amount")
    public Result getTodayWithdrawAmount(@RequestParam Long windowId) {
        log.info("获取今日提现金额，窗口ID：{}", windowId);
        return windowWithdrawService.getTodayWithdrawAmount(windowId);
    }
} 