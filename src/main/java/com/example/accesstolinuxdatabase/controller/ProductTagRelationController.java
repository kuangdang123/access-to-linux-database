package com.example.accesstolinuxdatabase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.accesstolinuxdatabase.common.Result;
import com.example.accesstolinuxdatabase.entity.ProductTagRelation;
import com.example.accesstolinuxdatabase.service.ProductTagRelationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 产品标签关系管理控制器
 * 注意：这是多对多关系的中间表，主要用于关联管理
 */
@RestController
@RequestMapping("/api/product-tag-relations")
@Slf4j
@CrossOrigin(origins = "*")
public class ProductTagRelationController {

    @Autowired
    private ProductTagRelationService productTagRelationService;

    // ==================== 新增操作 ====================

    /**
     * 添加产品标签关系
     */
    @PostMapping
    public Result<ProductTagRelation> createRelation(@RequestBody ProductTagRelation relation) {
        try {
            // 参数验证
            if (relation.getProductId() == null || relation.getProductId() <= 0) {
                return Result.paramError("产品ID不能为空");
            }
            if (relation.getTagId() == null || relation.getTagId() <= 0) {
                return Result.paramError("标签ID不能为空");
            }

            // 检查关系是否已存在
            boolean exists = productTagRelationService.lambdaQuery()
                    .eq(ProductTagRelation::getProductId, relation.getProductId())
                    .eq(ProductTagRelation::getTagId, relation.getTagId())
                    .exists();

            if (exists) {
                return Result.error("该产品标签关系已存在");
            }

            // 设置创建时间
            if (relation.getCreatedAt() == null) {
                relation.setCreatedAt(new Date());
            }

            boolean success = productTagRelationService.save(relation);
            if (success) {
                log.info("添加产品标签关系成功: 产品ID={}, 标签ID={}", relation.getProductId(), relation.getTagId());
                return Result.success("产品标签关系添加成功", relation);
            } else {
                return Result.error("产品标签关系添加失败");
            }
        } catch (Exception e) {
            log.error("添加产品标签关系异常: ", e);
            return Result.error("添加产品标签关系失败: " + e.getMessage());
        }
    }

    /**
     * 批量添加产品标签关系
     */
    @PostMapping("/batch")
    public Result<Boolean> createRelations(@RequestBody List<ProductTagRelation> relations) {
        try {
            Date now = new Date();
            relations.forEach(relation -> {
                if (relation.getCreatedAt() == null) {
                    relation.setCreatedAt(now);
                }
            });

            boolean success = productTagRelationService.saveBatch(relations);
            if (success) {
                log.info("批量添加产品标签关系成功，数量: {}", relations.size());
                return Result.success("批量添加产品标签关系成功", true);
            } else {
                return Result.error("批量添加产品标签关系失败");
            }
        } catch (Exception e) {
            log.error("批量添加产品标签关系异常: ", e);
            return Result.error("批量添加产品标签关系失败: " + e.getMessage());
        }
    }

    /**
     * 为产品批量添加标签
     */
    @PostMapping("/product/{productId}/tags")
    public Result<Boolean> addTagsToProduct(
            @PathVariable Integer productId,
            @RequestBody List<Integer> tagIds) {
        try {
            List<ProductTagRelation> relations = tagIds.stream()
                    .map(tagId -> {
                        ProductTagRelation relation = new ProductTagRelation();
                        relation.setProductId(productId);
                        relation.setTagId(tagId);
                        relation.setCreatedAt(new Date());
                        return relation;
                    })
                    .toList();

            boolean success = productTagRelationService.saveBatch(relations);
            if (success) {
                log.info("为产品批量添加标签成功: 产品ID={}, 标签数量={}", productId, tagIds.size());
                return Result.success("标签添加成功", true);
            } else {
                return Result.error("标签添加失败");
            }
        } catch (Exception e) {
            log.error("为产品批量添加标签异常: ", e);
            return Result.error("为产品批量添加标签失败: " + e.getMessage());
        }
    }

    // ==================== 删除操作 ====================

    /**
     * 删除产品标签关系
     */
    @DeleteMapping
    public Result<Boolean> deleteRelation(
            @RequestParam Integer productId,
            @RequestParam Integer tagId) {
        try {
            boolean success = productTagRelationService.remove(
                    new LambdaQueryWrapper<ProductTagRelation>()
                            .eq(ProductTagRelation::getProductId, productId)
                            .eq(ProductTagRelation::getTagId, tagId)
            );

            if (success) {
                log.info("删除产品标签关系成功: 产品ID={}, 标签ID={}", productId, tagId);
                return Result.success("产品标签关系删除成功", true);
            } else {
                return Result.error("产品标签关系不存在或删除失败");
            }
        } catch (Exception e) {
            log.error("删除产品标签关系异常: ", e);
            return Result.error("删除产品标签关系失败: " + e.getMessage());
        }
    }

    /**
     * 根据产品ID删除所有标签关系
     */
    @DeleteMapping("/product/{productId}")
    public Result<Boolean> deleteRelationsByProductId(@PathVariable Integer productId) {
        try {
            boolean success = productTagRelationService.remove(
                    new LambdaQueryWrapper<ProductTagRelation>()
                            .eq(ProductTagRelation::getProductId, productId)
            );

            if (success) {
                log.info("删除产品所有标签关系成功: 产品ID={}", productId);
                return Result.success("产品标签关系删除成功", true);
            } else {
                return Result.error("产品标签关系不存在或删除失败");
            }
        } catch (Exception e) {
            log.error("根据产品ID删除标签关系异常: ", e);
            return Result.error("根据产品ID删除标签关系失败: " + e.getMessage());
        }
    }

    /**
     * 根据标签ID删除所有产品关系
     */
    @DeleteMapping("/tag/{tagId}")
    public Result<Boolean> deleteRelationsByTagId(@PathVariable Integer tagId) {
        try {
            boolean success = productTagRelationService.remove(
                    new LambdaQueryWrapper<ProductTagRelation>()
                            .eq(ProductTagRelation::getTagId, tagId)
            );

            if (success) {
                log.info("删除标签所有产品关系成功: 标签ID={}", tagId);
                return Result.success("标签产品关系删除成功", true);
            } else {
                return Result.error("标签产品关系不存在或删除失败");
            }
        } catch (Exception e) {
            log.error("根据标签ID删除产品关系异常: ", e);
            return Result.error("根据标签ID删除产品关系失败: " + e.getMessage());
        }
    }

    // ==================== 查询操作 ====================

    /**
     * 根据产品ID查询标签关系
     */
    @GetMapping("/product/{productId}")
    public Result<List<ProductTagRelation>> getRelationsByProductId(@PathVariable Integer productId) {
        try {
            List<ProductTagRelation> relations = productTagRelationService.lambdaQuery()
                    .eq(ProductTagRelation::getProductId, productId)
                    .list();
            return Result.success("查询成功", relations);
        } catch (Exception e) {
            log.error("根据产品ID查询标签关系异常: ", e);
            return Result.error("根据产品ID查询标签关系失败: " + e.getMessage());
        }
    }

    /**
     * 根据标签ID查询产品关系
     */
    @GetMapping("/tag/{tagId}")
    public Result<List<ProductTagRelation>> getRelationsByTagId(@PathVariable Integer tagId) {
        try {
            List<ProductTagRelation> relations = productTagRelationService.lambdaQuery()
                    .eq(ProductTagRelation::getTagId, tagId)
                    .list();
            return Result.success("查询成功", relations);
        } catch (Exception e) {
            log.error("根据标签ID查询产品关系异常: ", e);
            return Result.error("根据标签ID查询产品关系失败: " + e.getMessage());
        }
    }

    /**
     * 检查产品标签关系是否存在
     */
    @GetMapping("/exists")
    public Result<Boolean> checkRelationExists(
            @RequestParam Integer productId,
            @RequestParam Integer tagId) {
        try {
            boolean exists = productTagRelationService.lambdaQuery()
                    .eq(ProductTagRelation::getProductId, productId)
                    .eq(ProductTagRelation::getTagId, tagId)
                    .exists();
            return Result.success("检查成功", exists);
        } catch (Exception e) {
            log.error("检查产品标签关系异常: ", e);
            return Result.error("检查产品标签关系失败: " + e.getMessage());
        }
    }

    // ==================== 统计操作 ====================

    /**
     * 统计产品标签数量
     */
    @GetMapping("/product/{productId}/tag-count")
    public Result<Long> getTagCountByProductId(@PathVariable Integer productId) {
        try {
            long count = productTagRelationService.lambdaQuery()
                    .eq(ProductTagRelation::getProductId, productId)
                    .count();
            return Result.success("统计成功", count);
        } catch (Exception e) {
            log.error("统计产品标签数量异常: ", e);
            return Result.error("统计产品标签数量失败: " + e.getMessage());
        }
    }

    /**
     * 统计标签使用次数
     */
    @GetMapping("/tag/{tagId}/usage-count")
    public Result<Long> getUsageCountByTagId(@PathVariable Integer tagId) {
        try {
            long count = productTagRelationService.lambdaQuery()
                    .eq(ProductTagRelation::getTagId, tagId)
                    .count();
            return Result.success("统计成功", count);
        } catch (Exception e) {
            log.error("统计标签使用次数异常: ", e);
            return Result.error("统计标签使用次数失败: " + e.getMessage());
        }
    }

    /**
     * 获取热门标签（按使用次数排序）
     */
    @GetMapping("/popular-tags")
    public Result<List<Object>> getPopularTags(@RequestParam(defaultValue = "10") Integer topN) {
        try {
            // 这里需要使用自定义SQL或Mapper方法
            List<Object> result = productTagRelationService.getPopularTags(topN);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("获取热门标签异常: ", e);
            return Result.error("获取热门标签失败: " + e.getMessage());
        }
    }
}