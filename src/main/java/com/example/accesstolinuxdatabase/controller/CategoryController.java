package com.example.accesstolinuxdatabase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accesstolinuxdatabase.common.Result;
import com.example.accesstolinuxdatabase.entity.Category;
import com.example.accesstolinuxdatabase.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 商品分类管理控制器
 */
@RestController
@RequestMapping("/api/categories")
@Slf4j
@CrossOrigin(origins = "*")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // ==================== 新增操作 ====================

    /**
     * 新增分类
     */
    @PostMapping
    public Result<Category> createCategory(@RequestBody Category category) {
        try {
            // 参数验证
            if (category.getCategoryName() == null || category.getCategoryName().trim().isEmpty()) {
                return Result.paramError("分类名称不能为空");
            }

            // 设置创建时间
            category.setCreatedAt(new Date());

            boolean success = categoryService.save(category);
            if (success) {
                log.info("新增分类成功: {}", category.getCategoryName());
                return Result.success("分类创建成功", category);
            } else {
                return Result.error("分类创建失败");
            }
        } catch (Exception e) {
            log.error("新增分类异常: ", e);
            return Result.error("新增分类失败: " + e.getMessage());
        }
    }

    /**
     * 批量新增分类
     */
    @PostMapping("/batch")
    public Result<Boolean> createCategories(@RequestBody List<Category> categories) {
        try {
            Date now = new Date();
            categories.forEach(category -> {
                if (category.getCreatedAt() == null) {
                    category.setCreatedAt(now);
                }
            });

            boolean success = categoryService.saveBatch(categories);
            if (success) {
                log.info("批量新增分类成功，数量: {}", categories.size());
                return Result.success("批量创建分类成功", true);
            } else {
                return Result.error("批量创建分类失败");
            }
        } catch (Exception e) {
            log.error("批量新增分类异常: ", e);
            return Result.error("批量新增分类失败: " + e.getMessage());
        }
    }

    // ==================== 删除操作 ====================

    /**
     * 根据ID删除分类
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteCategory(@PathVariable Integer id) {
        try {
            // 检查是否存在子分类
            Long childCount = categoryService.lambdaQuery()
                    .eq(Category::getParentCategoryId, id)
                    .count();
            if (childCount > 0) {
                return Result.error("该分类下存在子分类，无法删除");
            }

            boolean success = categoryService.removeById(id);
            if (success) {
                log.info("删除分类成功: ID={}", id);
                return Result.success("分类删除成功", true);
            } else {
                return Result.error("分类不存在或删除失败");
            }
        } catch (Exception e) {
            log.error("删除分类异常: ", e);
            return Result.error("删除分类失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除分类
     */
    @DeleteMapping("/batch")
    public Result<Boolean> deleteCategories(@RequestBody List<Integer> ids) {
        try {
            // 检查是否存在子分类
            for (Integer id : ids) {
                Long childCount = categoryService.lambdaQuery()
                        .eq(Category::getParentCategoryId, id)
                        .count();
                if (childCount > 0) {
                    return Result.error("分类ID " + id + " 下存在子分类，无法删除");
                }
            }

            boolean success = categoryService.removeByIds(ids);
            if (success) {
                log.info("批量删除分类成功，数量: {}", ids.size());
                return Result.success("批量删除分类成功", true);
            } else {
                return Result.error("批量删除分类失败");
            }
        } catch (Exception e) {
            log.error("批量删除分类异常: ", e);
            return Result.error("批量删除分类失败: " + e.getMessage());
        }
    }

    // ==================== 更新操作 ====================

    /**
     * 根据ID更新分类信息
     */
    @PutMapping("/{id}")
    public Result<Category> updateCategory(@PathVariable Integer id, @RequestBody Category category) {
        try {
            // 防止循环引用：不能将自己设为自己的父分类
            if (id.equals(category.getParentCategoryId())) {
                return Result.paramError("分类不能设置自己为父分类");
            }

            category.setCategoryId(id);
            boolean success = categoryService.updateById(category);
            if (success) {
                log.info("更新分类成功: ID={}", id);
                Category updatedCategory = categoryService.getById(id);
                return Result.success("分类更新成功", updatedCategory);
            } else {
                return Result.error("分类不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("更新分类异常: ", e);
            return Result.error("更新分类失败: " + e.getMessage());
        }
    }

    /**
     * 部分更新分类信息
     */
    @PatchMapping("/{id}")
    public Result<Category> partialUpdateCategory(@PathVariable Integer id, @RequestBody Category category) {
        try {
            // 防止循环引用
            if (category.getParentCategoryId() != 0 && id.equals(category.getParentCategoryId())) {
                return Result.paramError("分类不能设置自己为父分类");
            }

            category.setCategoryId(id);
            boolean success = categoryService.updateById(category);
            if (success) {
                log.info("部分更新分类成功: ID={}", id);
                Category updatedCategory = categoryService.getById(id);
                return Result.success("分类更新成功", updatedCategory);
            } else {
                return Result.error("分类不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("部分更新分类异常: ", e);
            return Result.error("部分更新分类失败: " + e.getMessage());
        }
    }

    // ==================== 查询操作 ====================

    /**
     * 根据ID查询分类
     */
    @GetMapping("/{id}")
    public Result<Category> getCategoryById(@PathVariable Integer id) {
        try {
            Category category = categoryService.getById(id);
            if (category != null) {
                return Result.success("查询成功", category);
            } else {
                return Result.notFound("分类不存在");
            }
        } catch (Exception e) {
            log.error("查询分类异常: ", e);
            return Result.error("查询分类失败: " + e.getMessage());
        }
    }

    /**
     * 查询所有分类
     */
    @GetMapping
    public Result<List<Category>> getAllCategories() {
        try {
            List<Category> categories = categoryService.list();
            return Result.success("查询成功", categories);
        } catch (Exception e) {
            log.error("查询所有分类异常: ", e);
            return Result.error("查询分类列表失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询分类
     */
    @GetMapping("/page")
    public Result<IPage<Category>> getCategoriesByPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Page<Category> page = new Page<>(current, size);
            IPage<Category> categoryPage = categoryService.page(page);
            return Result.success("分页查询成功", categoryPage);
        } catch (Exception e) {
            log.error("分页查询分类异常: ", e);
            return Result.error("分页查询失败: " + e.getMessage());
        }
    }

    // ==================== 根据字段查询操作 ====================

    /**
     * 根据分类名称查询
     */
    @GetMapping("/name/{categoryName}")
    public Result<List<Category>> getCategoriesByName(@PathVariable String categoryName) {
        try {
            List<Category> categories = categoryService.lambdaQuery()
                    .like(Category::getCategoryName, categoryName)
                    .list();
            return Result.success("查询成功", categories);
        } catch (Exception e) {
            log.error("根据分类名称查询异常: ", e);
            return Result.error("根据分类名称查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据父分类ID查询子分类
     */
    @GetMapping("/parent/{parentId}")
    public Result<List<Category>> getCategoriesByParentId(@PathVariable Integer parentId) {
        try {
            List<Category> categories = categoryService.lambdaQuery()
                    .eq(Category::getParentCategoryId, parentId)
                    .list();
            return Result.success("查询成功", categories);
        } catch (Exception e) {
            log.error("根据父分类ID查询异常: ", e);
            return Result.error("根据父分类ID查询失败: " + e.getMessage());
        }
    }

    /**
     * 查询所有根分类（parentCategoryId = 0）
     */
    @GetMapping("/roots")
    public Result<List<Category>> getRootCategories() {
        try {
            List<Category> categories = categoryService.lambdaQuery()
                    .eq(Category::getParentCategoryId, 0)
                    .list();
            return Result.success("查询成功", categories);
        } catch (Exception e) {
            log.error("查询根分类异常: ", e);
            return Result.error("查询根分类失败: " + e.getMessage());
        }
    }

    /**
     * 根据描述信息模糊查询
     */
    @GetMapping("/search/description")
    public Result<List<Category>> getCategoriesByDescription(@RequestParam String keyword) {
        try {
            List<Category> categories = categoryService.lambdaQuery()
                    .like(Category::getDescription, keyword)
                    .list();
            return Result.success("查询成功", categories);
        } catch (Exception e) {
            log.error("根据描述查询分类异常: ", e);
            return Result.error("根据描述查询分类失败: " + e.getMessage());
        }
    }

    // ==================== 复杂查询操作 ====================

    /**
     * 多条件组合查询
     */
    @GetMapping("/search")
    public Result<List<Category>> searchCategories(
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) Integer parentCategoryId,
            @RequestParam(required = false) String description) {
        try {
            LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();

            if (categoryName != null && !categoryName.trim().isEmpty()) {
                queryWrapper.like(Category::getCategoryName, categoryName);
            }
            if (parentCategoryId != null) {
                queryWrapper.eq(Category::getParentCategoryId, parentCategoryId);
            }
            if (description != null && !description.trim().isEmpty()) {
                queryWrapper.like(Category::getDescription, description);
            }

            queryWrapper.orderByAsc(Category::getParentCategoryId)
                    .orderByAsc(Category::getCategoryId);

            List<Category> categories = categoryService.list(queryWrapper);
            return Result.success("查询成功", categories);
        } catch (Exception e) {
            log.error("多条件查询分类异常: ", e);
            return Result.error("多条件查询失败: " + e.getMessage());
        }
    }

    /**
     * 模糊搜索分类名称或描述
     */
    @GetMapping("/search/keyword")
    public Result<List<Category>> searchByKeyword(@RequestParam String keyword) {
        try {
            List<Category> categories = categoryService.lambdaQuery()
                    .like(Category::getCategoryName, keyword)
                    .or()
                    .like(Category::getDescription, keyword)
                    .list();
            return Result.success("查询成功", categories);
        } catch (Exception e) {
            log.error("关键字搜索分类异常: ", e);
            return Result.error("关键字搜索失败: " + e.getMessage());
        }
    }

    // ==================== 树形结构查询操作 ====================

    /**
     * 获取分类树（包含子分类）
     */
    @GetMapping("/tree")
    public Result<List<Category>> getCategoryTree() {
        try {
            // 获取所有分类
            List<Category> allCategories = categoryService.list();

            // 构建树形结构
            List<Category> tree = buildCategoryTree(allCategories, 0);

            return Result.success("查询成功", tree);
        } catch (Exception e) {
            log.error("获取分类树异常: ", e);
            return Result.error("获取分类树失败: " + e.getMessage());
        }
    }

    /**
     * 递归构建分类树
     */
    private List<Category> buildCategoryTree(List<Category> categories, Integer parentId) {
        List<Category> result = categories.stream()
                .filter(category -> parentId.equals(category.getParentCategoryId()))
                .toList();

        result.forEach(category -> {
            List<Category> children = buildCategoryTree(categories, category.getCategoryId());
            // 这里可以设置 children 到 category 中，如果需要返回完整树形结构的话
        });

        return result;
    }

    /**
     * 获取分类路径（从根分类到当前分类）
     */
    @GetMapping("/{id}/path")
    public Result<List<Category>> getCategoryPath(@PathVariable Integer id) {
        try {
            List<Category> path = categoryService.getCategoryPath(id);
            return Result.success("查询成功", path);
        } catch (Exception e) {
            log.error("获取分类路径异常: ", e);
            return Result.error("获取分类路径失败: " + e.getMessage());
        }
    }

    // ==================== 统计操作 ====================

    /**
     * 统计分类数量
     */
    @GetMapping("/count")
    public Result<Long> getCategoryCount() {
        try {
            long count = categoryService.count();
            return Result.success("统计成功", count);
        } catch (Exception e) {
            log.error("统计分类数量异常: ", e);
            return Result.error("统计分类数量失败: " + e.getMessage());
        }
    }

    /**
     * 按父分类统计子分类数量
     */
    @GetMapping("/count-by-parent")
    public Result<List<Object>> countByParentCategory() {
        try {
            QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("parent_category_id, COUNT(*) as count")
                    .groupBy("parent_category_id")
                    .orderByAsc("parent_category_id");

            List<Object> result = Collections.singletonList(categoryService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按父分类统计异常: ", e);
            return Result.error("按父分类统计失败: " + e.getMessage());
        }
    }

    /**
     * 检查分类名称是否已存在
     */
    @GetMapping("/check-name")
    public Result<Boolean> checkCategoryNameExists(
            @RequestParam String categoryName,
            @RequestParam(required = false) Integer excludeId) {
        try {
            LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<Category>()
                    .eq(Category::getCategoryName, categoryName);

            if (excludeId != null) {
                queryWrapper.ne(Category::getCategoryId, excludeId);
            }

            long count = categoryService.count(queryWrapper);
            return Result.success("检查成功", count > 0);
        } catch (Exception e) {
            log.error("检查分类名称异常: ", e);
            return Result.error("检查分类名称失败: " + e.getMessage());
        }
    }
}