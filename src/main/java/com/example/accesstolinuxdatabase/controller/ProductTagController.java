package com.example.accesstolinuxdatabase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accesstolinuxdatabase.common.Result;
import com.example.accesstolinuxdatabase.entity.ProductTag;
import com.example.accesstolinuxdatabase.service.ProductTagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 产品标签管理控制器
 */
@RestController
@RequestMapping("/api/product-tags")
@Slf4j
@CrossOrigin(origins = "*")
public class ProductTagController {

    @Autowired
    private ProductTagService productTagService;

    // ==================== 新增操作 ====================

    /**
     * 新增产品标签
     */
    @PostMapping
    public Result<ProductTag> createProductTag(@RequestBody ProductTag productTag) {
        try {
            // 参数验证
            if (productTag.getTagName() == null || productTag.getTagName().trim().isEmpty()) {
                return Result.paramError("标签名称不能为空");
            }

            // 检查标签名称是否已存在
            boolean exists = productTagService.lambdaQuery()
                    .eq(ProductTag::getTagName, productTag.getTagName())
                    .exists();

            if (exists) {
                return Result.error("标签名称已存在");
            }

            // 设置默认值
            if (productTag.getTagType() == null || productTag.getTagType().trim().isEmpty()) {
                productTag.setTagType("default"); // 默认类型
            }
            if (productTag.getCreatedAt() == null) {
                productTag.setCreatedAt(new Date());
            }

            boolean success = productTagService.save(productTag);
            if (success) {
                log.info("新增产品标签成功: {}", productTag.getTagName());
                return Result.success("产品标签创建成功", productTag);
            } else {
                return Result.error("产品标签创建失败");
            }
        } catch (Exception e) {
            log.error("新增产品标签异常: ", e);
            return Result.error("新增产品标签失败: " + e.getMessage());
        }
    }

    /**
     * 批量新增产品标签
     */
    @PostMapping("/batch")
    public Result<Boolean> createProductTags(@RequestBody List<ProductTag> productTags) {
        try {
            Date now = new Date();
            productTags.forEach(tag -> {
                if (tag.getTagType() == null || tag.getTagType().trim().isEmpty()) {
                    tag.setTagType("default");
                }
                if (tag.getCreatedAt() == null) {
                    tag.setCreatedAt(now);
                }
            });

            boolean success = productTagService.saveBatch(productTags);
            if (success) {
                log.info("批量新增产品标签成功，数量: {}", productTags.size());
                return Result.success("批量创建产品标签成功", true);
            } else {
                return Result.error("批量创建产品标签失败");
            }
        } catch (Exception e) {
            log.error("批量新增产品标签异常: ", e);
            return Result.error("批量新增产品标签失败: " + e.getMessage());
        }
    }

    // ==================== 删除操作 ====================

    /**
     * 根据ID删除产品标签
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteProductTag(@PathVariable Integer id) {
        try {
            // 检查标签是否被产品使用
            // 这里需要调用 ProductTagRelationService 来检查
            // boolean isUsed = productTagRelationService.checkTagUsed(id);
            // if (isUsed) {
            //     return Result.error("该标签已被产品使用，无法删除");
            // }

            boolean success = productTagService.removeById(id);
            if (success) {
                log.info("删除产品标签成功: ID={}", id);
                return Result.success("产品标签删除成功", true);
            } else {
                return Result.error("产品标签不存在或删除失败");
            }
        } catch (Exception e) {
            log.error("删除产品标签异常: ", e);
            return Result.error("删除产品标签失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除产品标签
     */
    @DeleteMapping("/batch")
    public Result<Boolean> deleteProductTags(@RequestBody List<Integer> ids) {
        try {
            // 检查标签是否被使用（实际项目中需要实现）
            // for (Integer id : ids) {
            //     if (productTagRelationService.checkTagUsed(id)) {
            //         return Result.error("标签ID " + id + " 已被产品使用，无法删除");
            //     }
            // }

            boolean success = productTagService.removeByIds(ids);
            if (success) {
                log.info("批量删除产品标签成功，数量: {}", ids.size());
                return Result.success("批量删除产品标签成功", true);
            } else {
                return Result.error("批量删除产品标签失败");
            }
        } catch (Exception e) {
            log.error("批量删除产品标签异常: ", e);
            return Result.error("批量删除产品标签失败: " + e.getMessage());
        }
    }

    // ==================== 更新操作 ====================

    /**
     * 根据ID更新产品标签信息
     */
    @PutMapping("/{id}")
    public Result<ProductTag> updateProductTag(@PathVariable Integer id, @RequestBody ProductTag productTag) {
        try {
            // 参数验证
            if (productTag.getTagName() != null && productTag.getTagName().trim().isEmpty()) {
                return Result.paramError("标签名称不能为空");
            }

            // 检查标签名称是否重复（排除自身）
            if (productTag.getTagName() != null) {
                boolean exists = productTagService.lambdaQuery()
                        .eq(ProductTag::getTagName, productTag.getTagName())
                        .ne(ProductTag::getTagId, id)
                        .exists();

                if (exists) {
                    return Result.error("标签名称已存在");
                }
            }

            productTag.setTagId(id);
            boolean success = productTagService.updateById(productTag);
            if (success) {
                log.info("更新产品标签成功: ID={}", id);
                ProductTag updatedTag = productTagService.getById(id);
                return Result.success("产品标签更新成功", updatedTag);
            } else {
                return Result.error("产品标签不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("更新产品标签异常: ", e);
            return Result.error("更新产品标签失败: " + e.getMessage());
        }
    }

    /**
     * 部分更新产品标签信息
     */
    @PatchMapping("/{id}")
    public Result<ProductTag> partialUpdateProductTag(@PathVariable Integer id, @RequestBody ProductTag productTag) {
        try {
            // 检查标签名称是否重复
            if (productTag.getTagName() != null) {
                boolean exists = productTagService.lambdaQuery()
                        .eq(ProductTag::getTagName, productTag.getTagName())
                        .ne(ProductTag::getTagId, id)
                        .exists();

                if (exists) {
                    return Result.error("标签名称已存在");
                }
            }

            productTag.setTagId(id);
            boolean success = productTagService.updateById(productTag);
            if (success) {
                log.info("部分更新产品标签成功: ID={}", id);
                ProductTag updatedTag = productTagService.getById(id);
                return Result.success("产品标签更新成功", updatedTag);
            } else {
                return Result.error("产品标签不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("部分更新产品标签异常: ", e);
            return Result.error("部分更新产品标签失败: " + e.getMessage());
        }
    }

    // ==================== 查询操作 ====================

    /**
     * 根据ID查询产品标签
     */
    @GetMapping("/{id}")
    public Result<ProductTag> getProductTagById(@PathVariable Integer id) {
        try {
            ProductTag productTag = productTagService.getById(id);
            if (productTag != null) {
                return Result.success("查询成功", productTag);
            } else {
                return Result.notFound("产品标签不存在");
            }
        } catch (Exception e) {
            log.error("查询产品标签异常: ", e);
            return Result.error("查询产品标签失败: " + e.getMessage());
        }
    }

    /**
     * 查询所有产品标签
     */
    @GetMapping
    public Result<List<ProductTag>> getAllProductTags() {
        try {
            List<ProductTag> productTags = productTagService.list();
            return Result.success("查询成功", productTags);
        } catch (Exception e) {
            log.error("查询所有产品标签异常: ", e);
            return Result.error("查询产品标签列表失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询产品标签
     */
    @GetMapping("/page")
    public Result<IPage<ProductTag>> getProductTagsByPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Page<ProductTag> page = new Page<>(current, size);
            IPage<ProductTag> tagPage = productTagService.page(page);
            return Result.success("分页查询成功", tagPage);
        } catch (Exception e) {
            log.error("分页查询产品标签异常: ", e);
            return Result.error("分页查询失败: " + e.getMessage());
        }
    }

    // ==================== 根据字段查询操作 ====================

    /**
     * 根据标签名称查询
     */
    @GetMapping("/name/{tagName}")
    public Result<List<ProductTag>> getProductTagsByName(@PathVariable String tagName) {
        try {
            List<ProductTag> productTags = productTagService.lambdaQuery()
                    .like(ProductTag::getTagName, tagName)
                    .list();
            return Result.success("查询成功", productTags);
        } catch (Exception e) {
            log.error("根据标签名称查询异常: ", e);
            return Result.error("根据标签名称查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据标签类型查询
     */
    @GetMapping("/type/{tagType}")
    public Result<List<ProductTag>> getProductTagsByType(@PathVariable String tagType) {
        try {
            List<ProductTag> productTags = productTagService.lambdaQuery()
                    .eq(ProductTag::getTagType, tagType)
                    .list();
            return Result.success("查询成功", productTags);
        } catch (Exception e) {
            log.error("根据标签类型查询异常: ", e);
            return Result.error("根据标签类型查询失败: " + e.getMessage());
        }
    }

    /**
     * 精确查询标签名称
     */
    @GetMapping("/exact-name/{tagName}")
    public Result<ProductTag> getProductTagByExactName(@PathVariable String tagName) {
        try {
            ProductTag productTag = productTagService.lambdaQuery()
                    .eq(ProductTag::getTagName, tagName)
                    .one();

            if (productTag != null) {
                return Result.success("查询成功", productTag);
            } else {
                return Result.notFound("标签不存在");
            }
        } catch (Exception e) {
            log.error("精确查询标签名称异常: ", e);
            return Result.error("精确查询标签名称失败: " + e.getMessage());
        }
    }

    // ==================== 复杂查询操作 ====================

    /**
     * 多条件组合查询
     */
    @GetMapping("/search")
    public Result<List<ProductTag>> searchProductTags(
            @RequestParam(required = false) String tagName,
            @RequestParam(required = false) String tagType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            LambdaQueryWrapper<ProductTag> queryWrapper = new LambdaQueryWrapper<>();

            if (tagName != null && !tagName.trim().isEmpty()) {
                queryWrapper.like(ProductTag::getTagName, tagName);
            }
            if (tagType != null && !tagType.trim().isEmpty()) {
                queryWrapper.eq(ProductTag::getTagType, tagType);
            }
            if (startDate != null && endDate != null) {
                queryWrapper.between(ProductTag::getCreatedAt, startDate, endDate);
            }

            queryWrapper.orderByDesc(ProductTag::getCreatedAt);

            List<ProductTag> productTags = productTagService.list(queryWrapper);
            return Result.success("查询成功", productTags);
        } catch (Exception e) {
            log.error("多条件查询产品标签异常: ", e);
            return Result.error("多条件查询失败: " + e.getMessage());
        }
    }

    /**
     * 模糊搜索标签名称
     */
    @GetMapping("/search/keyword")
    public Result<List<ProductTag>> searchByKeyword(@RequestParam String keyword) {
        try {
            List<ProductTag> productTags = productTagService.lambdaQuery()
                    .like(ProductTag::getTagName, keyword)
                    .or()
                    .like(ProductTag::getTagType, keyword)
                    .list();
            return Result.success("查询成功", productTags);
        } catch (Exception e) {
            log.error("关键字搜索产品标签异常: ", e);
            return Result.error("关键字搜索失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有标签类型
     */
    @GetMapping("/types")
    public Result<List<String>> getAllTagTypes() {
        try {
            QueryWrapper<ProductTag> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("DISTINCT tag_type")
                    .isNotNull("tag_type")
                    .ne("tag_type", "");

            List<Object> types = productTagService.listObjs(queryWrapper);
            List<String> typeList = types.stream()
                    .map(Object::toString)
                    .toList();

            return Result.success("查询成功", typeList);
        } catch (Exception e) {
            log.error("获取标签类型异常: ", e);
            return Result.error("获取标签类型失败: " + e.getMessage());
        }
    }

    // ==================== 统计操作 ====================

    /**
     * 统计标签数量
     */
    @GetMapping("/count")
    public Result<Long> getProductTagCount() {
        try {
            long count = productTagService.count();
            return Result.success("统计成功", count);
        } catch (Exception e) {
            log.error("统计标签数量异常: ", e);
            return Result.error("统计标签数量失败: " + e.getMessage());
        }
    }

    /**
     * 按类型统计标签数量
     */
    @GetMapping("/count-by-type")
    public Result<List<Object>> countByTagType() {
        try {
            QueryWrapper<ProductTag> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("tag_type, COUNT(*) as tag_count")
                    .groupBy("tag_type")
                    .orderByDesc("tag_count");

            List<Object> result = Collections.singletonList(productTagService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按类型统计标签异常: ", e);
            return Result.error("按类型统计标签失败: " + e.getMessage());
        }
    }

    /**
     * 获取最近创建的标签
     */
    @GetMapping("/recent")
    public Result<List<ProductTag>> getRecentProductTags(@RequestParam(defaultValue = "10") Integer count) {
        try {
            List<ProductTag> productTags = productTagService.lambdaQuery()
                    .orderByDesc(ProductTag::getCreatedAt)
                    .last("LIMIT " + count)
                    .list();
            return Result.success("查询成功", productTags);
        } catch (Exception e) {
            log.error("获取最近创建的标签异常: ", e);
            return Result.error("获取最近创建的标签失败: " + e.getMessage());
        }
    }

    /**
     * 检查标签名称是否已存在
     */
    @GetMapping("/check-name")
    public Result<Boolean> checkTagNameExists(
            @RequestParam String tagName,
            @RequestParam(required = false) Integer excludeId) {
        try {
            LambdaQueryWrapper<ProductTag> queryWrapper = new LambdaQueryWrapper<ProductTag>()
                    .eq(ProductTag::getTagName, tagName);

            if (excludeId != null) {
                queryWrapper.ne(ProductTag::getTagId, excludeId);
            }

            long count = productTagService.count(queryWrapper);
            return Result.success("检查成功", count > 0);
        } catch (Exception e) {
            log.error("检查标签名称异常: ", e);
            return Result.error("检查标签名称失败: " + e.getMessage());
        }
    }

    /**
     * 批量检查标签名称是否存在
     */
    @PostMapping("/check-names")
    public Result<List<String>> checkTagNamesExist(@RequestBody List<String> tagNames) {
        try {
            List<String> existingNames = productTagService.lambdaQuery()
                    .select(ProductTag::getTagName)
                    .in(ProductTag::getTagName, tagNames)
                    .list()
                    .stream()
                    .map(ProductTag::getTagName)
                    .toList();

            return Result.success("检查成功", existingNames);
        } catch (Exception e) {
            log.error("批量检查标签名称异常: ", e);
            return Result.error("批量检查标签名称失败: " + e.getMessage());
        }
    }
}