package com.example.accesstolinuxdatabase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accesstolinuxdatabase.common.Result;
import com.example.accesstolinuxdatabase.entity.Customer;
import com.example.accesstolinuxdatabase.service.CustomerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 客户管理控制器
 */
@RestController
@RequestMapping("/api/customers")
@Slf4j
@CrossOrigin(origins = "*")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    // ==================== 新增操作 ====================

    /**
     * 新增客户
     */
    @PostMapping
    public Result<Customer> createCustomer(@RequestBody Customer customer) {
        try {
            // 设置创建时间
            customer.setCreatedAt(new Date());

            boolean success = customerService.save(customer);
            if (success) {
                log.info("新增客户成功: {}", customer.getUsername());
                return Result.success("客户创建成功", customer);
            } else {
                return Result.error("客户创建失败");
            }
        } catch (Exception e) {
            log.error("新增客户异常: ", e);
            return Result.error("新增客户失败: " + e.getMessage());
        }
    }

    /**
     * 批量新增客户
     */
    @PostMapping("/batch")
    public Result<Boolean> createCustomers(@RequestBody List<Customer> customers) {
        try {
            Date now = new Date();
            customers.forEach(customer -> customer.setCreatedAt(now));

            boolean success = customerService.saveBatch(customers);
            if (success) {
                log.info("批量新增客户成功，数量: {}", customers.size());
                return Result.success("批量创建客户成功", true);
            } else {
                return Result.error("批量创建客户失败");
            }
        } catch (Exception e) {
            log.error("批量新增客户异常: ", e);
            return Result.error("批量新增客户失败: " + e.getMessage());
        }
    }

    // ==================== 删除操作 ====================

    /**
     * 根据ID删除客户
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteCustomer(@PathVariable Integer id) {
        try {
            boolean success = customerService.removeById(id);
            if (success) {
                log.info("删除客户成功: ID={}", id);
                return Result.success("客户删除成功", true);
            } else {
                return Result.error("客户不存在或删除失败");
            }
        } catch (Exception e) {
            log.error("删除客户异常: ", e);
            return Result.error("删除客户失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除客户
     */
    @DeleteMapping("/batch")
    public Result<Boolean> deleteCustomers(@RequestBody List<Integer> ids) {
        try {
            boolean success = customerService.removeByIds(ids);
            if (success) {
                log.info("批量删除客户成功，数量: {}", ids.size());
                return Result.success("批量删除客户成功", true);
            } else {
                return Result.error("批量删除客户失败");
            }
        } catch (Exception e) {
            log.error("批量删除客户异常: ", e);
            return Result.error("批量删除客户失败: " + e.getMessage());
        }
    }

    // ==================== 更新操作 ====================

    /**
     * 根据ID更新客户信息
     */
    @PutMapping("/{id}")
    public Result<Customer> updateCustomer(@PathVariable Integer id, @RequestBody Customer customer) {
        try {
            customer.setCustomerId(id);
            boolean success = customerService.updateById(customer);
            if (success) {
                log.info("更新客户成功: ID={}", id);
                Customer updatedCustomer = customerService.getById(id);
                return Result.success("客户更新成功", updatedCustomer);
            } else {
                return Result.error("客户不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("更新客户异常: ", e);
            return Result.error("更新客户失败: " + e.getMessage());
        }
    }

    /**
     * 部分更新客户信息
     */
    @PatchMapping("/{id}")
    public Result<Customer> partialUpdateCustomer(@PathVariable Integer id, @RequestBody Customer customer) {
        try {
            customer.setCustomerId(id);
            boolean success = customerService.updateById(customer);
            if (success) {
                log.info("部分更新客户成功: ID={}", id);
                Customer updatedCustomer = customerService.getById(id);
                return Result.success("客户更新成功", updatedCustomer);
            } else {
                return Result.error("客户不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("部分更新客户异常: ", e);
            return Result.error("部分更新客户失败: " + e.getMessage());
        }
    }

    // ==================== 查询操作 ====================

    /**
     * 根据ID查询客户
     */
    @GetMapping("/{id}")
    public Result<Customer> getCustomerById(@PathVariable Integer id) {
        try {
            Customer customer = customerService.getById(id);
            if (customer != null) {
                return Result.success("查询成功", customer);
            } else {
                return Result.error("客户不存在");
            }
        } catch (Exception e) {
            log.error("查询客户异常: ", e);
            return Result.error("查询客户失败: " + e.getMessage());
        }
    }

    /**
     * 查询所有客户
     */
    @GetMapping
    public Result<List<Customer>> getAllCustomers() {
        try {
            List<Customer> customers = customerService.list();
            return Result.success("查询成功", customers);
        } catch (Exception e) {
            log.error("查询所有客户异常: ", e);
            return Result.error("查询客户列表失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询客户
     */
    @GetMapping("/page")
    public Result<IPage<Customer>> getCustomersByPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Page<Customer> page = new Page<>(current, size);
            IPage<Customer> customerPage = customerService.page(page);
            return Result.success("分页查询成功", customerPage);
        } catch (Exception e) {
            log.error("分页查询客户异常: ", e);
            return Result.error("分页查询失败: " + e.getMessage());
        }
    }

    // ==================== 根据字段查询操作 ====================

    /**
     * 根据用户名查询客户
     */
    @GetMapping("/username/{username}")
    public Result<List<Customer>> getCustomersByUsername(@PathVariable String username) {
        try {
            List<Customer> customers = customerService.lambdaQuery()
                    .eq(Customer::getUsername, username)
                    .list();
            return Result.success("查询成功", customers);
        } catch (Exception e) {
            log.error("根据用户名查询客户异常: ", e);
            return Result.error("根据用户名查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据邮箱查询客户
     */
    @GetMapping("/email/{email}")
    public Result<List<Customer>> getCustomersByEmail(@PathVariable String email) {
        try {
            List<Customer> customers = customerService.lambdaQuery()
                    .eq(Customer::getEmail, email)
                    .list();
            return Result.success("查询成功", customers);
        } catch (Exception e) {
            log.error("根据邮箱查询客户异常: ", e);
            return Result.error("根据邮箱查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据手机号查询客户
     */
    @GetMapping("/phone/{phone}")
    public Result<List<Customer>> getCustomersByPhone(@PathVariable String phone) {
        try {
            List<Customer> customers = customerService.lambdaQuery()
                    .eq(Customer::getPhone, phone)
                    .list();
            return Result.success("查询成功", customers);
        } catch (Exception e) {
            log.error("根据手机号查询客户异常: ", e);
            return Result.error("根据手机号查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据忠诚度等级查询客户
     */
    @GetMapping("/loyalty/{loyaltyLevel}")
    public Result<List<Customer>> getCustomersByLoyaltyLevel(@PathVariable String loyaltyLevel) {
        try {
            List<Customer> customers = customerService.lambdaQuery()
                    .eq(Customer::getLoyaltyLevel, loyaltyLevel)
                    .list();
            return Result.success("查询成功", customers);
        } catch (Exception e) {
            log.error("根据忠诚度等级查询客户异常: ", e);
            return Result.error("根据忠诚度等级查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据消费金额范围查询客户
     */
    @GetMapping("/spent-range")
    public Result<List<Customer>> getCustomersBySpentRange(
            @RequestParam Double minAmount,
            @RequestParam Double maxAmount) {
        try {
            List<Customer> customers = customerService.lambdaQuery()
                    .between(Customer::getTotalSpent, minAmount, maxAmount)
                    .list();
            return Result.success("查询成功", customers);
        } catch (Exception e) {
            log.error("根据消费金额范围查询客户异常: ", e);
            return Result.error("根据消费金额范围查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据注册日期范围查询客户
     */
    @GetMapping("/registration-date-range")
    public Result<List<Customer>> getCustomersByRegistrationDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            List<Customer> customers = customerService.lambdaQuery()
                    .between(Customer::getRegistrationDate, startDate, endDate)
                    .list();
            return Result.success("查询成功", customers);
        } catch (Exception e) {
            log.error("根据注册日期范围查询客户异常: ", e);
            return Result.error("根据注册日期范围查询失败: " + e.getMessage());
        }
    }

    // ==================== 复杂查询操作 ====================

    /**
     * 多条件组合查询
     */
    @GetMapping("/search")
    public Result<List<Customer>> searchCustomers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String loyaltyLevel,
            @RequestParam(required = false) Double minSpent,
            @RequestParam(required = false) Double maxSpent) {
        try {
            LambdaQueryWrapper<Customer> queryWrapper = new LambdaQueryWrapper<>();

            if (username != null && !username.trim().isEmpty()) {
                queryWrapper.like(Customer::getUsername, username);
            }
            if (email != null && !email.trim().isEmpty()) {
                queryWrapper.like(Customer::getEmail, email);
            }
            if (loyaltyLevel != null && !loyaltyLevel.trim().isEmpty()) {
                queryWrapper.eq(Customer::getLoyaltyLevel, loyaltyLevel);
            }
            if (minSpent != null) {
                queryWrapper.ge(Customer::getTotalSpent, minSpent);
            }
            if (maxSpent != null) {
                queryWrapper.le(Customer::getTotalSpent, maxSpent);
            }

            queryWrapper.orderByDesc(Customer::getCreatedAt);

            List<Customer> customers = customerService.list(queryWrapper);
            return Result.success("查询成功", customers);
        } catch (Exception e) {
            log.error("多条件查询客户异常: ", e);
            return Result.error("多条件查询失败: " + e.getMessage());
        }
    }

    /**
     * 模糊搜索用户名或邮箱
     */
    @GetMapping("/search/keyword")
    public Result<List<Customer>> searchByKeyword(@RequestParam String keyword) {
        try {
            List<Customer> customers = customerService.lambdaQuery()
                    .like(Customer::getUsername, keyword)
                    .or()
                    .like(Customer::getEmail, keyword)
                    .or()
                    .like(Customer::getPhone, keyword)
                    .list();
            return Result.success("查询成功", customers);
        } catch (Exception e) {
            log.error("关键字搜索客户异常: ", e);
            return Result.error("关键字搜索失败: " + e.getMessage());
        }
    }

    /**
     * 获取高价值客户（消费金额前N名）
     */
    @GetMapping("/top-spenders")
    public Result<List<Customer>> getTopSpenders(@RequestParam(defaultValue = "10") Integer topN) {
        try {
            List<Customer> customers = customerService.lambdaQuery()
                    .orderByDesc(Customer::getTotalSpent)
                    .last("LIMIT " + topN)
                    .list();
            return Result.success("查询成功", customers);
        } catch (Exception e) {
            log.error("查询高价值客户异常: ", e);
            return Result.error("查询高价值客户失败: " + e.getMessage());
        }
    }

    /**
     * 统计客户数量
     */
    @GetMapping("/count")
    public Result<Long> getCustomerCount() {
        try {
            long count = customerService.count();
            return Result.success("统计成功", count);
        } catch (Exception e) {
            log.error("统计客户数量异常: ", e);
            return Result.error("统计客户数量失败: " + e.getMessage());
        }
    }

    /**
     * 按忠诚度等级统计客户数量
     */
    @GetMapping("/count-by-loyalty")
    public Result<List<Object>> countByLoyaltyLevel() {
        try {
            QueryWrapper<Customer> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("loyalty_level, COUNT(*) as count")
                    .groupBy("loyalty_level");

            List<Object> result = Collections.singletonList(customerService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按忠诚度等级统计异常: ", e);
            return Result.error("按忠诚度等级统计失败: " + e.getMessage());
        }
    }
}