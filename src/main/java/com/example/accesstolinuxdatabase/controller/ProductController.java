package com.example.accesstolinuxdatabase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accesstolinuxdatabase.common.Result;
import com.example.accesstolinuxdatabase.entity.Product;
import com.example.accesstolinuxdatabase.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 产品管理控制器
 */
@RestController
@RequestMapping("/api/products")
@Slf4j
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    // ==================== 新增操作 ====================

    /**
     * 新增产品
     */
    @PostMapping
    public Result<Product> createProduct(@RequestBody Product product) {
        try {
            // 参数验证
            if (product.getProductName() == null || product.getProductName().trim().isEmpty()) {
                return Result.paramError("产品名称不能为空");
            }
            if (product.getCategoryId() <= 0) {
                return Result.paramError("分类ID不能为空");
            }
            if (product.getPrice() < 0) {
                return Result.paramError("价格不能为负数");
            }
            if (product.getStockQuantity() < 0) {
                return Result.paramError("库存数量不能为负数");
            }
            if (product.getSku() == null || product.getSku().trim().isEmpty()) {
                return Result.paramError("SKU不能为空");
            }

            // 检查SKU是否已存在
            boolean skuExists = productService.lambdaQuery()
                    .eq(Product::getSku, product.getSku())
                    .exists();

            if (skuExists) {
                return Result.error("SKU已存在");
            }

            // 设置默认值
            if (product.getIs_active() == 0) {
                product.setIs_active(1); // 默认激活状态
            }
            if (product.getCreatedAt() == null) {
                product.setCreatedAt(new Date());
            }

            boolean success = productService.save(product);
            if (success) {
                log.info("新增产品成功: {} - {}", product.getSku(), product.getProductName());
                return Result.success("产品创建成功", product);
            } else {
                return Result.error("产品创建失败");
            }
        } catch (Exception e) {
            log.error("新增产品异常: ", e);
            return Result.error("新增产品失败: " + e.getMessage());
        }
    }

    /**
     * 批量新增产品
     */
    @PostMapping("/batch")
    public Result<Boolean> createProducts(@RequestBody List<Product> products) {
        try {
            Date now = new Date();
            products.forEach(product -> {
                if (product.getIs_active() == 0) {
                    product.setIs_active(1);
                }
                if (product.getCreatedAt() == null) {
                    product.setCreatedAt(now);
                }
            });

            boolean success = productService.saveBatch(products);
            if (success) {
                log.info("批量新增产品成功，数量: {}", products.size());
                return Result.success("批量创建产品成功", true);
            } else {
                return Result.error("批量创建产品失败");
            }
        } catch (Exception e) {
            log.error("批量新增产品异常: ", e);
            return Result.error("批量新增产品失败: " + e.getMessage());
        }
    }

    // ==================== 删除操作 ====================

    /**
     * 根据ID删除产品（逻辑删除，设置为非激活状态）
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteProduct(@PathVariable Integer id) {
        try {
            Product product = new Product();
            product.setProduct_id(id);
            product.setIs_active(0); // 设置为非激活状态

            boolean success = productService.updateById(product);
            if (success) {
                log.info("删除产品成功: ID={}", id);
                return Result.success("产品删除成功", true);
            } else {
                return Result.error("产品不存在或删除失败");
            }
        } catch (Exception e) {
            log.error("删除产品异常: ", e);
            return Result.error("删除产品失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除产品（逻辑删除）
     */
    @DeleteMapping("/batch")
    public Result<Boolean> deleteProducts(@RequestBody List<Integer> ids) {
        try {
            List<Product> updateList = ids.stream().map(id -> {
                Product product = new Product();
                product.setProduct_id(id);
                product.setIs_active(0);
                return product;
            }).toList();

            boolean success = productService.updateBatchById(updateList);
            if (success) {
                log.info("批量删除产品成功，数量: {}", ids.size());
                return Result.success("批量删除产品成功", true);
            } else {
                return Result.error("批量删除产品失败");
            }
        } catch (Exception e) {
            log.error("批量删除产品异常: ", e);
            return Result.error("批量删除产品失败: " + e.getMessage());
        }
    }

    // ==================== 更新操作 ====================

    /**
     * 根据ID更新产品信息
     */
    @PutMapping("/{id}")
    public Result<Product> updateProduct(@PathVariable Integer id, @RequestBody Product product) {
        try {
            // 参数验证
            if (product.getPrice() != null && product.getPrice() < 0) {
                return Result.paramError("价格不能为负数");
            }
            if (product.getStockQuantity() != null && product.getStockQuantity() < 0) {
                return Result.paramError("库存数量不能为负数");
            }

            // 检查SKU是否重复（排除自身）
            if (product.getSku() != null) {
                boolean skuExists = productService.lambdaQuery()
                        .eq(Product::getSku, product.getSku())
                        .ne(Product::getProduct_id, id)
                        .exists();

                if (skuExists) {
                    return Result.error("SKU已存在");
                }
            }

            product.setProduct_id(id);
            boolean success = productService.updateById(product);
            if (success) {
                log.info("更新产品成功: ID={}", id);
                Product updatedProduct = productService.getById(id);
                return Result.success("产品更新成功", updatedProduct);
            } else {
                return Result.error("产品不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("更新产品异常: ", e);
            return Result.error("更新产品失败: " + e.getMessage());
        }
    }

    /**
     * 部分更新产品信息
     */
    @PatchMapping("/{id}")
    public Result<Product> partialUpdateProduct(@PathVariable Integer id, @RequestBody Product product) {
        try {
            // 检查SKU是否重复
            if (product.getSku() != null) {
                boolean skuExists = productService.lambdaQuery()
                        .eq(Product::getSku, product.getSku())
                        .ne(Product::getProduct_id, id)
                        .exists();

                if (skuExists) {
                    return Result.error("SKU已存在");
                }
            }

            product.setProduct_id(id);
            boolean success = productService.updateById(product);
            if (success) {
                log.info("部分更新产品成功: ID={}", id);
                Product updatedProduct = productService.getById(id);
                return Result.success("产品更新成功", updatedProduct);
            } else {
                return Result.error("产品不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("部分更新产品异常: ", e);
            return Result.error("部分更新产品失败: " + e.getMessage());
        }
    }

    /**
     * 更新产品状态
     */
    @PatchMapping("/{id}/status")
    public Result<Product> updateProductStatus(@PathVariable Integer id, @RequestParam Integer isActive) {
        try {
            Product product = new Product();
            product.setProduct_id(id);
            product.setIs_active(isActive);

            boolean success = productService.updateById(product);
            if (success) {
                log.info("更新产品状态成功: ID={}, Status={}", id, isActive);
                Product updatedProduct = productService.getById(id);
                return Result.success("产品状态更新成功", updatedProduct);
            } else {
                return Result.error("产品不存在或状态更新失败");
            }
        } catch (Exception e) {
            log.error("更新产品状态异常: ", e);
            return Result.error("更新产品状态失败: " + e.getMessage());
        }
    }

    /**
     * 更新产品库存
     */
    @PatchMapping("/{id}/stock")
    public Result<Product> updateProductStock(@PathVariable Integer id, @RequestParam Integer stockQuantity) {
        try {
            if (stockQuantity < 0) {
                return Result.paramError("库存数量不能为负数");
            }

            Product product = new Product();
            product.setProduct_id(id);
            product.setStockQuantity(stockQuantity);

            boolean success = productService.updateById(product);
            if (success) {
                log.info("更新产品库存成功: ID={}, Stock={}", id, stockQuantity);
                Product updatedProduct = productService.getById(id);
                return Result.success("产品库存更新成功", updatedProduct);
            } else {
                return Result.error("产品不存在或库存更新失败");
            }
        } catch (Exception e) {
            log.error("更新产品库存异常: ", e);
            return Result.error("更新产品库存失败: " + e.getMessage());
        }
    }

    /**
     * 调整产品库存（增加或减少）
     */
    @PatchMapping("/{id}/stock/adjust")
    public Result<Product> adjustProductStock(@PathVariable Integer id, @RequestParam Integer quantity) {
        try {
            Product product = productService.getById(id);
            if (product == null) {
                return Result.notFound("产品不存在");
            }

            int newStock = product.getStockQuantity() + quantity;
            if (newStock < 0) {
                return Result.error("库存不足，无法减少");
            }

            product.setStockQuantity(newStock);
            boolean success = productService.updateById(product);
            if (success) {
                log.info("调整产品库存成功: ID={}, 调整数量={}, 新库存={}", id, quantity, newStock);
                return Result.success("产品库存调整成功", product);
            } else {
                return Result.error("产品库存调整失败");
            }
        } catch (Exception e) {
            log.error("调整产品库存异常: ", e);
            return Result.error("调整产品库存失败: " + e.getMessage());
        }
    }

    /**
     * 更新产品价格
     */
    @PatchMapping("/{id}/price")
    public Result<Product> updateProductPrice(@PathVariable Integer id, @RequestParam Double price) {
        try {
            if (price < 0) {
                return Result.paramError("价格不能为负数");
            }

            Product product = new Product();
            product.setProduct_id(id);
            product.setPrice(price);

            boolean success = productService.updateById(product);
            if (success) {
                log.info("更新产品价格成功: ID={}, Price={}", id, price);
                Product updatedProduct = productService.getById(id);
                return Result.success("产品价格更新成功", updatedProduct);
            } else {
                return Result.error("产品不存在或价格更新失败");
            }
        } catch (Exception e) {
            log.error("更新产品价格异常: ", e);
            return Result.error("更新产品价格失败: " + e.getMessage());
        }
    }

    // ==================== 查询操作 ====================

    /**
     * 根据ID查询产品
     */
    @GetMapping("/{id}")
    public Result<Product> getProductById(@PathVariable Integer id) {
        try {
            Product product = productService.getById(id);
            if (product != null) {
                return Result.success("查询成功", product);
            } else {
                return Result.notFound("产品不存在");
            }
        } catch (Exception e) {
            log.error("查询产品异常: ", e);
            return Result.error("查询产品失败: " + e.getMessage());
        }
    }

    /**
     * 查询所有产品
     */
    @GetMapping
    public Result<List<Product>> getAllProducts() {
        try {
            List<Product> products = productService.list();
            return Result.success("查询成功", products);
        } catch (Exception e) {
            log.error("查询所有产品异常: ", e);
            return Result.error("查询产品列表失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询产品
     */
    @GetMapping("/page")
    public Result<IPage<Product>> getProductsByPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Page<Product> page = new Page<>(current, size);
            IPage<Product> productPage = productService.page(page);
            return Result.success("分页查询成功", productPage);
        } catch (Exception e) {
            log.error("分页查询产品异常: ", e);
            return Result.error("分页查询失败: " + e.getMessage());
        }
    }

    // ==================== 根据字段查询操作 ====================

    /**
     * 根据产品名称查询
     */
    @GetMapping("/name/{productName}")
    public Result<List<Product>> getProductsByName(@PathVariable String productName) {
        try {
            List<Product> products = productService.lambdaQuery()
                    .like(Product::getProductName, productName)
                    .list();
            return Result.success("查询成功", products);
        } catch (Exception e) {
            log.error("根据产品名称查询异常: ", e);
            return Result.error("根据产品名称查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据分类ID查询产品
     */
    @GetMapping("/category/{categoryId}")
    public Result<List<Product>> getProductsByCategoryId(@PathVariable Integer categoryId) {
        try {
            List<Product> products = productService.lambdaQuery()
                    .eq(Product::getCategoryId, categoryId)
                    .list();
            return Result.success("查询成功", products);
        } catch (Exception e) {
            log.error("根据分类ID查询产品异常: ", e);
            return Result.error("根据分类ID查询产品失败: " + e.getMessage());
        }
    }

    /**
     * 根据SKU查询产品
     */
    @GetMapping("/sku/{sku}")
    public Result<Product> getProductBySku(@PathVariable String sku) {
        try {
            Product product = productService.lambdaQuery()
                    .eq(Product::getSku, sku)
                    .one();

            if (product != null) {
                return Result.success("查询成功", product);
            } else {
                return Result.notFound("产品不存在");
            }
        } catch (Exception e) {
            log.error("根据SKU查询产品异常: ", e);
            return Result.error("根据SKU查询产品失败: " + e.getMessage());
        }
    }

    /**
     * 根据状态查询产品
     */
    @GetMapping("/status/{isActive}")
    public Result<List<Product>> getProductsByStatus(@PathVariable Integer isActive) {
        try {
            List<Product> products = productService.lambdaQuery()
                    .eq(Product::getIs_active, isActive)
                    .list();
            return Result.success("查询成功", products);
        } catch (Exception e) {
            log.error("根据状态查询产品异常: ", e);
            return Result.error("根据状态查询产品失败: " + e.getMessage());
        }
    }

    /**
     * 根据价格范围查询产品
     */
    @GetMapping("/price-range")
    public Result<List<Product>> getProductsByPriceRange(
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice) {
        try {
            List<Product> products = productService.lambdaQuery()
                    .between(Product::getPrice, minPrice, maxPrice)
                    .list();
            return Result.success("查询成功", products);
        } catch (Exception e) {
            log.error("根据价格范围查询产品异常: ", e);
            return Result.error("根据价格范围查询产品失败: " + e.getMessage());
        }
    }

    /**
     * 根据库存范围查询产品
     */
    @GetMapping("/stock-range")
    public Result<List<Product>> getProductsByStockRange(
            @RequestParam Integer minStock,
            @RequestParam Integer maxStock) {
        try {
            List<Product> products = productService.lambdaQuery()
                    .between(Product::getStockQuantity, minStock, maxStock)
                    .list();
            return Result.success("查询成功", products);
        } catch (Exception e) {
            log.error("根据库存范围查询产品异常: ", e);
            return Result.error("根据库存范围查询产品失败: " + e.getMessage());
        }
    }

    // ==================== 复杂查询操作 ====================

    /**
     * 多条件组合查询
     */
    @GetMapping("/search")
    public Result<List<Product>> searchProducts(
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer isActive,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Integer minStock,
            @RequestParam(required = false) Integer maxStock) {
        try {
            LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();

            if (productName != null && !productName.trim().isEmpty()) {
                queryWrapper.like(Product::getProductName, productName);
            }
            if (categoryId != null) {
                queryWrapper.eq(Product::getCategoryId, categoryId);
            }
            if (isActive != null) {
                queryWrapper.eq(Product::getIs_active, isActive);
            }
            if (minPrice != null) {
                queryWrapper.ge(Product::getPrice, minPrice);
            }
            if (maxPrice != null) {
                queryWrapper.le(Product::getPrice, maxPrice);
            }
            if (minStock != null) {
                queryWrapper.ge(Product::getStockQuantity, minStock);
            }
            if (maxStock != null) {
                queryWrapper.le(Product::getStockQuantity, maxStock);
            }

            queryWrapper.orderByDesc(Product::getCreatedAt);

            List<Product> products = productService.list(queryWrapper);
            return Result.success("查询成功", products);
        } catch (Exception e) {
            log.error("多条件查询产品异常: ", e);
            return Result.error("多条件查询失败: " + e.getMessage());
        }
    }

    /**
     * 模糊搜索产品名称或描述
     */
    @GetMapping("/search/keyword")
    public Result<List<Product>> searchByKeyword(@RequestParam String keyword) {
        try {
            List<Product> products = productService.lambdaQuery()
                    .like(Product::getProductName, keyword)
                    .or()
                    .like(Product::getDescription, keyword)
                    .or()
                    .like(Product::getSku, keyword)
                    .list();
            return Result.success("查询成功", products);
        } catch (Exception e) {
            log.error("关键字搜索产品异常: ", e);
            return Result.error("关键字搜索失败: " + e.getMessage());
        }
    }

    /**
     * 获取库存不足的产品
     */
    @GetMapping("/low-stock")
    public Result<List<Product>> getLowStockProducts(@RequestParam(defaultValue = "10") Integer threshold) {
        try {
            List<Product> products = productService.lambdaQuery()
                    .le(Product::getStockQuantity, threshold)
                    .eq(Product::getIs_active, 1) // 只查询激活的产品
                    .orderByAsc(Product::getStockQuantity)
                    .list();
            return Result.success("查询成功", products);
        } catch (Exception e) {
            log.error("获取库存不足产品异常: ", e);
            return Result.error("获取库存不足产品失败: " + e.getMessage());
        }
    }

    /**
     * 获取最新上架的产品
     */
    @GetMapping("/new-arrivals")
    public Result<List<Product>> getNewArrivals(@RequestParam(defaultValue = "10") Integer count) {
        try {
            List<Product> products = productService.lambdaQuery()
                    .eq(Product::getIs_active, 1)
                    .orderByDesc(Product::getCreatedAt)
                    .last("LIMIT " + count)
                    .list();
            return Result.success("查询成功", products);
        } catch (Exception e) {
            log.error("获取最新上架产品异常: ", e);
            return Result.error("获取最新上架产品失败: " + e.getMessage());
        }
    }

    /**
     * 获取热销产品（按订单数量排序，需要关联订单项表）
     */
    @GetMapping("/hot-sales")
    public Result<List<Product>> getHotSales(@RequestParam(defaultValue = "10") Integer topN) {
        try {
            // 这里需要关联订单项表进行统计
            // 简单实现：按创建时间排序
            List<Product> products = productService.lambdaQuery()
                    .eq(Product::getIs_active, 1)
                    .orderByDesc(Product::getCreatedAt)
                    .last("LIMIT " + topN)
                    .list();
            return Result.success("查询成功", products);
        } catch (Exception e) {
            log.error("获取热销产品异常: ", e);
            return Result.error("获取热销产品失败: " + e.getMessage());
        }
    }

    // ==================== 统计操作 ====================

    /**
     * 统计产品数量
     */
    @GetMapping("/count")
    public Result<Long> getProductCount() {
        try {
            long count = productService.count();
            return Result.success("统计成功", count);
        } catch (Exception e) {
            log.error("统计产品数量异常: ", e);
            return Result.error("统计产品数量失败: " + e.getMessage());
        }
    }

    /**
     * 按分类统计产品数量
     */
    @GetMapping("/count-by-category")
    public Result<List<Object>> countByCategory() {
        try {
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("category_id, COUNT(*) as product_count")
                    .groupBy("category_id")
                    .orderByDesc("product_count");

            List<Object> result = Collections.singletonList(productService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按分类统计产品异常: ", e);
            return Result.error("按分类统计产品失败: " + e.getMessage());
        }
    }

    /**
     * 按状态统计产品数量
     */
    @GetMapping("/count-by-status")
    public Result<List<Object>> countByStatus() {
        try {
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("is_active, COUNT(*) as product_count")
                    .groupBy("is_active")
                    .orderByAsc("is_active");

            List<Object> result = Collections.singletonList(productService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按状态统计产品异常: ", e);
            return Result.error("按状态统计产品失败: " + e.getMessage());
        }
    }

    /**
     * 统计库存总量
     */
    @GetMapping("/total-stock")
    public Result<Integer> getTotalStock() {
        try {
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("SUM(stock_quantity) as total_stock");

            List<Map<String, Object>> result = productService.listMaps(queryWrapper);
            if (!result.isEmpty() && result.get(0).get("total_stock") != null) {
                Integer totalStock = ((Number) result.get(0).get("total_stock")).intValue();
                return Result.success("统计成功", totalStock);
            } else {
                return Result.success("统计成功", 0);
            }
        } catch (Exception e) {
            log.error("统计库存总量异常: ", e);
            return Result.error("统计库存总量失败: " + e.getMessage());
        }
    }

    /**
     * 统计产品总价值
     */
    @GetMapping("/total-value")
    public Result<Double> getTotalProductValue() {
        try {
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("SUM(price * stock_quantity) as total_value");

            List<Map<String, Object>> result = productService.listMaps(queryWrapper);
            if (!result.isEmpty() && result.get(0).get("total_value") != null) {
                double totalValue = ((Number) result.get(0).get("total_value")).doubleValue();
                totalValue = Math.round(totalValue * 100.0) / 100.0;
                return Result.success("统计成功", totalValue);
            } else {
                return Result.success("统计成功", 0.0);
            }
        } catch (Exception e) {
            log.error("统计产品总价值异常: ", e);
            return Result.error("统计产品总价值失败: " + e.getMessage());
        }
    }

    /**
     * 检查SKU是否已存在
     */
    @GetMapping("/check-sku")
    public Result<Boolean> checkSkuExists(
            @RequestParam String sku,
            @RequestParam(required = false) Integer excludeId) {
        try {
            LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<Product>()
                    .eq(Product::getSku, sku);

            if (excludeId != null) {
                queryWrapper.ne(Product::getProduct_id, excludeId);
            }

            long count = productService.count(queryWrapper);
            return Result.success("检查成功", count > 0);
        } catch (Exception e) {
            log.error("检查SKU异常: ", e);
            return Result.error("检查SKU失败: " + e.getMessage());
        }
    }
}