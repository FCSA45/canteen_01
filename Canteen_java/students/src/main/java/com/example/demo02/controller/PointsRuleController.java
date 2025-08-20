package com.example.demo02.controller;

import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 积分规则控制器
 */
@RestController
@RequestMapping("/api/points/rules")
@Tag(name = "积分规则管理", description = "积分规则相关接口")
@CrossOrigin
@Slf4j
public class PointsRuleController {

    @GetMapping("/earning")
    @Operation(summary = "获取积分获取规则", description = "获取所有可以获得积分的规则说明")
    public Result<List<Map<String, Object>>> getEarningRules() {
        try {
            List<Map<String, Object>> rules = new ArrayList<>();
            
            // 订单完成奖励
            Map<String, Object> orderRule = new HashMap<>();
            orderRule.put("id", 1);
            orderRule.put("title", "完成订单");
            orderRule.put("description", "成功完成一笔订单可获得订单金额1%的积分（最低1积分）");
            orderRule.put("points", "1-100");
            orderRule.put("type", "order");
            orderRule.put("icon", "🍽️");
            orderRule.put("status", "active");
            rules.add(orderRule);
            
            // 评价奖励
            Map<String, Object> reviewRule = new HashMap<>();
            reviewRule.put("id", 2);
            reviewRule.put("title", "评价订单");
            reviewRule.put("description", "对已完成的订单进行评价可获得固定积分奖励");
            reviewRule.put("points", "5");
            reviewRule.put("type", "review");
            reviewRule.put("icon", "⭐");
            reviewRule.put("status", "active");
            rules.add(reviewRule);
            
            // 签到奖励
            Map<String, Object> checkinRule = new HashMap<>();
            checkinRule.put("id", 3);
            checkinRule.put("title", "每日签到");
            checkinRule.put("description", "每日首次登录系统可获得签到积分奖励");
            checkinRule.put("points", "10");
            checkinRule.put("type", "checkin");
            checkinRule.put("icon", "📅");
            checkinRule.put("status", "active");
            rules.add(checkinRule);
            
            // 邀请好友
            Map<String, Object> inviteRule = new HashMap<>();
            inviteRule.put("id", 4);
            inviteRule.put("title", "邀请好友");
            inviteRule.put("description", "成功邀请好友注册并首次下单可获得邀请奖励");
            inviteRule.put("points", "20");
            inviteRule.put("type", "invite");
            inviteRule.put("icon", "👥");
            inviteRule.put("status", "active");
            rules.add(inviteRule);
            
            // 首次使用
            Map<String, Object> firstUseRule = new HashMap<>();
            firstUseRule.put("id", 5);
            firstUseRule.put("title", "首次使用");
            firstUseRule.put("description", "首次使用智慧食堂系统可获得新人奖励");
            firstUseRule.put("points", "50");
            firstUseRule.put("type", "first_use");
            firstUseRule.put("icon", "🎉");
            firstUseRule.put("status", "active");
            rules.add(firstUseRule);
            
            return Result.success(rules);
            
        } catch (Exception e) {
            log.error("获取积分获取规则失败", e);
            return Result.error("获取积分规则失败");
        }
    }

    @GetMapping("/usage")
    @Operation(summary = "获取积分使用规则", description = "获取积分使用和兑换的相关规则")
    public Result<List<Map<String, Object>>> getUsageRules() {
        try {
            List<Map<String, Object>> rules = new ArrayList<>();
            
            // 有效期规则
            Map<String, Object> expireRule = new HashMap<>();
            expireRule.put("id", 1);
            expireRule.put("title", "积分有效期");
            expireRule.put("content", "积分有效期为一年，请在有效期内使用。过期积分将自动清零。");
            expireRule.put("type", "validity");
            rules.add(expireRule);
            
            // 兑换规则
            Map<String, Object> exchangeRule = new HashMap<>();
            exchangeRule.put("id", 2);
            exchangeRule.put("title", "积分兑换");
            exchangeRule.put("content", "积分可用于兑换优惠券、礼品等奖励，具体兑换规则请查看积分兑换页面。兑换后积分立即扣除，不可退还。");
            exchangeRule.put("type", "exchange");
            rules.add(exchangeRule);
            
            // 查询规则
            Map<String, Object> queryRule = new HashMap<>();
            queryRule.put("id", 3);
            queryRule.put("title", "积分查询");
            queryRule.put("content", "可在我的-积分历史中查看积分明细，包括获取和使用记录。");
            queryRule.put("type", "query");
            rules.add(queryRule);
            
            // 特殊说明
            Map<String, Object> specialRule = new HashMap<>();
            specialRule.put("id", 4);
            specialRule.put("title", "特殊说明");
            specialRule.put("content", "积分不可转让，不可提现，仅限本人使用。平台有权对异常获取积分的行为进行处理。");
            specialRule.put("type", "special");
            rules.add(specialRule);
            
            return Result.success(rules);
            
        } catch (Exception e) {
            log.error("获取积分使用规则失败", e);
            return Result.error("获取积分使用规则失败");
        }
    }

    @GetMapping("/faq")
    @Operation(summary = "获取积分常见问题", description = "获取积分相关的常见问题和解答")
    public Result<List<Map<String, Object>>> getPointsFAQ() {
        try {
            List<Map<String, Object>> faqList = new ArrayList<>();
            
            Map<String, Object> faq1 = new HashMap<>();
            faq1.put("id", 1);
            faq1.put("question", "积分可以在哪些地方使用？");
            faq1.put("answer", "积分可以在积分兑换页面兑换优惠券和礼品，也可以参与平台的各种优惠活动。");
            faqList.add(faq1);
            
            Map<String, Object> faq2 = new HashMap<>();
            faq2.put("id", 2);
            faq2.put("question", "积分会过期吗？");
            faq2.put("answer", "是的，积分有效期为一年，请及时使用。系统会在积分即将过期前提醒您。");
            faqList.add(faq2);
            
            Map<String, Object> faq3 = new HashMap<>();
            faq3.put("id", 3);
            faq3.put("question", "如何查看我的积分历史？");
            faq3.put("answer", "可以在我的-积分历史中查看积分的获取和使用记录，支持按时间和类型筛选。");
            faqList.add(faq3);
            
            Map<String, Object> faq4 = new HashMap<>();
            faq4.put("id", 4);
            faq4.put("question", "为什么我的订单没有获得积分？");
            faq4.put("answer", "积分会在订单完成后自动发放，如果订单取消或退款，则不会获得积分。如有疑问请联系客服。");
            faqList.add(faq4);
            
            Map<String, Object> faq5 = new HashMap<>();
            faq5.put("id", 5);
            faq5.put("question", "兑换的优惠券在哪里查看？");
            faq5.put("answer", "兑换成功的优惠券会自动添加到我的-优惠券中，可以在下单时选择使用。");
            faqList.add(faq5);
            
            return Result.success(faqList);
            
        } catch (Exception e) {
            log.error("获取积分常见问题失败", e);
            return Result.error("获取积分常见问题失败");
        }
    }
} 