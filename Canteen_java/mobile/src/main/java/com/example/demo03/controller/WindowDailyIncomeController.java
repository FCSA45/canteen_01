package com.example.demo03.controller;

import com.example.demo03.entity.WindowDailyIncome;
import com.example.demo03.service.WindowDailyIncomeService;
import com.result.Result;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 窗口每日收入 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/mobile/window-daily-income")

public class WindowDailyIncomeController {

    @Autowired
    private WindowDailyIncomeService windowDailyIncomeService;

    @GetMapping("/daily")

    public Result<WindowDailyIncome> getDailyIncome(
          @RequestParam Long windowId,
           @RequestParam(required = false) String date) {
        
        LocalDate targetDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        return windowDailyIncomeService.getDailyIncome(windowId, targetDate);
    }

    @GetMapping("/range")

    public Result<List<WindowDailyIncome>> getIncomeRange(
            @RequestParam Long windowId,
           @RequestParam String startDate,
           @RequestParam String endDate) {
        
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        return windowDailyIncomeService.getIncomeRange(windowId, start, end);
    }

    @GetMapping("/current-month")

    public Result<BigDecimal> getCurrentMonthIncome(
          @RequestParam Long windowId) {
        
        return windowDailyIncomeService.getCurrentMonthIncome(windowId);
    }

    @GetMapping("/monthly")

    public Result<BigDecimal> getMonthlyIncome(
            @RequestParam Long windowId,
      @RequestParam Integer year,
           @RequestParam Integer month) {
        
        return windowDailyIncomeService.getMonthlyIncome(windowId, year, month);
    }

    @GetMapping("/summary")

    public Result<Map<String, Object>> getIncomeSummary(
            @RequestParam Long windowId,
           @RequestParam String startDate,
         @RequestParam String endDate) {
        
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        return windowDailyIncomeService.getIncomeSummary(windowId, start, end);
    }

    @PostMapping("/sync")

    public Result<Boolean> syncDailyIncome(

            @RequestParam(required = false) String date) {
        
        LocalDate targetDate = date != null ? LocalDate.parse(date) : null;
        return windowDailyIncomeService.syncDailyIncome(targetDate);
    }
} 