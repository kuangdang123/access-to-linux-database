package com.example.accesstolinuxdatabase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accesstolinuxdatabase.common.Result;
import com.example.accesstolinuxdatabase.entity.OrderItem;
import com.example.accesstolinuxdatabase.service.OrderItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 订单项管理控制器
 */
@RestController
@RequestMapping("/api/order-items")
@Slf4j
@CrossOrigin(origins = "*")
public class OrderItemController {

    @Autowired
    private OrderItemService orderItemService;

    // ==================== 新增操作 ====================

    /**
     * 新增订单项
     */
    @PostMapping
    public Result<OrderItem> createOrderItem(@RequestBody OrderItem orderItem) {
        try {
            // 参数验证
            if (orderItem.getOrderId() <= 0) {
                return Result.paramError("订单ID不能为空");
            }
            if (orderItem.getProductId() <= 0) {
                return Result.paramError("商品ID不能为空");
            }
            if (orderItem.getQuantity() <= 0) {
                return Result.paramError("商品数量必须大于0");
            }
            if (orderItem.getUnitPrice() < 0) {
                return Result.paramError("单价不能为负数");
            }
            if (orderItem.getDiscount() < 0) {
                return Result.paramError("折扣不能为负数");
            }

            // 计算小计金额
            if (orderItem.getSubtotal() == 0) {
                double subtotal = orderItem.getUnitPrice() * orderItem.getQuantity() * (1 - orderItem.getDiscount());
                orderItem.setSubtotal(Math.round(subtotal * 100.0) / 100.0); // 保留两位小数
            }

            // 设置创建时间
            if (orderItem.getCreatedAt() == null) {
                orderItem.setCreatedAt(new Date());
            }

            boolean success = orderItemService.save(orderItem);
            if (success) {
                log.info("新增订单项成功: 订单ID={}, 商品ID={}", orderItem.getOrderId(), orderItem.getProductId());
                return Result.success("订单项创建成功", orderItem);
            } else {
                return Result.error("订单项创建失败");
            }
        } catch (Exception e) {
            log.error("新增订单项异常: ", e);
            return Result.error("新增订单项失败: " + e.getMessage());
        }
    }

    /**
     * 批量新增订单项
     */
    @PostMapping("/batch")
    public Result<Boolean> createOrderItems(@RequestBody List<OrderItem> orderItems) {
        try {
            Date now = new Date();
            orderItems.forEach(orderItem -> {
                // 计算小计金额
                if (orderItem.getSubtotal() == 0) {
                    double subtotal = orderItem.getUnitPrice() * orderItem.getQuantity() * (1 - orderItem.getDiscount());
                    orderItem.setSubtotal(Math.round(subtotal * 100.0) / 100.0);
                }
                // 设置创建时间
                if (orderItem.getCreatedAt() == null) {
                    orderItem.setCreatedAt(now);
                }
            });

            boolean success = orderItemService.saveBatch(orderItems);
            if (success) {
                log.info("批量新增订单项成功，数量: {}", orderItems.size());
                return Result.success("批量创建订单项成功", true);
            } else {
                return Result.error("批量创建订单项失败");
            }
        } catch (Exception e) {
            log.error("批量新增订单项异常: ", e);
            return Result.error("批量新增订单项失败: " + e.getMessage());
        }
    }

    // ==================== 删除操作 ====================

    /**
     * 根据ID删除订单项
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteOrderItem(@PathVariable Integer id) {
        try {
            boolean success = orderItemService.removeById(id);
            if (success) {
                log.info("删除订单项成功: ID={}", id);
                return Result.success("订单项删除成功", true);
            } else {
                return Result.error("订单项不存在或删除失败");
            }
        } catch (Exception e) {
            log.error("删除订单项异常: ", e);
            return Result.error("删除订单项失败: " + e.getMessage());
        }
    }

    /**
     * 根据订单ID删除所有订单项
     */
    @DeleteMapping("/order/{orderId}")
    public Result<Boolean> deleteOrderItemsByOrderId(@PathVariable Integer orderId) {
        try {
            boolean success = orderItemService.remove(
                    new LambdaQueryWrapper<OrderItem>()
                            .eq(OrderItem::getOrderId, orderId)
            );
            if (success) {
                log.info("删除订单项成功: 订单ID={}", orderId);
                return Result.success("订单项删除成功", true);
            } else {
                return Result.error("订单项不存在或删除失败");
            }
        } catch (Exception e) {
            log.error("根据订单ID删除订单项异常: ", e);
            return Result.error("根据订单ID删除订单项失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除订单项
     */
    @DeleteMapping("/batch")
    public Result<Boolean> deleteOrderItems(@RequestBody List<Integer> ids) {
        try {
            boolean success = orderItemService.removeByIds(ids);
            if (success) {
                log.info("批量删除订单项成功，数量: {}", ids.size());
                return Result.success("批量删除订单项成功", true);
            } else {
                return Result.error("批量删除订单项失败");
            }
        } catch (Exception e) {
            log.error("批量删除订单项异常: ", e);
            return Result.error("批量删除订单项失败: " + e.getMessage());
        }
    }

    // ==================== 更新操作 ====================

    /**
     * 根据ID更新订单项信息
     */
    @PutMapping("/{id}")
    public Result<OrderItem> updateOrderItem(@PathVariable Integer id, @RequestBody OrderItem orderItem) {
        try {
            // 参数验证
            if (orderItem.getQuantity() <= 0) {
                return Result.paramError("商品数量必须大于0");
            }
            if (orderItem.getUnitPrice() < 0) {
                return Result.paramError("单价不能为负数");
            }
            if (orderItem.getDiscount() < 0) {
                return Result.paramError("折扣不能为负数");
            }

            // 重新计算小计金额
            double subtotal = orderItem.getUnitPrice() * orderItem.getQuantity() * (1 - orderItem.getDiscount());
            orderItem.setSubtotal(Math.round(subtotal * 100.0) / 100.0);

            orderItem.setOrderItemId(id);
            boolean success = orderItemService.updateById(orderItem);
            if (success) {
                log.info("更新订单项成功: ID={}", id);
                OrderItem updatedOrderItem = orderItemService.getById(id);
                return Result.success("订单项更新成功", updatedOrderItem);
            } else {
                return Result.error("订单项不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("更新订单项异常: ", e);
            return Result.error("更新订单项失败: " + e.getMessage());
        }
    }

    /**
     * 部分更新订单项信息
     */
    @PatchMapping("/{id}")
    public Result<OrderItem> partialUpdateOrderItem(@PathVariable Integer id, @RequestBody OrderItem orderItem) {
        try {
            orderItem.setOrderItemId(id);

            // 如果更新了数量、单价或折扣，重新计算小计
            if (orderItem.getQuantity() > 0 || orderItem.getUnitPrice() > 0 || orderItem.getDiscount() > 0) {
                OrderItem existingItem = orderItemService.getById(id);
                if (existingItem != null) {
                    int quantity = orderItem.getQuantity() > 0 ? orderItem.getQuantity() : existingItem.getQuantity();
                    double unitPrice = orderItem.getUnitPrice() > 0 ? orderItem.getUnitPrice() : existingItem.getUnitPrice();
                    double discount = orderItem.getDiscount() > 0 ? orderItem.getDiscount() : existingItem.getDiscount();

                    double subtotal = unitPrice * quantity * (1 - discount);
                    orderItem.setSubtotal(Math.round(subtotal * 100.0) / 100.0);
                }
            }

            boolean success = orderItemService.updateById(orderItem);
            if (success) {
                log.info("部分更新订单项成功: ID={}", id);
                OrderItem updatedOrderItem = orderItemService.getById(id);
                return Result.success("订单项更新成功", updatedOrderItem);
            } else {
                return Result.error("订单项不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("部分更新订单项异常: ", e);
            return Result.error("部分更新订单项失败: " + e.getMessage());
        }
    }

    /**
     * 更新订单项数量
     */
    @PatchMapping("/{id}/quantity")
    public Result<OrderItem> updateOrderItemQuantity(@PathVariable Integer id, @RequestParam Integer quantity) {
        try {
            if (quantity <= 0) {
                return Result.paramError("商品数量必须大于0");
            }

            OrderItem orderItem = orderItemService.getById(id);
            if (orderItem == null) {
                return Result.notFound("订单项不存在");
            }

            orderItem.setQuantity(quantity);
            // 重新计算小计
            double subtotal = orderItem.getUnitPrice() * quantity * (1 - orderItem.getDiscount());
            orderItem.setSubtotal(Math.round(subtotal * 100.0) / 100.0);

            boolean success = orderItemService.updateById(orderItem);
            if (success) {
                log.info("更新订单项数量成功: ID={}, 数量={}", id, quantity);
                return Result.success("订单项数量更新成功", orderItem);
            } else {
                return Result.error("订单项数量更新失败");
            }
        } catch (Exception e) {
            log.error("更新订单项数量异常: ", e);
            return Result.error("更新订单项数量失败: " + e.getMessage());
        }
    }

    // ==================== 查询操作 ====================

    /**
     * 根据ID查询订单项
     */
    @GetMapping("/{id}")
    public Result<OrderItem> getOrderItemById(@PathVariable Integer id) {
        try {
            OrderItem orderItem = orderItemService.getById(id);
            if (orderItem != null) {
                return Result.success("查询成功", orderItem);
            } else {
                return Result.notFound("订单项不存在");
            }
        } catch (Exception e) {
            log.error("查询订单项异常: ", e);
            return Result.error("查询订单项失败: " + e.getMessage());
        }
    }

    /**
     * 查询所有订单项
     */
    @GetMapping
    public Result<List<OrderItem>> getAllOrderItems() {
        try {
            List<OrderItem> orderItems = orderItemService.list();
            return Result.success("查询成功", orderItems);
        } catch (Exception e) {
            log.error("查询所有订单项异常: ", e);
            return Result.error("查询订单项列表失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询订单项
     */
    @GetMapping("/page")
    public Result<IPage<OrderItem>> getOrderItemsByPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Page<OrderItem> page = new Page<>(current, size);
            IPage<OrderItem> orderItemPage = orderItemService.page(page);
            return Result.success("分页查询成功", orderItemPage);
        } catch (Exception e) {
            log.error("分页查询订单项异常: ", e);
            return Result.error("分页查询失败: " + e.getMessage());
        }
    }

    // ==================== 根据字段查询操作 ====================

    /**
     * 根据订单ID查询订单项
     */
    @GetMapping("/order/{orderId}")
    public Result<List<OrderItem>> getOrderItemsByOrderId(@PathVariable Integer orderId) {
        try {
            List<OrderItem> orderItems = orderItemService.lambdaQuery()
                    .eq(OrderItem::getOrderId, orderId)
                    .orderByAsc(OrderItem::getOrderItemId)
                    .list();
            return Result.success("查询成功", orderItems);
        } catch (Exception e) {
            log.error("根据订单ID查询订单项异常: ", e);
            return Result.error("根据订单ID查询订单项失败: " + e.getMessage());
        }
    }

    /**
     * 根据商品ID查询订单项
     */
    @GetMapping("/product/{productId}")
    public Result<List<OrderItem>> getOrderItemsByProductId(@PathVariable Integer productId) {
        try {
            List<OrderItem> orderItems = orderItemService.lambdaQuery()
                    .eq(OrderItem::getProductId, productId)
                    .orderByDesc(OrderItem::getCreatedAt)
                    .list();
            return Result.success("查询成功", orderItems);
        } catch (Exception e) {
            log.error("根据商品ID查询订单项异常: ", e);
            return Result.error("根据商品ID查询订单项失败: " + e.getMessage());
        }
    }

    /**
     * 根据数量范围查询订单项
     */
    @GetMapping("/quantity-range")
    public Result<List<OrderItem>> getOrderItemsByQuantityRange(
            @RequestParam Integer minQuantity,
            @RequestParam Integer maxQuantity) {
        try {
            List<OrderItem> orderItems = orderItemService.lambdaQuery()
                    .between(OrderItem::getQuantity, minQuantity, maxQuantity)
                    .orderByDesc(OrderItem::getQuantity)
                    .list();
            return Result.success("查询成功", orderItems);
        } catch (Exception e) {
            log.error("根据数量范围查询订单项异常: ", e);
            return Result.error("根据数量范围查询订单项失败: " + e.getMessage());
        }
    }

    /**
     * 根据单价范围查询订单项
     */
    @GetMapping("/price-range")
    public Result<List<OrderItem>> getOrderItemsByPriceRange(
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice) {
        try {
            List<OrderItem> orderItems = orderItemService.lambdaQuery()
                    .between(OrderItem::getUnitPrice, minPrice, maxPrice)
                    .orderByDesc(OrderItem::getUnitPrice)
                    .list();
            return Result.success("查询成功", orderItems);
        } catch (Exception e) {
            log.error("根据单价范围查询订单项异常: ", e);
            return Result.error("根据单价范围查询订单项失败: " + e.getMessage());
        }
    }

    /**
     * 根据小计金额范围查询订单项
     */
    @GetMapping("/subtotal-range")
    public Result<List<OrderItem>> getOrderItemsBySubtotalRange(
            @RequestParam Double minSubtotal,
            @RequestParam Double maxSubtotal) {
        try {
            List<OrderItem> orderItems = orderItemService.lambdaQuery()
                    .between(OrderItem::getSubtotal, minSubtotal, maxSubtotal)
                    .orderByDesc(OrderItem::getSubtotal)
                    .list();
            return Result.success("查询成功", orderItems);
        } catch (Exception e) {
            log.error("根据小计金额范围查询订单项异常: ", e);
            return Result.error("根据小计金额范围查询订单项失败: " + e.getMessage());
        }
    }

    // ==================== 复杂查询操作 ====================

    /**
     * 多条件组合查询
     */
    @GetMapping("/search")
    public Result<List<OrderItem>> searchOrderItems(
            @RequestParam(required = false) Integer orderId,
            @RequestParam(required = false) Integer productId,
            @RequestParam(required = false) Integer minQuantity,
            @RequestParam(required = false) Integer maxQuantity,
            @RequestParam(required = false) Double minSubtotal,
            @RequestParam(required = false) Double maxSubtotal) {
        try {
            LambdaQueryWrapper<OrderItem> queryWrapper = new LambdaQueryWrapper<>();

            if (orderId != null) {
                queryWrapper.eq(OrderItem::getOrderId, orderId);
            }
            if (productId != null) {
                queryWrapper.eq(OrderItem::getProductId, productId);
            }
            if (minQuantity != null) {
                queryWrapper.ge(OrderItem::getQuantity, minQuantity);
            }
            if (maxQuantity != null) {
                queryWrapper.le(OrderItem::getQuantity, maxQuantity);
            }
            if (minSubtotal != null) {
                queryWrapper.ge(OrderItem::getSubtotal, minSubtotal);
            }
            if (maxSubtotal != null) {
                queryWrapper.le(OrderItem::getSubtotal, maxSubtotal);
            }

            queryWrapper.orderByDesc(OrderItem::getCreatedAt);

            List<OrderItem> orderItems = orderItemService.list(queryWrapper);
            return Result.success("查询成功", orderItems);
        } catch (Exception e) {
            log.error("多条件查询订单项异常: ", e);
            return Result.error("多条件查询失败: " + e.getMessage());
        }
    }

    // ==================== 统计操作 ====================

    /**
     * 统计订单项数量
     */
    @GetMapping("/count")
    public Result<Long> getOrderItemCount() {
        try {
            long count = orderItemService.count();
            return Result.success("统计成功", count);
        } catch (Exception e) {
            log.error("统计订单项数量异常: ", e);
            return Result.error("统计订单项数量失败: " + e.getMessage());
        }
    }

    /**
     * 根据订单ID统计订单项数量
     */
    @GetMapping("/count-by-order/{orderId}")
    public Result<Long> getOrderItemCountByOrderId(@PathVariable Integer orderId) {
        try {
            long count = orderItemService.lambdaQuery()
                    .eq(OrderItem::getOrderId, orderId)
                    .count();
            return Result.success("统计成功", count);
        } catch (Exception e) {
            log.error("根据订单ID统计订单项数量异常: ", e);
            return Result.error("根据订单ID统计订单项数量失败: " + e.getMessage());
        }
    }

    /**
     * 根据商品ID统计订单项数量
     */
    @GetMapping("/count-by-product/{productId}")
    public Result<Long> getOrderItemCountByProductId(@PathVariable Integer productId) {
        try {
            long count = orderItemService.lambdaQuery()
                    .eq(OrderItem::getProductId, productId)
                    .count();
            return Result.success("统计成功", count);
        } catch (Exception e) {
            log.error("根据商品ID统计订单项数量异常: ", e);
            return Result.error("根据商品ID统计订单项数量失败: " + e.getMessage());
        }
    }

    /**
     * 统计订单总金额
     */
    @GetMapping("/order/{orderId}/total-amount")
    public Result<Double> getOrderTotalAmount(@PathVariable Integer orderId) {
        try {
            List<OrderItem> orderItems = orderItemService.lambdaQuery()
                    .eq(OrderItem::getOrderId, orderId)
                    .list();

            double totalAmount = orderItems.stream()
                    .mapToDouble(OrderItem::getSubtotal)
                    .sum();

            totalAmount = Math.round(totalAmount * 100.0) / 100.0; // 保留两位小数

            return Result.success("统计成功", totalAmount);
        } catch (Exception e) {
            log.error("统计订单总金额异常: ", e);
            return Result.error("统计订单总金额失败: " + e.getMessage());
        }
    }

    /**
     * 统计商品销售总量
     */
    @GetMapping("/product/{productId}/total-sales")
    public Result<Map<String, Object>> getProductTotalSales(@PathVariable Integer productId) {
        try {
            List<OrderItem> orderItems = orderItemService.lambdaQuery()
                    .eq(OrderItem::getProductId, productId)
                    .list();

            int totalQuantity = orderItems.stream()
                    .mapToInt(OrderItem::getQuantity)
                    .sum();

            double totalAmount = orderItems.stream()
                    .mapToDouble(OrderItem::getSubtotal)
                    .sum();
            totalAmount = Math.round(totalAmount * 100.0) / 100.0;

            Map<String, Object> result = Map.of(
                    "productId", productId,
                    "totalQuantity", totalQuantity,
                    "totalAmount", totalAmount,
                    "orderCount", orderItems.size()
            );

            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("统计商品销售总量异常: ", e);
            return Result.error("统计商品销售总量失败: " + e.getMessage());
        }
    }

    /**
     * 获取热销商品（按销售数量排序）
     */
    @GetMapping("/top-selling-products")
    public Result<List<Object>> getTopSellingProducts(@RequestParam(defaultValue = "10") Integer topN) {
        try {
            QueryWrapper<OrderItem> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("product_id, SUM(quantity) as total_quantity, SUM(subtotal) as total_amount")
                    .groupBy("product_id")
                    .orderByDesc("total_quantity")
                    .last("LIMIT " + topN);

            List<Object> result = Collections.singletonList(orderItemService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("获取热销商品异常: ", e);
            return Result.error("获取热销商品失败: " + e.getMessage());
        }
    }

    /**
     * 获取高价值订单项（按小计金额排序）
     */
    @GetMapping("/top-value-items")
    public Result<List<OrderItem>> getTopValueOrderItems(@RequestParam(defaultValue = "10") Integer topN) {
        try {
            List<OrderItem> orderItems = orderItemService.lambdaQuery()
                    .orderByDesc(OrderItem::getSubtotal)
                    .last("LIMIT " + topN)
                    .list();
            return Result.success("查询成功", orderItems);
        } catch (Exception e) {
            log.error("获取高价值订单项异常: ", e);
            return Result.error("获取高价值订单项失败: " + e.getMessage());
        }
    }
}