package com.example.demo02.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo02.dto.OrderSubmitRequest;
import com.example.demo02.dto.PaymentRequest;
import com.example.demo02.dto.PaymentResponse;
import com.example.demo02.dto.WindowDTO;
import com.entity.dish.Dishes;
import com.example.demo02.service.OrderService;
import com.example.demo02.service.PaymentService;
import com.example.demo02.service.OrderNumberGeneratorService;
import com.example.demo02.service.InventoryService;
import com.example.demo02.service.OrderStatusLogService;
import com.example.demo02.service.UserPointsService;
import com.example.demo02.service.OrderTimeoutService;
import com.example.demo02.Vo.WindowBusinessHoursVO;
import com.example.demo02.mapper.*;
import com.example.demo02.entity.*;
import com.example.demo02.entity.Order;
import com.example.demo02.entity.OrderItem;
import com.example.demo02.config.StudentOrderWebSocketHandler;
import com.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单服务实现类 - 完整业务实现
 * 集成库存管理、状态日志、消息队列等完整功能
 */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderItemMapper orderItemMapper;
    
    @Autowired
    private CartMapper cartMapper;
    
    @Autowired
    private WindowMapper windowMapper;
    
    @Autowired
    private DishMapper dishMapper;
    
    @Autowired
    private RestaurantMapper restaurantMapper;
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private OrderNumberGeneratorService orderNumberGeneratorService;
    
    @Autowired
    private InventoryService inventoryService;
    
    @Autowired
    private OrderStatusLogService orderStatusLogService;

    @Autowired
    private UserPointsService userPointsService;

    @Autowired
    private OrderTimeoutService orderTimeoutService;

    @Override
    @Transactional
    public Result<Order> submitOrder(OrderSubmitRequest request, Long userId) {
        try {
            log.info("开始提交订单，用户ID: {}, 窗口ID: {}", userId, request.getWindowId());
            
            // 1. 参数验证
            if (request.getItems() == null || request.getItems().isEmpty()) {
                return Result.error("订单商品不能为空");
            }
            
            // 2. 验证窗口信息
            WindowDTO window = windowMapper.getWindowById(request.getWindowId());
            if (window == null) {
                log.warn("窗口不存在，窗口ID: {}", request.getWindowId());
                return Result.error("窗口不存在");
            }
            
            // 3. 验证取餐时间
            if (request.getPickupDate() == null || request.getPickupTimeSlot() == null) {
                log.warn("取餐时间信息不完整");
                return Result.error("请选择完整的取餐时间");
            }
            
            LocalDate pickupDate = LocalDate.parse(request.getPickupDate());
            if (!validatePickupTimeSlot(request.getWindowId(), pickupDate, request.getPickupTimeSlot())) {
                log.warn("取餐时间无效");
                return Result.error("取餐时间不在营业时间内");
            }
            
            // 构造完整的取餐时间
            LocalDateTime pickupDateTime = parsePickupDateTime(request.getPickupDate(), request.getPickupTimeSlot());
            if (pickupDateTime == null) {
                log.warn("取餐时间格式错误");
                return Result.error("取餐时间格式错误");
            }
            
            // 4. 验证菜品状态（移除库存检查，改为仅检查菜品是否可用）
            for (OrderSubmitRequest.OrderItemRequest item : request.getItems()) {
                // 检查菜品是否存在且状态可用
                Dishes dish = dishMapper.selectById(item.getDishId());
                if (dish == null || dish.getDeletedAt() != null) {
                    log.warn("菜品不存在，菜品ID: {}", item.getDishId());
                    return Result.error("菜品不存在");
                }
                if (!"available".equals(dish.getStatus())) {
                    log.warn("菜品已下架，菜品ID: {}", item.getDishId());
                    return Result.error("菜品已下架，无法下单");
                }
            }
            
            // 6. 生成订单号
            String orderNo = orderNumberGeneratorService.generateOrderNo(window.getRestaurantId());
            
            // 7. 计算订单金额
            BigDecimal totalAmount = calculateTotalAmount(request.getItems());
            BigDecimal discountAmount = request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO;
            BigDecimal actualAmount = totalAmount.subtract(discountAmount);
            
            // 8. 创建订单
            Order order = new Order();
            order.setOrderNo(orderNo);
            order.setUserId(userId);
            order.setUserType("student"); // 学生端用户类型固定为student
            order.setWindowId(request.getWindowId());
            order.setRestaurantId(window.getRestaurantId());
            order.setType(request.getType());
            
            // 设置就餐方式 - 从前端diningType转换为数据库meal_type
            String mealType = "takeout"; // 默认外带
            log.info("开始处理就餐方式转换 - 原始数据: diningType={}, mealType={}, type={}", 
                     request.getDiningType(), request.getMealType(), request.getType());
            
            if (request.getDiningType() != null) {
                // 前端：dine_in/take_out -> 数据库：dine_in/takeout
                if ("dine_in".equals(request.getDiningType())) {
                    mealType = "dine_in";
                    log.info("从diningType设置就餐方式: {} -> {}", request.getDiningType(), mealType);
                } else if ("take_out".equals(request.getDiningType())) {
                    mealType = "takeout";
                    log.info("从diningType设置就餐方式: {} -> {}", request.getDiningType(), mealType);
                } else {
                    log.warn("未识别的diningType值: {}, 使用默认值: {}", request.getDiningType(), mealType);
                }
            } else if (request.getMealType() != null) {
                // 如果前端直接传递了mealType
                mealType = request.getMealType();
                log.info("从mealType直接设置就餐方式: {}", mealType);
            } else if (request.getType() != null) {
                // 从type字段推断：1-堂食, 2-外带
                mealType = request.getType() == 1 ? "dine_in" : "takeout";
                log.info("从type字段推断就餐方式: type={} -> mealType={}", request.getType(), mealType);
            } else {
                log.warn("所有就餐方式字段都为空，使用默认值: {}", mealType);
            }
            
            order.setMealType(mealType);
            log.info("最终设置订单就餐方式: diningType={}, type={}, 最终mealType={}", 
                     request.getDiningType(), request.getType(), mealType);
            
            // 转换LocalDateTime为Date
            Date pickupTimeDate = java.sql.Timestamp.valueOf(pickupDateTime);
            order.setPickupTime(pickupTimeDate);
            order.setTotalAmount(totalAmount);
            order.setDishAmount(totalAmount); // 菜品金额等于总金额（暂无其他费用）
            order.setDeliveryFee(BigDecimal.ZERO); // 堂食无配送费
            order.setDiscountAmount(discountAmount);
            order.setActualAmount(actualAmount);
            order.setStatus("pending_payment");
            order.setPaymentStatus("unpaid");
            order.setRemark(request.getRemark());
            order.setCreatedAt(new Date());
            order.setUpdatedAt(new Date());
            
            // 生成排队号
            String queueNumber = orderNumberGeneratorService.generateQueueNumber(request.getWindowId());
            order.setQueueNumber(queueNumber);
            
            // 在数据库插入前再次确认订单信息
            log.info("准备插入数据库的订单信息: orderNo={}, mealType={}, type={}, status={}, userId={}", 
                     orderNo, order.getMealType(), order.getType(), order.getStatus(), userId);
            
            int orderResult = orderMapper.insert(order);
            if (orderResult <= 0) {
                log.error("订单创建失败");
                return Result.error("订单创建失败");
            }
            
            // 插入成功后验证数据
            log.info("订单插入成功，订单ID: {}, 验证插入后的数据", order.getId());
            Order insertedOrder = orderMapper.selectById(order.getId());
            if (insertedOrder != null) {
                log.info("数据库中的订单信息: orderNo={}, mealType={}, type={}, status={}", 
                         insertedOrder.getOrderNo(), insertedOrder.getMealType(), 
                         insertedOrder.getType(), insertedOrder.getStatus());
            } else {
                log.error("无法从数据库中查询到刚插入的订单，订单ID: {}", order.getId());
            }
            
            // 9. 创建订单商品
            for (OrderSubmitRequest.OrderItemRequest itemRequest : request.getItems()) {
                // 获取菜品信息，用于设置dish_image
                Dishes dish = dishMapper.selectById(itemRequest.getDishId());
                
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(order.getId());
                orderItem.setDishId(itemRequest.getDishId());
                orderItem.setDishName(itemRequest.getDishName() != null ? itemRequest.getDishName() : dish.getName());
                orderItem.setDishImage(dish != null ? dish.getImage() : null);
                orderItem.setWindowId(request.getWindowId());
                orderItem.setWindowName(window.getName());
                orderItem.setPrice(itemRequest.getPrice());
                orderItem.setQuantity(itemRequest.getQuantity());
                orderItem.setTotalAmount(itemRequest.getPrice().multiply(new BigDecimal(itemRequest.getQuantity())));
                
                // 处理规格信息，避免JSON转换错误
                Object specifications = itemRequest.getSpecifications();
                if (specifications == null || 
                    (specifications instanceof java.util.Map && ((java.util.Map<?, ?>) specifications).isEmpty())) {
                    // 当specifications为null或空Map时，设置为null
                    orderItem.setSpecifications(null);
                    log.debug("菜品规格信息为空，设置为null，菜品ID: {}", itemRequest.getDishId());
                } else {
                    // 当specifications有内容时，直接设置（MyBatis会自动处理JSON转换）
                    orderItem.setSpecifications(specifications);
                    log.debug("菜品规格信息: {}", specifications);
                }
                
                orderItem.setCreatedAt(new Date());
                
                int itemResult = orderItemMapper.insert(orderItem);
                if (itemResult <= 0) {
                    log.error("订单商品创建失败");
                    throw new RuntimeException("订单商品创建失败");
                }
            }
            
    
            
            // 11. 清理购物车 (暂时移除，OrderSubmitRequest中没有cartIds字段)
            // TODO: 根据实际需求添加购物车清理逻辑
            log.info("订单商品创建完成，跳过购物车清理");
            
            // 12. 记录订单状态日志
            orderStatusLogService.logStatusChange(order.getId(), null, "pending_payment", 
                                                 userId, "user", "订单创建");
            
            // 13. 记录订单操作日志
            orderStatusLogService.logOrderAction(order.getId(), "ORDER_CREATED", 
                                                "订单创建成功，订单号：" + orderNo, userId, "user");
            
            log.info("订单提交成功，订单ID: {}, 订单号: {}", order.getId(), orderNo);
            return Result.success(order);
            
        } catch (Exception e) {
            log.error("提交订单失败", e);
            return Result.error("提交订单失败：" + e.getMessage());
        }
    }

    @Override
    public Result<WindowBusinessHoursVO> getWindowBusinessHours(Long windowId) {
        try {
            log.info("获取窗口营业时间，窗口ID: {}", windowId);
            
            // 查询窗口信息
            WindowDTO window = windowMapper.getWindowById(windowId);
            if (window == null) {
                log.warn("窗口不存在，窗口ID: {}", windowId);
                return Result.error("窗口不存在");
            }
            
            WindowBusinessHoursVO vo = new WindowBusinessHoursVO();
            vo.setWindowId(windowId);
            vo.setWindowName(window.getName());
            
            // 解析营业时间 - 使用默认营业时间（简化实现）
            vo.setWeeklyHours(getDefaultBusinessHours());
            vo.setCurrentStatus("open");
            
            log.info("获取窗口营业时间成功");
            return Result.success(vo);
            
        } catch (Exception e) {
            log.error("获取营业时间失败", e);
            return Result.error("获取营业时间失败：" + e.getMessage());
        }
    }

    @Override
    public boolean validatePickupTime(Long windowId, LocalDate pickupDate, String pickupTime, String mealType) {
        try {
            // 检查日期是否为今天或未来
            if (pickupDate.isBefore(LocalDate.now())) {
                log.warn("取餐日期不能是过去的日期: {}", pickupDate);
                return false;
            }
            
            Result<WindowBusinessHoursVO> hoursResult = getWindowBusinessHours(windowId);
            if (!hoursResult.getCode().equals(200)) {
                log.warn("获取营业时间失败，无法验证取餐时间");
                return false;
            }
            
            WindowBusinessHoursVO hoursVO = hoursResult.getData();
            if (hoursVO.getWeeklyHours() == null) {
                log.warn("营业时间配置为空");
                return false;
            }
            
            // 获取星期几
            String dayOfWeek = pickupDate.getDayOfWeek().name().toLowerCase();
            WindowBusinessHoursVO.DayBusinessHours dayHours = hoursVO.getWeeklyHours().get(dayOfWeek);
            
            if (dayHours == null || !dayHours.getEnabled()) {
                log.warn("该日期不营业: {}", pickupDate);
                return false;
            }
            
            // 根据餐时类型验证时间
            WindowBusinessHoursVO.TimeSlot timeSlot = getTimeSlotByMealType(dayHours, mealType);
            if (timeSlot == null) {
                log.warn("该餐时不提供服务: {}", mealType);
                return false;
            }
            
            // 验证时间是否在范围内
            LocalTime pickupLocalTime = LocalTime.parse(pickupTime);
            LocalTime startTime = LocalTime.parse(timeSlot.getStart());
            LocalTime endTime = LocalTime.parse(timeSlot.getEnd());
            
            boolean isValid = !pickupLocalTime.isBefore(startTime) && !pickupLocalTime.isAfter(endTime);
            
            if (!isValid) {
                log.warn("取餐时间不在营业时间内: {} not in [{} - {}]", pickupTime, timeSlot.getStart(), timeSlot.getEnd());
            }
            
            return isValid;
            
        } catch (Exception e) {
            log.error("验证取餐时间失败", e);
            return false;
        }
    }

    @Override
    public Result<List<String>> getAvailablePickupTimes(Long windowId, LocalDate date, String mealType) {
        try {
            log.info("获取可选取餐时间，窗口ID: {}, 日期: {}, 餐时: {}", windowId, date, mealType);
            
            Result<WindowBusinessHoursVO> hoursResult = getWindowBusinessHours(windowId);
            if (!hoursResult.getCode().equals(200)) {
                return Result.error("获取营业时间失败");
            }
            
            WindowBusinessHoursVO hoursVO = hoursResult.getData();
            String dayOfWeek = date.getDayOfWeek().name().toLowerCase();
            WindowBusinessHoursVO.DayBusinessHours dayHours = hoursVO.getWeeklyHours().get(dayOfWeek);
            
            if (dayHours == null || !dayHours.getEnabled()) {
                return Result.success(new ArrayList<>());
            }
            
            WindowBusinessHoursVO.TimeSlot timeSlot = getTimeSlotByMealType(dayHours, mealType);
            if (timeSlot == null || !timeSlot.getBookable()) {
                return Result.success(new ArrayList<>());
            }
            
            // 生成可选时间列表（每15分钟一个时间点）
            List<String> availableTimes = generateTimeSlots(timeSlot.getStart(), timeSlot.getEnd(), 15);
            
            // 如果是今天，需要过滤掉已经过去的时间
            if (date.equals(LocalDate.now())) {
                LocalTime currentTime = LocalTime.now();
                availableTimes = availableTimes.stream()
                    .filter(time -> LocalTime.parse(time).isAfter(currentTime.plusMinutes(30))) // 至少提前30分钟预约
                    .collect(java.util.stream.Collectors.toList());
            }
            
            log.info("获取到{}个可选时间段", availableTimes.size());
            return Result.success(availableTimes);
            
        } catch (Exception e) {
            log.error("获取可选时间失败", e);
            return Result.error("获取可选时间失败：" + e.getMessage());
        }
    }

    @Override
    public Result<PaymentResponse> initiatePayment(PaymentRequest request, Long userId) {
        try {
            log.info("发起支付，用户ID: {}, 订单ID: {}, 支付方式: {}", userId, request.getOrderId(), request.getPaymentMethod());
            
            // 验证订单
            Order order = orderMapper.selectByIdAndUserId(request.getOrderId(), userId);
            if (order == null) {
                log.warn("订单不存在或不属于当前用户，订单ID: {}, 用户ID: {}", request.getOrderId(), userId);
                return Result.error("订单不存在");
            }
            
            if (!"pending_payment".equals(order.getStatus())) {
                log.warn("订单状态不允许支付，当前状态: {}", order.getStatus());
                return Result.error("订单状态不允许支付");
            }
            
            // 验证支付金额
            if (request.getAmount().compareTo(order.getActualAmount()) != 0) {
                log.warn("支付金额不匹配，请求金额: {}, 订单金额: {}", request.getAmount(), order.getActualAmount());
                return Result.error("支付金额不匹配");
            }
            
            // 根据支付方式处理
            Result<PaymentResponse> paymentResult;
            switch (request.getPaymentMethod()) {
                case "alipay":
                    paymentResult = paymentService.alipayPay(request.getOrderId(), request.getAmount(), "校园食堂订单-" + order.getOrderNo());
                    break;
                case "wechat":
                    paymentResult = paymentService.wechatPay(request.getOrderId(), request.getAmount(), "校园食堂订单-" + order.getOrderNo());
                    break;
                case "balance":
                    paymentResult = paymentService.balancePay(userId, request.getOrderId(), request.getAmount(), request.getPaymentPassword());
                    break;
                default:
                    log.warn("不支持的支付方式: {}", request.getPaymentMethod());
                    return Result.error("不支持的支付方式");
            }
            
            log.info("支付处理完成，结果: {}", paymentResult.getCode());
            return paymentResult;
            
        } catch (Exception e) {
            log.error("发起支付失败", e);
            return Result.error("发起支付失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<String> handlePaymentCallback(String paymentNo, String callbackData) {
        try {
            log.info("处理支付回调，支付单号: {}", paymentNo);
            
            // 1. 处理支付回调验证
            Result<String> callbackResult = paymentService.handleCallback(paymentNo, callbackData);
            if (callbackResult.getCode() != 200) {
                log.warn("支付回调验证失败: {}", callbackResult.getMessage());
                return callbackResult;
            }
            
            // 2. 根据支付单号查询支付记录和订单信息
            Result<Map<String, Object>> paymentInfo = paymentService.getPaymentByNo(paymentNo);
            if (paymentInfo.getCode() != 200 || paymentInfo.getData() == null) {
                log.error("根据支付单号查询支付记录失败: {}", paymentNo);
                return Result.error("支付记录不存在");
            }
            
            Map<String, Object> payment = paymentInfo.getData();
            Long orderId = (Long) payment.get("orderId");
            String paymentStatus = (String) payment.get("status");
            
            // 检查支付状态，避免重复处理
            if ("success".equals(paymentStatus)) {
                log.info("支付已处理，无需重复处理，订单ID: {}", orderId);
                return Result.success("支付已处理完成");
            }
            
            // 3. 查询订单信息
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                log.error("订单不存在，订单ID: {}", orderId);
                return Result.error("订单不存在");
            }
            
     
            
            // 5. 更新订单状态为已支付
            Order updateOrder = new Order();
            updateOrder.setId(orderId);
            updateOrder.setStatus("paid");
            updateOrder.setPaymentStatus("paid");
            updateOrder.setPaidAt(new Date());
            updateOrder.setUpdatedAt(new Date());
            
            int updateResult = orderMapper.updateById(updateOrder);
            if (updateResult <= 0) {
                log.error("更新订单状态失败，订单ID: {}", orderId);
                return Result.error("订单状态更新失败");
            }
            
            // 6. 记录订单状态变更日志
            orderStatusLogService.logStatusChange(orderId, "pending_payment", "paid", 
                                                 null, "system", "支付成功");
            
            // 7. 记录支付状态变更日志
            orderStatusLogService.logPaymentStatusChange(orderId, paymentNo, 
                                                       "pending", "success", "支付回调成功");
            
            // 8. 记录操作日志
            orderStatusLogService.logOrderAction(orderId, "PAYMENT_SUCCESS", 
                                                "支付成功，支付单号：" + paymentNo, null, "system");
            
            // 9. 发送WebSocket推送通知用户订单状态变更
            try {
                Map<String, Object> orderData = new HashMap<>();
                orderData.put("id", orderId);
                orderData.put("order_no", order.getOrderNo());
                orderData.put("status", "paid");
                orderData.put("payment_status", "paid");
                orderData.put("user_id", order.getUserId());
                orderData.put("window_id", order.getWindowId());
                orderData.put("restaurant_id", order.getRestaurantId());
                orderData.put("total_amount", order.getTotalAmount());
                orderData.put("actual_amount", order.getActualAmount());
                orderData.put("paid_at", new Date());
                orderData.put("message", "订单支付成功，正在为您准备美食");
                
                StudentOrderWebSocketHandler.broadcastOrderStatusChangeToUser(order.getUserId(), orderData);
                log.info("已发送订单状态变更WebSocket推送，订单ID: {}, 用户ID: {}", orderId, order.getUserId());
            } catch (Exception e) {
                log.error("发送订单状态变更WebSocket推送失败", e);
                // WebSocket推送失败不影响主业务流程
            }
            
            // 10. 启动支付超时任务（如果1小时内mobile端不接单则自动取消并退款）
            try {
                orderTimeoutService.startPaymentTimeoutTask(orderId);
                log.info("已启动订单{}的支付超时任务", orderId);
            } catch (Exception e) {
                log.error("启动订单{}支付超时任务失败", orderId, e);
                // 超时任务启动失败不影响主业务流程
            }
            
            log.info("支付回调处理成功，订单ID: {}, 支付单号: {}", orderId, paymentNo);
            return Result.success("支付回调处理成功");
            
        } catch (Exception e) {
            log.error("处理支付回调失败", e);
            return Result.error("处理支付回调失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<String> cancelOrder(Long orderId, Long userId, String reason) {
        try {
            log.info("取消订单，订单ID: {}, 用户ID: {}, 原因: {}", orderId, userId, reason);
            
            // 1. 查询订单
            Order order = orderMapper.selectByIdAndUserId(orderId, userId);
            if (order == null) {
                log.warn("订单不存在或不属于当前用户，订单ID: {}, 用户ID: {}", orderId, userId);
                return Result.error("订单不存在");
            }
            
            // 2. 验证订单状态
            if (!canCancelOrder(order.getStatus())) {
                log.warn("订单状态不允许取消，当前状态: {}", order.getStatus());
                return Result.error("当前订单状态不允许取消");
            }
            
            String originalStatus = order.getStatus();
            
      
            
            // 4. 处理退款（如果已支付）
            if ("paid".equals(order.getPaymentStatus())) {
                // 查询支付记录并发起退款
                // Payment payment = paymentsMapper.selectByOrderId(orderId);
                // if (payment != null) {
                //     paymentService.refund(payment.getPaymentNo(), order.getActualAmount(), reason);
                // }
                log.info("订单已支付，需要处理退款，订单ID: {}", orderId);
            }
            
            // 5. 更新订单状态
            Order updateOrder = new Order();
            updateOrder.setId(orderId);
            updateOrder.setStatus("cancelled");
            updateOrder.setCancelReason(reason);
            updateOrder.setCancelledAt(new Date());
            updateOrder.setUpdatedAt(new Date());
            
            int result = orderMapper.updateById(updateOrder);
            if (result <= 0) {
                log.error("更新订单状态失败");
                return Result.error("取消订单失败");
            }
            
            // 6. 记录状态变更日志
            orderStatusLogService.logStatusChange(orderId, originalStatus, "cancelled", 
                                                 userId, "user", "用户取消订单：" + reason);
            
            // 7. 记录订单操作日志
            orderStatusLogService.logOrderAction(orderId, "ORDER_CANCELLED", 
                                                "订单取消，原因：" + reason, userId, "user");
            
            // 8. 发送WebSocket推送通知用户订单状态变更
            try {
                Map<String, Object> orderData = new HashMap<>();
                orderData.put("id", orderId);
                orderData.put("order_no", order.getOrderNo());
                orderData.put("status", "cancelled");
                orderData.put("user_id", order.getUserId());
                orderData.put("window_id", order.getWindowId());
                orderData.put("restaurant_id", order.getRestaurantId());
                orderData.put("cancel_reason", reason);
                orderData.put("cancelled_at", new Date());
                orderData.put("message", "订单已取消");
                
                StudentOrderWebSocketHandler.broadcastOrderStatusChangeToUser(order.getUserId(), orderData);
                log.info("已发送订单取消WebSocket推送，订单ID: {}, 用户ID: {}", orderId, order.getUserId());
            } catch (Exception e) {
                log.error("发送订单取消WebSocket推送失败", e);
                // WebSocket推送失败不影响主业务流程
            }
            
            // 9. 取消相关的超时任务
            try {
                orderTimeoutService.cancelTimeoutTask(orderId, "payment_timeout");
                orderTimeoutService.cancelTimeoutTask(orderId, "pickup_timeout");
                log.info("已取消订单{}的超时任务", orderId);
            } catch (Exception e) {
                log.error("取消订单{}超时任务失败", orderId, e);
                // 超时任务取消失败不影响主业务流程
            }
            
            log.info("订单取消成功，订单ID: {}", orderId);
            return Result.success("订单取消成功");
            
        } catch (Exception e) {
            log.error("取消订单失败", e);
            return Result.error("取消订单失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<String> confirmOrder(Long orderId, Long userId) {
        try {
            log.info("确认收餐，订单ID: {}, 用户ID: {}", orderId, userId);
            
            // 验证订单
            Order order = orderMapper.selectByIdAndUserId(orderId, userId);
            if (order == null) {
                log.warn("订单不存在或不属于当前用户");
                return Result.error("订单不存在");
            }
            
            if (!"ready".equals(order.getStatus())) {
                log.warn("订单状态不允许确认收餐，当前状态: {}", order.getStatus());
                return Result.error("订单未准备完成，无法确认收餐");
            }
            
            // 更新订单状态
            Order updateOrder = new Order();
            updateOrder.setId(orderId);
            updateOrder.setStatus("completed");
            updateOrder.setCompletedAt(new Date());
            updateOrder.setUpdatedAt(new Date());
            
            int updateResult = orderMapper.updateById(updateOrder);
            if (updateResult <= 0) {
                log.error("更新订单状态失败");
                return Result.error("确认收餐失败");
            }
            
            // 记录订单状态变更日志
            orderStatusLogService.logStatusChange(orderId, "ready", "completed", 
                                                 userId, "user", "用户确认收餐");
            
            // 记录操作日志
            orderStatusLogService.logOrderAction(orderId, "ORDER_CONFIRMED", 
                                                "用户确认收餐", userId, "user");
            
            // 发送WebSocket推送通知用户订单状态变更
            try {
                Map<String, Object> orderData = new HashMap<>();
                orderData.put("id", orderId);
                orderData.put("order_no", order.getOrderNo());
                orderData.put("status", "completed");
                orderData.put("user_id", order.getUserId());
                orderData.put("window_id", order.getWindowId());
                orderData.put("restaurant_id", order.getRestaurantId());
                orderData.put("completed_at", new Date());
                orderData.put("message", "订单已完成，感谢您的光临");
                
                StudentOrderWebSocketHandler.broadcastOrderStatusChangeToUser(order.getUserId(), orderData);
                log.info("已发送订单完成WebSocket推送，订单ID: {}, 用户ID: {}", orderId, order.getUserId());
            } catch (Exception e) {
                log.error("发送订单完成WebSocket推送失败", e);
                // WebSocket推送失败不影响主业务流程
            }
            
            // 取消取餐超时任务
            try {
                orderTimeoutService.cancelTimeoutTask(orderId, "pickup_timeout");
                log.info("已取消订单{}的取餐超时任务", orderId);
            } catch (Exception e) {
                log.error("取消订单{}取餐超时任务失败", orderId, e);
                // 超时任务取消失败不影响主业务流程
            }
            
            log.info("确认收餐成功，订单ID: {}", orderId);
            return Result.success("确认收餐成功");
            
        } catch (Exception e) {
            log.error("确认收餐失败", e);
            return Result.error("确认收餐失败：" + e.getMessage());
        }
    }

    /**
     * 处理订单完成后的业务逻辑
     */
    private void handleOrderCompleted(Order order, Long userId) {
        try {
            log.info("处理订单完成后的业务逻辑，订单ID: {}", order.getId());
            
            // 1. 计算积分奖励
            BigDecimal orderAmount = order.getActualAmount();
            
            // 2. 发放积分奖励
            if (userPointsService != null) {
                Integer actualReward = userPointsService.rewardPointsForOrder(userId, order.getId(), orderAmount.doubleValue());
                log.info("积分奖励发放成功，用户ID: {}, 订单ID: {}, 积分: {}", 
                        userId, order.getId(), actualReward);
            }
            
            // 3. 更新用户消费统计（将来可以添加）
            // updateUserConsumptionStats(userId, order);
            
            // 4. 触发推荐算法更新（将来可以添加）
            // updateUserPreferences(userId, order);
            
            log.info("订单完成后业务逻辑处理完成，订单ID: {}", order.getId());
            
        } catch (Exception e) {
            log.error("处理订单完成后业务逻辑失败，订单ID: {}", order.getId(), e);
            // 不抛出异常，避免影响主流程
        }
    }

    @Override
    public Result<Object> getUserOrders(Long userId, String status, Integer page, Integer size) {
        try {
            log.info("获取用户订单列表，用户ID: {}, 状态: {}, 页码: {}, 大小: {}", userId, status, page, size);
            
            // 计算分页参数
            int offset = (page - 1) * size;
            
            // 查询订单列表
            List<Order> orders = orderMapper.selectByUserIdAndStatus(userId, status, offset, size);
            
            // 查询总数
            Integer total = orderMapper.countByUserIdAndStatus(userId, status);
            
            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", orders);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("totalPages", (total + size - 1) / size);
            
            log.info("获取到{}条订单记录", orders.size());
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取订单列表失败", e);
            return Result.error("获取订单列表失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> getOrderDetail(Long orderId, Long userId) {
        try {
            log.info("获取订单详情，订单ID: {}, 用户ID: {}", orderId, userId);
            
            // 查询订单主信息
            Order order = orderMapper.selectByIdAndUserId(orderId, userId);
            if (order == null) {
                log.warn("订单不存在或不属于当前用户");
                return Result.error("订单不存在");
            }
            
            // 查询订单项
            List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);
            
            // 构建详情对象
            Map<String, Object> orderDetail = new HashMap<>();
            orderDetail.put("order", order);
            orderDetail.put("items", orderItems);
            orderDetail.put("canCancel", canCancelOrder(order.getStatus()));
            orderDetail.put("canConfirm", "ready".equals(order.getStatus()));
            orderDetail.put("canReorder", "completed".equals(order.getStatus()) || "cancelled".equals(order.getStatus()));
            
            log.info("获取订单详情成功，取餐码: {}", order.getPickupCode());
            return Result.success(orderDetail);
            
        } catch (Exception e) {
            log.error("获取订单详情失败", e);
            return Result.error("获取订单详情失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> getOrderStatus(Long orderId, Long userId) {
        try {
            log.info("获取订单状态，订单ID: {}, 用户ID: {}", orderId, userId);
            
            Order order = orderMapper.selectByIdAndUserId(orderId, userId);
            if (order == null) {
                log.warn("订单不存在或不属于当前用户");
                return Result.error("订单不存在");
            }
            
            Map<String, Object> statusInfo = new HashMap<>();
            statusInfo.put("orderId", orderId);
            statusInfo.put("orderNo", order.getOrderNo());
            statusInfo.put("status", order.getStatus());
            statusInfo.put("paymentStatus", order.getPaymentStatus());
            statusInfo.put("queueNumber", order.getQueueNumber());
            statusInfo.put("estimatedTime", order.getEstimatedTime());
            statusInfo.put("message", getStatusMessage(order.getStatus()));
            statusInfo.put("createdAt", order.getCreatedAt());
            statusInfo.put("paidAt", order.getPaidAt());
            statusInfo.put("completedAt", order.getCompletedAt());
            
            log.info("获取订单状态成功");
            return Result.success(statusInfo);
            
        } catch (Exception e) {
            log.error("获取订单状态失败", e);
            return Result.error("获取订单状态失败：" + e.getMessage());
        }
    }

    // ========================= 私有辅助方法 =========================

    /**
     * 计算总金额
     */
    private BigDecimal calculateTotalAmount(List<OrderSubmitRequest.OrderItemRequest> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderSubmitRequest.OrderItemRequest item : items) {
            total = total.add(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
        }
        return total;
    }

    /**
     * 获取默认营业时间
     */
    private Map<String, WindowBusinessHoursVO.DayBusinessHours> getDefaultBusinessHours() {
        Map<String, WindowBusinessHoursVO.DayBusinessHours> weeklyHours = new HashMap<>();
        String[] days = {"monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"};
        
        for (String day : days) {
            WindowBusinessHoursVO.DayBusinessHours dayHours = new WindowBusinessHoursVO.DayBusinessHours();
            dayHours.setEnabled(true);
            
            // 早餐
            WindowBusinessHoursVO.TimeSlot breakfast = new WindowBusinessHoursVO.TimeSlot();
            breakfast.setStart("07:00");
            breakfast.setEnd("09:00");
            breakfast.setBookable(true);
            dayHours.setBreakfast(breakfast);
            
            // 午餐
            WindowBusinessHoursVO.TimeSlot lunch = new WindowBusinessHoursVO.TimeSlot();
            lunch.setStart("11:00");
            lunch.setEnd("13:30");
            lunch.setBookable(true);
            dayHours.setLunch(lunch);
            
            // 晚餐
            WindowBusinessHoursVO.TimeSlot dinner = new WindowBusinessHoursVO.TimeSlot();
            dinner.setStart("17:00");
            dinner.setEnd("19:30");
            dinner.setBookable(true);
            dayHours.setDinner(dinner);
            
            weeklyHours.put(day, dayHours);
        }
        
        return weeklyHours;
    }

    /**
     * 根据餐时类型获取时间段
     */
    private WindowBusinessHoursVO.TimeSlot getTimeSlotByMealType(WindowBusinessHoursVO.DayBusinessHours dayHours, String mealType) {
        if (mealType == null) {
            return null;
        }
        
        switch (mealType.toLowerCase()) {
            case "breakfast":
                return dayHours.getBreakfast();
            case "lunch":
                return dayHours.getLunch();
            case "dinner":
                return dayHours.getDinner();
            default:
                return null;
        }
    }

    /**
     * 生成时间段列表
     */
    private List<String> generateTimeSlots(String startTime, String endTime, int intervalMinutes) {
        List<String> timeSlots = new ArrayList<>();
        
        try {
            LocalTime start = LocalTime.parse(startTime);
            LocalTime end = LocalTime.parse(endTime);
            
            LocalTime current = start;
            while (!current.isAfter(end)) {
                timeSlots.add(current.format(DateTimeFormatter.ofPattern("HH:mm")));
                current = current.plusMinutes(intervalMinutes);
            }
        } catch (Exception e) {
            log.error("生成时间段失败", e);
        }
        
        return timeSlots;
    }

    /**
     * 判断订单是否可以取消
     */
    private boolean canCancelOrder(String status) {
        return Arrays.asList("pending_payment", "paid", "preparing").contains(status);
    }

    /**
     * 获取状态描述信息
     */
    private String getStatusMessage(String status) {
        switch (status) {
            case "pending_payment":
                return "等待支付";
            case "paid":
                return "支付成功，等待商家接单";
            case "preparing":
                return "商家正在准备您的订单";
            case "ready":
                return "订单已准备完成，请及时取餐";
            case "completed":
                return "订单已完成";
            case "cancelled":
                return "订单已取消";
            case "refunded":
                return "订单已退款";
            default:
                return "未知状态";
        }
    }

    /**
     * 验证取餐时间段是否有效
     */
    private boolean validatePickupTimeSlot(Long windowId, LocalDate pickupDate, String pickupTimeSlot) {
        try {
            // 检查日期是否为今天或未来
            if (pickupDate.isBefore(LocalDate.now())) {
                log.warn("取餐日期不能是过去的日期: {}", pickupDate);
                return false;
            }
            
            // 解析时间段格式：HH:mm-HH:mm
            String[] timeParts = pickupTimeSlot.split("-");
            if (timeParts.length != 2) {
                log.warn("时间段格式错误: {}", pickupTimeSlot);
                return false;
            }
            
            LocalTime startTime = LocalTime.parse(timeParts[0]);
            LocalTime endTime = LocalTime.parse(timeParts[1]);
            
            // 验证时间段的有效性
            if (!startTime.isBefore(endTime)) {
                log.warn("开始时间必须早于结束时间: {}", pickupTimeSlot);
                return false;
            }
            
            // 如果是今天，检查时间是否已过
            if (pickupDate.equals(LocalDate.now())) {
                LocalTime currentTime = LocalTime.now();
                LocalTime minBookingTime = currentTime.plusMinutes(30); // 至少提前30分钟预约
                
                if (startTime.isBefore(minBookingTime)) {
                    log.warn("取餐时间过早，必须至少提前30分钟预约: {}", pickupTimeSlot);
                    return false;
                }
            }
            
            // 验证时间是否在营业时间内（简化实现，实际应该调用营业时间验证）
            return isTimeInBusinessHours(startTime, endTime);
            
        } catch (Exception e) {
            log.error("验证取餐时间段失败", e);
            return false;
        }
    }

    /**
     * 检查时间是否在营业时间内（简化实现）
     */
    private boolean isTimeInBusinessHours(LocalTime startTime, LocalTime endTime) {
        // 早餐：7:00-9:00
        if (isTimeInRange(startTime, endTime, LocalTime.of(7, 0), LocalTime.of(9, 0))) {
            return true;
        }
        // 午餐：11:00-13:30
        if (isTimeInRange(startTime, endTime, LocalTime.of(11, 0), LocalTime.of(13, 30))) {
            return true;
        }
        // 晚餐：17:00-19:30
        if (isTimeInRange(startTime, endTime, LocalTime.of(17, 0), LocalTime.of(19, 30))) {
            return true;
        }
        // 夜宵：22:00-24:00
        if (isTimeInRange(startTime, endTime, LocalTime.of(22, 0), LocalTime.of(23, 59))) {
            return true;
        }
        return false;
    }

    /**
     * 检查时间段是否在指定范围内
     */
    private boolean isTimeInRange(LocalTime startTime, LocalTime endTime, 
                                 LocalTime businessStart, LocalTime businessEnd) {
        return !startTime.isBefore(businessStart) && !endTime.isAfter(businessEnd);
    }

    /**
     * 解析取餐日期和时间段为LocalDateTime
     */
    private LocalDateTime parsePickupDateTime(String pickupDate, String pickupTimeSlot) {
        try {
            // 解析时间段，取开始时间作为精确的预约时间
            String[] timeParts = pickupTimeSlot.split("-");
            if (timeParts.length != 2) {
                log.warn("时间段格式错误: {}", pickupTimeSlot);
                return null;
            }
            
            LocalDate date = LocalDate.parse(pickupDate);
            LocalTime time = LocalTime.parse(timeParts[0]);
            
            return LocalDateTime.of(date, time);
        } catch (Exception e) {
            log.error("解析取餐时间失败，日期: {}, 时间段: {}", pickupDate, pickupTimeSlot, e);
            return null;
        }
    }

    @Override
    public Result<Object> getOrderDetailWithFullInfo(Long orderId, Long userId) {
        try {
            log.info("获取完整订单详情，订单ID: {}, 用户ID: {}", orderId, userId);
            
            // 查询订单主信息
            Order order = orderMapper.selectByIdAndUserId(orderId, userId);
            if (order == null) {
                log.warn("订单不存在或不属于当前用户");
                return Result.error("订单不存在");
            }
            
            // 查询订单项
            List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);
            
            // 查询窗口信息
            WindowDTO window = windowMapper.getWindowById(order.getWindowId());
            
            // 构建完整详情对象
            Map<String, Object> orderDetail = new HashMap<>();
            
            // 基本订单信息
            Map<String, Object> orderInfo = new HashMap<>();
            orderInfo.put("id", order.getId());
            orderInfo.put("orderNumber", order.getOrderNo());
            orderInfo.put("status", order.getStatus());
            orderInfo.put("paymentStatus", order.getPaymentStatus());
            orderInfo.put("totalAmount", order.getTotalAmount());
            orderInfo.put("dishAmount", order.getDishAmount());
            orderInfo.put("deliveryFee", order.getDeliveryFee());
            orderInfo.put("discountAmount", order.getDiscountAmount());
            orderInfo.put("actualAmount", order.getActualAmount());
            orderInfo.put("createTime", order.getCreatedAt());
            orderInfo.put("completedTime", order.getCompletedAt());
            orderInfo.put("remark", order.getRemark());
            orderInfo.put("queueNumber", order.getQueueNumber());
            orderInfo.put("estimatedTime", order.getEstimatedTime());
            orderInfo.put("pickupTime", order.getPickupTime());
            orderInfo.put("pickupCode", order.getPickupCode());
            
            // 窗口和餐厅信息
            if (window != null) {
                orderInfo.put("windowId", window.getId());
                orderInfo.put("windowName", window.getName());
                orderInfo.put("restaurantId", window.getRestaurantId());
                
                // 查询餐厅名称
                String canteenName = "未知餐厅";
                try {
                    Restaurant restaurant = restaurantMapper.selectById(window.getRestaurantId());
                    if (restaurant != null) {
                        canteenName = restaurant.getName();
                    }
                } catch (Exception e) {
                    log.warn("查询餐厅名称失败，restaurantId: {}", window.getRestaurantId(), e);
                }
                orderInfo.put("canteenName", canteenName);
            }
            
            // 菜品信息
            List<Map<String, Object>> dishes = new ArrayList<>();
            for (OrderItem item : orderItems) {
                Map<String, Object> dish = new HashMap<>();
                dish.put("id", item.getId());
                dish.put("dishId", item.getDishId());
                dish.put("name", item.getDishName());
                dish.put("image_url", item.getDishImage());
                dish.put("price", item.getPrice());
                dish.put("quantity", item.getQuantity());
                dish.put("specifications", item.getSpecifications());
                dish.put("totalAmount", item.getTotalAmount());
                dishes.add(dish);
            }
            
            orderDetail.put("order", orderInfo);
            orderDetail.put("dishes", dishes);
            
            // 订单状态相关
            String mealType = "dine_in"; // 根据订单类型确定
            if (order.getType() != null) {
                mealType = order.getType() == 1 ? "dine_in" : "take_out";
            }
            orderDetail.put("mealType", mealType);
            
            // 支付方式（从支付记录中获取，这里简化处理）
            orderDetail.put("paymentMethod", "balance"); // 默认值
            
            // 操作权限
            orderDetail.put("canCancel", canCancelOrder(order.getStatus()));
            orderDetail.put("canConfirm", "ready".equals(order.getStatus()));
            orderDetail.put("canReorder", "completed".equals(order.getStatus()) || "cancelled".equals(order.getStatus()));
            
            log.info("获取完整订单详情成功");
            return Result.success(orderDetail);
            
        } catch (Exception e) {
            log.error("获取完整订单详情失败", e);
            return Result.error("获取完整订单详情失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> getUserOrdersWithFilter(Long userId, String status, String startDate, String endDate, Integer page, Integer size) {
        try {
            log.info("获取用户订单列表，用户ID: {}, 状态: {}, 开始日期: {}, 结束日期: {}, 页码: {}, 大小: {}", 
                    userId, status, startDate, endDate, page, size);
            
            // 计算偏移量
            int offset = (page - 1) * size;
            
            // 构建查询条件（使用现有的查询方法，获取所有该用户的订单）
            List<Order> allOrders = orderMapper.selectByUserIdAndStatus(userId, null, 0, Integer.MAX_VALUE);
            
            // 应用筛选条件
            List<Order> filteredOrders = allOrders.stream()
                .filter(order -> {
                    if (status == null || status.isEmpty()) return true;
                    // 支持多个状态查询，用逗号分隔
                    if (status.contains(",")) {
                        String[] statusList = status.split(",");
                        return java.util.Arrays.asList(statusList).contains(order.getStatus());
                    }
                    return status.equals(order.getStatus());
                })
                .filter(order -> {
                    if (startDate == null || startDate.isEmpty()) return true;
                    try {
                        LocalDate start = LocalDate.parse(startDate);
                        return order.getCreatedAt().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate().isAfter(start.minusDays(1));
                    } catch (Exception e) {
                        return true;
                    }
                })
                .filter(order -> {
                    if (endDate == null || endDate.isEmpty()) return true;
                    try {
                        LocalDate end = LocalDate.parse(endDate);
                        return order.getCreatedAt().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate().isBefore(end.plusDays(1));
                    } catch (Exception e) {
                        return true;
                    }
                })
                .collect(java.util.stream.Collectors.toList());
            
            // 分页处理
            long total = filteredOrders.size();
            List<Order> pagedOrders = filteredOrders.stream()
                .skip(offset)
                .limit(size)
                .collect(java.util.stream.Collectors.toList());
            
            // 构建结果列表
            List<Map<String, Object>> orderList = new ArrayList<>();
            for (Order order : pagedOrders) {
                Map<String, Object> orderInfo = new HashMap<>();
                orderInfo.put("id", order.getId());
                orderInfo.put("orderNumber", order.getOrderNo());
                orderInfo.put("createTime", order.getCreatedAt());
                orderInfo.put("status", order.getStatus());
                orderInfo.put("totalAmount", order.getTotalAmount());
                orderInfo.put("actualAmount", order.getActualAmount());
                orderInfo.put("discountAmount", order.getDiscountAmount());
                orderInfo.put("pickupCode", order.getPickupCode());
                
                // 查询订单项
                List<OrderItem> orderItems = orderItemMapper.selectByOrderId(order.getId());
                List<Map<String, Object>> dishes = new ArrayList<>();
                for (OrderItem item : orderItems) {
                    Map<String, Object> dish = new HashMap<>();
                    dish.put("id", item.getId());
                    dish.put("name", item.getDishName());
                    dish.put("image_url", item.getDishImage());
                    dish.put("price", item.getPrice());
                    dish.put("quantity", item.getQuantity());
                    dishes.add(dish);
                }
                orderInfo.put("dishes", dishes);
                
                // 查询窗口和餐厅信息
                if (order.getWindowId() != null) {
                    WindowDTO window = windowMapper.getWindowById(order.getWindowId());
                    if (window != null) {
                        orderInfo.put("stallName", window.getName());
                        orderInfo.put("windowName", window.getName());  // 兼容前端字段名
                        
                        // 查询餐厅名称
                        String canteenName = "未知餐厅";
                        try {
                            Restaurant restaurant = restaurantMapper.selectById(window.getRestaurantId());
                            if (restaurant != null) {
                                canteenName = restaurant.getName();
                            }
                        } catch (Exception e) {
                            log.warn("查询餐厅名称失败，restaurantId: {}", window.getRestaurantId(), e);
                        }
                        orderInfo.put("canteenName", canteenName);
                        
                        // 添加取餐位置信息
                        orderInfo.put("pickupLocation", canteenName + " " + window.getName());
                    }
                }
                
                // 添加其他前端需要的字段
                orderInfo.put("totalPrice", order.getTotalAmount());  // 兼容前端字段名
                orderInfo.put("estimatedTime", "15");  // 默认预估时间
                
                orderList.add(orderInfo);
            }
            
            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", orderList);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("totalPages", (total + size - 1) / size);
            
            log.info("获取到{}条订单记录", orderList.size());
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取订单列表失败", e);
            return Result.error("获取订单列表失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> reorder(Long orderId, Long userId) {
        try {
            log.info("再来一单，原订单ID: {}, 用户ID: {}", orderId, userId);
            
            // 查询原订单
            Order originalOrder = orderMapper.selectByIdAndUserId(orderId, userId);
            if (originalOrder == null) {
                log.warn("原订单不存在或不属于当前用户");
                return Result.error("原订单不存在");
            }
            
            // 查询原订单项
            List<OrderItem> originalItems = orderItemMapper.selectByOrderId(orderId);
            if (originalItems.isEmpty()) {
                log.warn("原订单没有菜品项");
                return Result.error("原订单没有菜品信息");
            }
            
            // 检查菜品可用性
            List<Map<String, Object>> cartItems = new ArrayList<>();
            List<Map<String, Object>> unavailableItems = new ArrayList<>();
            
            for (OrderItem item : originalItems) {
                Dishes dish = dishMapper.selectById(item.getDishId());
                
                Map<String, Object> cartItem = new HashMap<>();
                cartItem.put("dishId", item.getDishId());
                cartItem.put("dishName", item.getDishName());
                cartItem.put("price", item.getPrice());
                cartItem.put("quantity", item.getQuantity());
                cartItem.put("specifications", item.getSpecifications());
                
                if (dish == null || dish.getDeletedAt() != null) {
                    cartItem.put("available", false);
                    cartItem.put("reason", "菜品已下架");
                    unavailableItems.add(cartItem);
                } else if (!"available".equals(dish.getStatus())) {
                    cartItem.put("available", false);
                    cartItem.put("reason", "菜品暂时不可用");
                    unavailableItems.add(cartItem);
                } else {
                    cartItem.put("available", true);
                    cartItem.put("reason", "");
                    cartItems.add(cartItem);
                }
            }
            
            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("cartItems", cartItems);
            result.put("unavailableItems", unavailableItems);
            result.put("canProceed", !cartItems.isEmpty());
            
            if (cartItems.isEmpty()) {
                result.put("message", "所有菜品都不可用，无法重新下单");
            } else if (!unavailableItems.isEmpty()) {
                result.put("message", String.format("有%d个菜品不可用，已为您筛选可用菜品", unavailableItems.size()));
            } else {
                result.put("message", "所有菜品都可用，可以重新下单");
            }
            
            log.info("再来一单处理完成，可用菜品数: {}, 不可用菜品数: {}", cartItems.size(), unavailableItems.size());
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("再来一单失败", e);
            return Result.error("再来一单失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Object> getUnpaidOrders(Long userId, Integer page, Integer size) {
        try {
            log.info("获取未支付订单列表，用户ID: {}, 页码: {}, 大小: {}", userId, page, size);
            
            // 计算偏移量
            int offset = (page - 1) * size;
            
            // 查询未支付订单
            List<Order> unpaidOrders = orderMapper.selectByUserIdAndStatus(userId, "pending_payment", offset, size);
            
            // 查询总数
            Integer total = orderMapper.countByUserIdAndStatus(userId, "pending_payment");
            
            // 构建结果列表
            List<Map<String, Object>> orderList = new ArrayList<>();
            for (Order order : unpaidOrders) {
                Map<String, Object> orderInfo = new HashMap<>();
                orderInfo.put("id", order.getId());
                orderInfo.put("orderNumber", order.getOrderNo());
                orderInfo.put("createTime", order.getCreatedAt());
                orderInfo.put("status", order.getStatus());
                orderInfo.put("totalAmount", order.getTotalAmount());
                orderInfo.put("actualAmount", order.getActualAmount());
                orderInfo.put("discountAmount", order.getDiscountAmount());
                orderInfo.put("pickupTime", order.getPickupTime());
                
                // 计算支付倒计时（30分钟超时）
                long createTimeMillis = order.getCreatedAt().getTime();
                long currentTimeMillis = System.currentTimeMillis();
                long timeoutMillis = 30 * 60 * 1000; // 30分钟
                long remainingMillis = timeoutMillis - (currentTimeMillis - createTimeMillis);
                
                if (remainingMillis > 0) {
                    orderInfo.put("remainingTime", remainingMillis / 1000); // 剩余秒数
                    orderInfo.put("isExpired", false);
                } else {
                    orderInfo.put("remainingTime", 0);
                    orderInfo.put("isExpired", true);
                }
                
                // 查询订单项
                List<OrderItem> orderItems = orderItemMapper.selectByOrderId(order.getId());
                List<Map<String, Object>> dishes = new ArrayList<>();
                for (OrderItem item : orderItems) {
                    Map<String, Object> dish = new HashMap<>();
                    dish.put("id", item.getId());
                    dish.put("name", item.getDishName());
                    dish.put("image_url", item.getDishImage());
                    dish.put("price", item.getPrice());
                    dish.put("quantity", item.getQuantity());
                    dish.put("specifications", item.getSpecifications());
                    dishes.add(dish);
                }
                orderInfo.put("dishes", dishes);
                
                // 查询窗口和餐厅信息
                if (order.getWindowId() != null) {
                    WindowDTO window = windowMapper.getWindowById(order.getWindowId());
                    if (window != null) {
                        orderInfo.put("stallName", window.getName());
                        orderInfo.put("windowName", window.getName());
                        
                        // 查询餐厅名称
                        String canteenName = "未知餐厅";
                        try {
                            Restaurant restaurant = restaurantMapper.selectById(window.getRestaurantId());
                            if (restaurant != null) {
                                canteenName = restaurant.getName();
                            }
                        } catch (Exception e) {
                            log.warn("查询餐厅名称失败，restaurantId: {}", window.getRestaurantId(), e);
                        }
                        orderInfo.put("canteenName", canteenName);
                        orderInfo.put("pickupLocation", canteenName + " " + window.getName());
                    }
                }
                
                // 添加操作权限
                orderInfo.put("canPay", !((Boolean) orderInfo.get("isExpired")));
                orderInfo.put("canCancel", true);
                
                orderList.add(orderInfo);
            }
            
            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", orderList);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("totalPages", (total + size - 1) / size);
            
            log.info("获取到{}条未支付订单记录", orderList.size());
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取未支付订单失败", e);
            return Result.error("获取未支付订单失败：" + e.getMessage());
        }
    }

    @Override
    public Order getOrderById(Long orderId) {
        try {
            log.info("根据ID查询订单，订单ID: {}", orderId);
            Order order = orderMapper.selectById(orderId);
            
            if (order != null) {
                log.info("订单查询成功，订单ID: {}, 订单号: {}", orderId, order.getOrderNo());
            } else {
                log.warn("订单不存在，订单ID: {}", orderId);
            }
            
            return order;
            
        } catch (Exception e) {
            log.error("根据ID查询订单失败，订单ID: {}", orderId, e);
            return null;
        }
    }

    /**
     * 处理订单状态变更（供mobile端调用）
     * @param orderId 订单ID
     * @param newStatus 新状态
     * @param oldStatus 旧状态
     */
    public void handleOrderStatusChange(Long orderId, String newStatus, String oldStatus) {
        try {
            log.info("处理订单状态变更，订单ID: {}, 旧状态: {}, 新状态: {}", orderId, oldStatus, newStatus);
            
            // 当订单状态变为ready时，启动取餐超时任务
            if ("ready".equals(newStatus) && !"ready".equals(oldStatus)) {
                // 取消支付超时任务（如果存在）
                orderTimeoutService.cancelTimeoutTask(orderId, "payment_timeout");
                
                // 启动取餐超时任务
                orderTimeoutService.startPickupTimeoutTask(orderId);
                log.info("订单{}状态变为ready，已启动取餐超时任务", orderId);
            }
            
            // 当订单状态变为其他终态时，取消所有超时任务
            if (Arrays.asList("completed", "cancelled", "refunded").contains(newStatus)) {
                orderTimeoutService.cancelTimeoutTask(orderId, "payment_timeout");
                orderTimeoutService.cancelTimeoutTask(orderId, "pickup_timeout");
                log.info("订单{}状态变为{}，已取消所有超时任务", orderId, newStatus);
            }
            
        } catch (Exception e) {
            log.error("处理订单{}状态变更失败", orderId, e);
        }
    }
} 