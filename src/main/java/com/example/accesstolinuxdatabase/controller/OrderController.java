package com.example.accesstolinuxdatabase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accesstolinuxdatabase.common.Result;
import com.example.accesstolinuxdatabase.entity.Order;
import com.example.accesstolinuxdatabase.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 订单管理控制器
 */
@RestController
@RequestMapping("/api/orders")
@Slf4j
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // ==================== 新增操作 ====================

    /**
     * 新增订单
     */
    @PostMapping
    public Result<Order> createOrder(@RequestBody Order order) {
        try {
            // 参数验证
            if (order.getCustomerId() <= 0) {
                return Result.paramError("客户ID不能为空");
            }
            if (order.getTotalAmount() < 0) {
                return Result.paramError("订单金额不能为负数");
            }
            if (order.getStatus() == null || order.getStatus().trim().isEmpty()) {
                return Result.paramError("订单状态不能为空");
            }
            if (order.getShippingAddress() == null || order.getShippingAddress().trim().isEmpty()) {
                return Result.paramError("收货地址不能为空");
            }

            // 设置默认值
            if (order.getOrderDate() == null) {
                order.setOrderDate(new Date());
            }
            if (order.getCreatedAt() == null) {
                order.setCreatedAt(new Date());
            }
            if (order.getPaymentMethod() == null || order.getPaymentMethod().trim().isEmpty()) {
                order.setPaymentMethod("在线支付"); // 默认支付方式
            }

            boolean success = orderService.save(order);
            if (success) {
                log.info("新增订单成功: 订单ID={}, 客户ID={}", order.getOrderId(), order.getCustomerId());
                return Result.success("订单创建成功", order);
            } else {
                return Result.error("订单创建失败");
            }
        } catch (Exception e) {
            log.error("新增订单异常: ", e);
            return Result.error("新增订单失败: " + e.getMessage());
        }
    }

    /**
     * 批量新增订单
     */
    @PostMapping("/batch")
    public Result<Boolean> createOrders(@RequestBody List<Order> orders) {
        try {
            Date now = new Date();
            orders.forEach(order -> {
                if (order.getOrderDate() == null) {
                    order.setOrderDate(now);
                }
                if (order.getCreatedAt() == null) {
                    order.setCreatedAt(now);
                }
                if (order.getPaymentMethod() == null || order.getPaymentMethod().trim().isEmpty()) {
                    order.setPaymentMethod("在线支付");
                }
            });

            boolean success = orderService.saveBatch(orders);
            if (success) {
                log.info("批量新增订单成功，数量: {}", orders.size());
                return Result.success("批量创建订单成功", true);
            } else {
                return Result.error("批量创建订单失败");
            }
        } catch (Exception e) {
            log.error("批量新增订单异常: ", e);
            return Result.error("批量新增订单失败: " + e.getMessage());
        }
    }

    // ==================== 删除操作 ====================

    /**
     * 根据ID删除订单
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteOrder(@PathVariable Integer id) {
        try {
            boolean success = orderService.removeById(id);
            if (success) {
                log.info("删除订单成功: ID={}", id);
                return Result.success("订单删除成功", true);
            } else {
                return Result.error("订单不存在或删除失败");
            }
        } catch (Exception e) {
            log.error("删除订单异常: ", e);
            return Result.error("删除订单失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除订单
     */
    @DeleteMapping("/batch")
    public Result<Boolean> deleteOrders(@RequestBody List<Integer> ids) {
        try {
            boolean success = orderService.removeByIds(ids);
            if (success) {
                log.info("批量删除订单成功，数量: {}", ids.size());
                return Result.success("批量删除订单成功", true);
            } else {
                return Result.error("批量删除订单失败");
            }
        } catch (Exception e) {
            log.error("批量删除订单异常: ", e);
            return Result.error("批量删除订单失败: " + e.getMessage());
        }
    }

    // ==================== 更新操作 ====================

    /**
     * 根据ID更新订单信息
     */
    @PutMapping("/{id}")
    public Result<Order> updateOrder(@PathVariable Integer id, @RequestBody Order order) {
        try {
            // 参数验证
            if (order.getTotalAmount() < 0) {
                return Result.paramError("订单金额不能为负数");
            }
            if (order.getStatus() != null && order.getStatus().trim().isEmpty()) {
                return Result.paramError("订单状态不能为空");
            }

            order.setOrderId(id);
            boolean success = orderService.updateById(order);
            if (success) {
                log.info("更新订单成功: ID={}", id);
                Order updatedOrder = orderService.getById(id);
                return Result.success("订单更新成功", updatedOrder);
            } else {
                return Result.error("订单不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("更新订单异常: ", e);
            return Result.error("更新订单失败: " + e.getMessage());
        }
    }

    /**
     * 部分更新订单信息
     */
    @PatchMapping("/{id}")
    public Result<Order> partialUpdateOrder(@PathVariable Integer id, @RequestBody Order order) {
        try {
            order.setOrderId(id);
            boolean success = orderService.updateById(order);
            if (success) {
                log.info("部分更新订单成功: ID={}", id);
                Order updatedOrder = orderService.getById(id);
                return Result.success("订单更新成功", updatedOrder);
            } else {
                return Result.error("订单不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("部分更新订单异常: ", e);
            return Result.error("部分更新订单失败: " + e.getMessage());
        }
    }

    /**
     * 更新订单状态
     */
    @PatchMapping("/{id}/status")
    public Result<Order> updateOrderStatus(@PathVariable Integer id, @RequestParam String status) {
        try {
            if (status == null || status.trim().isEmpty()) {
                return Result.paramError("订单状态不能为空");
            }

            Order order = new Order();
            order.setOrderId(id);
            order.setStatus(status);

            boolean success = orderService.updateById(order);
            if (success) {
                log.info("更新订单状态成功: ID={}, Status={}", id, status);
                Order updatedOrder = orderService.getById(id);
                return Result.success("订单状态更新成功", updatedOrder);
            } else {
                return Result.error("订单不存在或状态更新失败");
            }
        } catch (Exception e) {
            log.error("更新订单状态异常: ", e);
            return Result.error("更新订单状态失败: " + e.getMessage());
        }
    }

    /**
     * 更新订单金额
     */
    @PatchMapping("/{id}/amount")
    public Result<Order> updateOrderAmount(@PathVariable Integer id, @RequestParam Double totalAmount) {
        try {
            if (totalAmount < 0) {
                return Result.paramError("订单金额不能为负数");
            }

            Order order = new Order();
            order.setOrderId(id);
            order.setTotalAmount(totalAmount);

            boolean success = orderService.updateById(order);
            if (success) {
                log.info("更新订单金额成功: ID={}, Amount={}", id, totalAmount);
                Order updatedOrder = orderService.getById(id);
                return Result.success("订单金额更新成功", updatedOrder);
            } else {
                return Result.error("订单不存在或金额更新失败");
            }
        } catch (Exception e) {
            log.error("更新订单金额异常: ", e);
            return Result.error("更新订单金额失败: " + e.getMessage());
        }
    }

    // ==================== 查询操作 ====================

    /**
     * 根据ID查询订单
     */
    @GetMapping("/{id}")
    public Result<Order> getOrderById(@PathVariable Integer id) {
        try {
            Order order = orderService.getById(id);
            if (order != null) {
                return Result.success("查询成功", order);
            } else {
                return Result.notFound("订单不存在");
            }
        } catch (Exception e) {
            log.error("查询订单异常: ", e);
            return Result.error("查询订单失败: " + e.getMessage());
        }
    }

    /**
     * 查询所有订单
     */
    @GetMapping
    public Result<List<Order>> getAllOrders() {
        try {
            List<Order> orders = orderService.list();
            return Result.success("查询成功", orders);
        } catch (Exception e) {
            log.error("查询所有订单异常: ", e);
            return Result.error("查询订单列表失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询订单
     */
    @GetMapping("/page")
    public Result<IPage<Order>> getOrdersByPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Page<Order> page = new Page<>(current, size);
            IPage<Order> orderPage = orderService.page(page);
            return Result.success("分页查询成功", orderPage);
        } catch (Exception e) {
            log.error("分页查询订单异常: ", e);
            return Result.error("分页查询失败: " + e.getMessage());
        }
    }

    // ==================== 根据字段查询操作 ====================

    /**
     * 根据客户ID查询订单
     */
    @GetMapping("/customer/{customerId}")
    public Result<List<Order>> getOrdersByCustomerId(@PathVariable Integer customerId) {
        try {
            List<Order> orders = orderService.lambdaQuery()
                    .eq(Order::getCustomerId, customerId)
                    .orderByDesc(Order::getOrderDate)
                    .list();
            return Result.success("查询成功", orders);
        } catch (Exception e) {
            log.error("根据客户ID查询订单异常: ", e);
            return Result.error("根据客户ID查询订单失败: " + e.getMessage());
        }
    }

    /**
     * 根据员工ID查询订单
     */
    @GetMapping("/employee/{employeeId}")
    public Result<List<Order>> getOrdersByEmployeeId(@PathVariable Integer employeeId) {
        try {
            List<Order> orders = orderService.lambdaQuery()
                    .eq(Order::getEmployeeId, employeeId)
                    .orderByDesc(Order::getOrderDate)
                    .list();
            return Result.success("查询成功", orders);
        } catch (Exception e) {
            log.error("根据员工ID查询订单异常: ", e);
            return Result.error("根据员工ID查询订单失败: " + e.getMessage());
        }
    }

    /**
     * 根据订单状态查询
     */
    @GetMapping("/status/{status}")
    public Result<List<Order>> getOrdersByStatus(@PathVariable String status) {
        try {
            List<Order> orders = orderService.lambdaQuery()
                    .eq(Order::getStatus, status)
                    .orderByDesc(Order::getOrderDate)
                    .list();
            return Result.success("查询成功", orders);
        } catch (Exception e) {
            log.error("根据订单状态查询异常: ", e);
            return Result.error("根据订单状态查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据支付方式查询订单
     */
    @GetMapping("/payment-method/{paymentMethod}")
    public Result<List<Order>> getOrdersByPaymentMethod(@PathVariable String paymentMethod) {
        try {
            List<Order> orders = orderService.lambdaQuery()
                    .eq(Order::getPaymentMethod, paymentMethod)
                    .orderByDesc(Order::getOrderDate)
                    .list();
            return Result.success("查询成功", orders);
        } catch (Exception e) {
            log.error("根据支付方式查询订单异常: ", e);
            return Result.error("根据支付方式查询订单失败: " + e.getMessage());
        }
    }

    /**
     * 根据订单日期范围查询
     */
    @GetMapping("/date-range")
    public Result<List<Order>> getOrdersByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            List<Order> orders = orderService.lambdaQuery()
                    .between(Order::getOrderDate, startDate, endDate)
                    .orderByDesc(Order::getOrderDate)
                    .list();
            return Result.success("查询成功", orders);
        } catch (Exception e) {
            log.error("根据订单日期范围查询异常: ", e);
            return Result.error("根据订单日期范围查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据金额范围查询订单
     */
    @GetMapping("/amount-range")
    public Result<List<Order>> getOrdersByAmountRange(
            @RequestParam Double minAmount,
            @RequestParam Double maxAmount) {
        try {
            List<Order> orders = orderService.lambdaQuery()
                    .between(Order::getTotalAmount, minAmount, maxAmount)
                    .orderByDesc(Order::getTotalAmount)
                    .list();
            return Result.success("查询成功", orders);
        } catch (Exception e) {
            log.error("根据金额范围查询订单异常: ", e);
            return Result.error("根据金额范围查询订单失败: " + e.getMessage());
        }
    }

    // ==================== 复杂查询操作 ====================

    /**
     * 多条件组合查询
     */
    @GetMapping("/search")
    public Result<List<Order>> searchOrders(
            @RequestParam(required = false) Integer customerId,
            @RequestParam(required = false) Integer employeeId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(required = false) Double maxAmount) {
        try {
            LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();

            if (customerId != null) {
                queryWrapper.eq(Order::getCustomerId, customerId);
            }
            if (employeeId != null) {
                queryWrapper.eq(Order::getEmployeeId, employeeId);
            }
            if (status != null && !status.trim().isEmpty()) {
                queryWrapper.eq(Order::getStatus, status);
            }
            if (paymentMethod != null && !paymentMethod.trim().isEmpty()) {
                queryWrapper.eq(Order::getPaymentMethod, paymentMethod);
            }
            if (startDate != null && endDate != null) {
                queryWrapper.between(Order::getOrderDate, startDate, endDate);
            }
            if (minAmount != null) {
                queryWrapper.ge(Order::getTotalAmount, minAmount);
            }
            if (maxAmount != null) {
                queryWrapper.le(Order::getTotalAmount, maxAmount);
            }

            queryWrapper.orderByDesc(Order::getOrderDate);

            List<Order> orders = orderService.list(queryWrapper);
            return Result.success("查询成功", orders);
        } catch (Exception e) {
            log.error("多条件查询订单异常: ", e);
            return Result.error("多条件查询失败: " + e.getMessage());
        }
    }

    /**
     * 搜索订单（根据地址模糊搜索）
     */
    @GetMapping("/search/address")
    public Result<List<Order>> searchOrdersByAddress(@RequestParam String keyword) {
        try {
            List<Order> orders = orderService.lambdaQuery()
                    .like(Order::getShippingAddress, keyword)
                    .orderByDesc(Order::getOrderDate)
                    .list();
            return Result.success("查询成功", orders);
        } catch (Exception e) {
            log.error("根据地址搜索订单异常: ", e);
            return Result.error("根据地址搜索订单失败: " + e.getMessage());
        }
    }

    // ==================== 统计操作 ====================

    /**
     * 统计订单数量
     */
    @GetMapping("/count")
    public Result<Long> getOrderCount() {
        try {
            long count = orderService.count();
            return Result.success("统计成功", count);
        } catch (Exception e) {
            log.error("统计订单数量异常: ", e);
            return Result.error("统计订单数量失败: " + e.getMessage());
        }
    }

    /**
     * 按客户统计订单数量
     */
    @GetMapping("/count-by-customer")
    public Result<List<Object>> countByCustomer() {
        try {
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("customer_id, COUNT(*) as order_count, SUM(total_amount) as total_amount")
                    .groupBy("customer_id")
                    .orderByDesc("total_amount");

            List<Object> result = Collections.singletonList(orderService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按客户统计订单异常: ", e);
            return Result.error("按客户统计订单失败: " + e.getMessage());
        }
    }

    /**
     * 按员工统计订单数量
     */
    @GetMapping("/count-by-employee")
    public Result<List<Object>> countByEmployee() {
        try {
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("employee_id, COUNT(*) as order_count, SUM(total_amount) as total_amount")
                    .groupBy("employee_id")
                    .orderByDesc("total_amount");

            List<Object> result = Collections.singletonList(orderService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按员工统计订单异常: ", e);
            return Result.error("按员工统计订单失败: " + e.getMessage());
        }
    }

    /**
     * 按状态统计订单数量
     */
    @GetMapping("/count-by-status")
    public Result<List<Object>> countByStatus() {
        try {
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("status, COUNT(*) as order_count, SUM(total_amount) as total_amount")
                    .groupBy("status")
                    .orderByDesc("order_count");

            List<Object> result = Collections.singletonList(orderService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按状态统计订单异常: ", e);
            return Result.error("按状态统计订单失败: " + e.getMessage());
        }
    }

    /**
     * 按支付方式统计订单数量
     */
    @GetMapping("/count-by-payment")
    public Result<List<Object>> countByPaymentMethod() {
        try {
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("payment_method, COUNT(*) as order_count, SUM(total_amount) as total_amount")
                    .groupBy("payment_method")
                    .orderByDesc("order_count");

            List<Object> result = Collections.singletonList(orderService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按支付方式统计订单异常: ", e);
            return Result.error("按支付方式统计订单失败: " + e.getMessage());
        }
    }

    /**
     * 获取今日订单
     */
    @GetMapping("/today")
    public Result<List<Order>> getTodayOrders() {
        try {
            // 获取今天的开始和结束时间
            String today = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new Date());

            List<Order> orders = orderService.lambdaQuery()
                    .apply("DATE(order_date) = DATE('" + today + "')")
                    .orderByDesc(Order::getOrderDate)
                    .list();
            return Result.success("查询成功", orders);
        } catch (Exception e) {
            log.error("获取今日订单异常: ", e);
            return Result.error("获取今日订单失败: " + e.getMessage());
        }
    }

    /**
     * 获取最近订单
     */
    @GetMapping("/recent")
    public Result<List<Order>> getRecentOrders(@RequestParam(defaultValue = "10") Integer count) {
        try {
            List<Order> orders = orderService.lambdaQuery()
                    .orderByDesc(Order::getOrderDate)
                    .last("LIMIT " + count)
                    .list();
            return Result.success("查询成功", orders);
        } catch (Exception e) {
            log.error("获取最近订单异常: ", e);
            return Result.error("获取最近订单失败: " + e.getMessage());
        }
    }

    /**
     * 获取高价值订单（按金额排序）
     */
    @GetMapping("/top-value")
    public Result<List<Order>> getTopValueOrders(@RequestParam(defaultValue = "10") Integer topN) {
        try {
            List<Order> orders = orderService.lambdaQuery()
                    .orderByDesc(Order::getTotalAmount)
                    .last("LIMIT " + topN)
                    .list();
            return Result.success("查询成功", orders);
        } catch (Exception e) {
            log.error("获取高价值订单异常: ", e);
            return Result.error("获取高价值订单失败: " + e.getMessage());
        }
    }

    /**
     * 统计销售总额
     */
    @GetMapping("/total-sales")
    public Result<Double> getTotalSales() {
        try {
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("SUM(total_amount) as total_sales");

            List<Map<String, Object>> result = orderService.listMaps(queryWrapper);
            if (!result.isEmpty() && result.get(0).get("total_sales") != null) {
                double totalSales = ((Number) result.get(0).get("total_sales")).doubleValue();
                totalSales = Math.round(totalSales * 100.0) / 100.0;
                return Result.success("统计成功", totalSales);
            } else {
                return Result.success("统计成功", 0.0);
            }
        } catch (Exception e) {
            log.error("统计销售总额异常: ", e);
            return Result.error("统计销售总额失败: " + e.getMessage());
        }
    }

    /**
     * 按日期统计销售额
     */
    @GetMapping("/daily-sales")
    public Result<List<Object>> getDailySales(@RequestParam String startDate, @RequestParam String endDate) {
        try {
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("DATE(order_date) as order_date, COUNT(*) as order_count, SUM(total_amount) as daily_sales")
                    .between("order_date", startDate, endDate)
                    .groupBy("DATE(order_date)")
                    .orderByAsc("DATE(order_date)");

            List<Object> result = Collections.singletonList(orderService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按日期统计销售额异常: ", e);
            return Result.error("按日期统计销售额失败: " + e.getMessage());
        }
    }
}