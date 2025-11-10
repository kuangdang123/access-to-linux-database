package com.example.accesstolinuxdatabase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accesstolinuxdatabase.common.Result;
import com.example.accesstolinuxdatabase.entity.Employee;
import com.example.accesstolinuxdatabase.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 员工管理控制器
 */
@RestController
@RequestMapping("/api/employees")
@Slf4j
@CrossOrigin(origins = "*")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    // ==================== 新增操作 ====================

    /**
     * 新增员工
     */
    @PostMapping
    public Result<Employee> createEmployee(@RequestBody Employee employee) {
        try {
            // 参数验证
            if (employee.getFullName() == null || employee.getFullName().trim().isEmpty()) {
                return Result.paramError("员工姓名不能为空");
            }
            if (employee.getEmployeeCode() == null || employee.getEmployeeCode().trim().isEmpty()) {
                return Result.paramError("员工编号不能为空");
            }
            if (employee.getEmail() == null || employee.getEmail().trim().isEmpty()) {
                return Result.paramError("邮箱不能为空");
            }

            // 设置默认值
            if (employee.getIsActive() == 0) {
                employee.setIsActive(1); // 默认激活状态
            }
            if (employee.getCreatedAt() == null) {
                employee.setCreatedAt(new Date());
            }
            if (employee.getHireDate() == null) {
                employee.setHireDate(new Date());
            }

            boolean success = employeeService.save(employee);
            if (success) {
                log.info("新增员工成功: {} - {}", employee.getEmployeeCode(), employee.getFullName());
                return Result.success("员工创建成功", employee);
            } else {
                return Result.error("员工创建失败");
            }
        } catch (Exception e) {
            log.error("新增员工异常: ", e);
            return Result.error("新增员工失败: " + e.getMessage());
        }
    }

    /**
     * 批量新增员工
     */
    @PostMapping("/batch")
    public Result<Boolean> createEmployees(@RequestBody List<Employee> employees) {
        try {
            Date now = new Date();
            employees.forEach(employee -> {
                if (employee.getCreatedAt() == null) {
                    employee.setCreatedAt(now);
                }
                if (employee.getHireDate() == null) {
                    employee.setHireDate(now);
                }
                if (employee.getIsActive() == 0) {
                    employee.setIsActive(1);
                }
            });

            boolean success = employeeService.saveBatch(employees);
            if (success) {
                log.info("批量新增员工成功，数量: {}", employees.size());
                return Result.success("批量创建员工成功", true);
            } else {
                return Result.error("批量创建员工失败");
            }
        } catch (Exception e) {
            log.error("批量新增员工异常: ", e);
            return Result.error("批量新增员工失败: " + e.getMessage());
        }
    }

    // ==================== 删除操作 ====================

    /**
     * 根据ID删除员工（逻辑删除，设置为非激活状态）
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteEmployee(@PathVariable Integer id) {
        try {
            Employee employee = new Employee();
            employee.setEmployeeId(id);
            employee.setIsActive(0); // 设置为非激活状态

            boolean success = employeeService.updateById(employee);
            if (success) {
                log.info("删除员工成功: ID={}", id);
                return Result.success("员工删除成功", true);
            } else {
                return Result.error("员工不存在或删除失败");
            }
        } catch (Exception e) {
            log.error("删除员工异常: ", e);
            return Result.error("删除员工失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除员工（逻辑删除）
     */
    @DeleteMapping("/batch")
    public Result<Boolean> deleteEmployees(@RequestBody List<Integer> ids) {
        try {
            List<Employee> updateList = ids.stream().map(id -> {
                Employee employee = new Employee();
                employee.setEmployeeId(id);
                employee.setIsActive(0);
                return employee;
            }).toList();

            boolean success = employeeService.updateBatchById(updateList);
            if (success) {
                log.info("批量删除员工成功，数量: {}", ids.size());
                return Result.success("批量删除员工成功", true);
            } else {
                return Result.error("批量删除员工失败");
            }
        } catch (Exception e) {
            log.error("批量删除员工异常: ", e);
            return Result.error("批量删除员工失败: " + e.getMessage());
        }
    }

    // ==================== 更新操作 ====================

    /**
     * 根据ID更新员工信息
     */
    @PutMapping("/{id}")
    public Result<Employee> updateEmployee(@PathVariable Integer id, @RequestBody Employee employee) {
        try {
            employee.setEmployeeId(id);
            boolean success = employeeService.updateById(employee);
            if (success) {
                log.info("更新员工成功: ID={}", id);
                Employee updatedEmployee = employeeService.getById(id);
                return Result.success("员工更新成功", updatedEmployee);
            } else {
                return Result.error("员工不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("更新员工异常: ", e);
            return Result.error("更新员工失败: " + e.getMessage());
        }
    }

    /**
     * 部分更新员工信息
     */
    @PatchMapping("/{id}")
    public Result<Employee> partialUpdateEmployee(@PathVariable Integer id, @RequestBody Employee employee) {
        try {
            employee.setEmployeeId(id);
            boolean success = employeeService.updateById(employee);
            if (success) {
                log.info("部分更新员工成功: ID={}", id);
                Employee updatedEmployee = employeeService.getById(id);
                return Result.success("员工更新成功", updatedEmployee);
            } else {
                return Result.error("员工不存在或更新失败");
            }
        } catch (Exception e) {
            log.error("部分更新员工异常: ", e);
            return Result.error("部分更新员工失败: " + e.getMessage());
        }
    }

    /**
     * 激活/禁用员工
     */
    @PatchMapping("/{id}/status")
    public Result<Employee> updateEmployeeStatus(@PathVariable Integer id, @RequestParam Integer isActive) {
        try {
            Employee employee = new Employee();
            employee.setEmployeeId(id);
            employee.setIsActive(isActive);

            boolean success = employeeService.updateById(employee);
            if (success) {
                log.info("更新员工状态成功: ID={}, Status={}", id, isActive);
                Employee updatedEmployee = employeeService.getById(id);
                return Result.success("员工状态更新成功", updatedEmployee);
            } else {
                return Result.error("员工不存在或状态更新失败");
            }
        } catch (Exception e) {
            log.error("更新员工状态异常: ", e);
            return Result.error("更新员工状态失败: " + e.getMessage());
        }
    }

    // ==================== 查询操作 ====================

    /**
     * 根据ID查询员工
     */
    @GetMapping("/{id}")
    public Result<Employee> getEmployeeById(@PathVariable Integer id) {
        try {
            Employee employee = employeeService.getById(id);
            if (employee != null) {
                return Result.success("查询成功", employee);
            } else {
                return Result.notFound("员工不存在");
            }
        } catch (Exception e) {
            log.error("查询员工异常: ", e);
            return Result.error("查询员工失败: " + e.getMessage());
        }
    }

    /**
     * 查询所有员工
     */
    @GetMapping
    public Result<List<Employee>> getAllEmployees() {
        try {
            List<Employee> employees = employeeService.list();
            return Result.success("查询成功", employees);
        } catch (Exception e) {
            log.error("查询所有员工异常: ", e);
            return Result.error("查询员工列表失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询员工
     */
    @GetMapping("/page")
    public Result<IPage<Employee>> getEmployeesByPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Page<Employee> page = new Page<>(current, size);
            IPage<Employee> employeePage = employeeService.page(page);
            return Result.success("分页查询成功", employeePage);
        } catch (Exception e) {
            log.error("分页查询员工异常: ", e);
            return Result.error("分页查询失败: " + e.getMessage());
        }
    }

    // ==================== 根据字段查询操作 ====================

    /**
     * 根据员工编号查询
     */
    @GetMapping("/code/{employeeCode}")
    public Result<List<Employee>> getEmployeesByCode(@PathVariable String employeeCode) {
        try {
            List<Employee> employees = employeeService.lambdaQuery()
                    .eq(Employee::getEmployeeCode, employeeCode)
                    .list();
            return Result.success("查询成功", employees);
        } catch (Exception e) {
            log.error("根据员工编号查询异常: ", e);
            return Result.error("根据员工编号查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据员工姓名查询
     */
    @GetMapping("/name/{fullName}")
    public Result<List<Employee>> getEmployeesByName(@PathVariable String fullName) {
        try {
            List<Employee> employees = employeeService.lambdaQuery()
                    .like(Employee::getFullName, fullName)
                    .list();
            return Result.success("查询成功", employees);
        } catch (Exception e) {
            log.error("根据员工姓名查询异常: ", e);
            return Result.error("根据员工姓名查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据部门查询员工
     */
    @GetMapping("/department/{department}")
    public Result<List<Employee>> getEmployeesByDepartment(@PathVariable String department) {
        try {
            List<Employee> employees = employeeService.lambdaQuery()
                    .eq(Employee::getDepartment, department)
                    .list();
            return Result.success("查询成功", employees);
        } catch (Exception e) {
            log.error("根据部门查询员工异常: ", e);
            return Result.error("根据部门查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据职位查询员工
     */
    @GetMapping("/position/{position}")
    public Result<List<Employee>> getEmployeesByPosition(@PathVariable String position) {
        try {
            List<Employee> employees = employeeService.lambdaQuery()
                    .eq(Employee::getPosition, position)
                    .list();
            return Result.success("查询成功", employees);
        } catch (Exception e) {
            log.error("根据职位查询员工异常: ", e);
            return Result.error("根据职位查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据邮箱查询员工
     */
    @GetMapping("/email/{email}")
    public Result<List<Employee>> getEmployeesByEmail(@PathVariable String email) {
        try {
            List<Employee> employees = employeeService.lambdaQuery()
                    .eq(Employee::getEmail, email)
                    .list();
            return Result.success("查询成功", employees);
        } catch (Exception e) {
            log.error("根据邮箱查询员工异常: ", e);
            return Result.error("根据邮箱查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据用户账户ID查询员工
     */
    @GetMapping("/user-account/{userAccountId}")
    public Result<List<Employee>> getEmployeesByUserAccountId(@PathVariable Integer userAccountId) {
        try {
            List<Employee> employees = employeeService.lambdaQuery()
                    .eq(Employee::getUserAccountId, userAccountId)
                    .list();
            return Result.success("查询成功", employees);
        } catch (Exception e) {
            log.error("根据用户账户ID查询员工异常: ", e);
            return Result.error("根据用户账户ID查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据状态查询员工
     */
    @GetMapping("/status/{isActive}")
    public Result<List<Employee>> getEmployeesByStatus(@PathVariable Integer isActive) {
        try {
            List<Employee> employees = employeeService.lambdaQuery()
                    .eq(Employee::getIsActive, isActive)
                    .list();
            return Result.success("查询成功", employees);
        } catch (Exception e) {
            log.error("根据状态查询员工异常: ", e);
            return Result.error("根据状态查询失败: " + e.getMessage());
        }
    }

    // ==================== 复杂查询操作 ====================

    /**
     * 多条件组合查询
     */
    @GetMapping("/search")
    public Result<List<Employee>> searchEmployees(
            @RequestParam(required = false) String employeeCode,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) Integer isActive) {
        try {
            LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();

            if (employeeCode != null && !employeeCode.trim().isEmpty()) {
                queryWrapper.like(Employee::getEmployeeCode, employeeCode);
            }
            if (fullName != null && !fullName.trim().isEmpty()) {
                queryWrapper.like(Employee::getFullName, fullName);
            }
            if (department != null && !department.trim().isEmpty()) {
                queryWrapper.eq(Employee::getDepartment, department);
            }
            if (position != null && !position.trim().isEmpty()) {
                queryWrapper.eq(Employee::getPosition, position);
            }
            if (isActive != null) {
                queryWrapper.eq(Employee::getIsActive, isActive);
            }

            queryWrapper.orderByDesc(Employee::getCreatedAt);

            List<Employee> employees = employeeService.list(queryWrapper);
            return Result.success("查询成功", employees);
        } catch (Exception e) {
            log.error("多条件查询员工异常: ", e);
            return Result.error("多条件查询失败: " + e.getMessage());
        }
    }

    /**
     * 模糊搜索员工编号、姓名、邮箱
     */
    @GetMapping("/search/keyword")
    public Result<List<Employee>> searchByKeyword(@RequestParam String keyword) {
        try {
            List<Employee> employees = employeeService.lambdaQuery()
                    .like(Employee::getEmployeeCode, keyword)
                    .or()
                    .like(Employee::getFullName, keyword)
                    .or()
                    .like(Employee::getEmail, keyword)
                    .list();
            return Result.success("查询成功", employees);
        } catch (Exception e) {
            log.error("关键字搜索员工异常: ", e);
            return Result.error("关键字搜索失败: " + e.getMessage());
        }
    }

    /**
     * 根据入职日期范围查询员工
     */
    @GetMapping("/hire-date-range")
    public Result<List<Employee>> getEmployeesByHireDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            List<Employee> employees = employeeService.lambdaQuery()
                    .between(Employee::getHireDate, startDate, endDate)
                    .list();
            return Result.success("查询成功", employees);
        } catch (Exception e) {
            log.error("根据入职日期范围查询员工异常: ", e);
            return Result.error("根据入职日期范围查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取最近入职的员工
     */
    @GetMapping("/recent-hires")
    public Result<List<Employee>> getRecentHires(@RequestParam(defaultValue = "10") Integer count) {
        try {
            List<Employee> employees = employeeService.lambdaQuery()
                    .orderByDesc(Employee::getHireDate)
                    .last("LIMIT " + count)
                    .list();
            return Result.success("查询成功", employees);
        } catch (Exception e) {
            log.error("查询最近入职员工异常: ", e);
            return Result.error("查询最近入职员工失败: " + e.getMessage());
        }
    }

    // ==================== 统计操作 ====================

    /**
     * 统计员工数量
     */
    @GetMapping("/count")
    public Result<Long> getEmployeeCount() {
        try {
            long count = employeeService.count();
            return Result.success("统计成功", count);
        } catch (Exception e) {
            log.error("统计员工数量异常: ", e);
            return Result.error("统计员工数量失败: " + e.getMessage());
        }
    }

    /**
     * 按部门统计员工数量
     */
    @GetMapping("/count-by-department")
    public Result<List<Object>> countByDepartment() {
        try {
            QueryWrapper<Employee> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("department, COUNT(*) as count")
                    .groupBy("department")
                    .orderByDesc("count");

            List<Object> result = Collections.singletonList(employeeService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按部门统计员工异常: ", e);
            return Result.error("按部门统计失败: " + e.getMessage());
        }
    }

    /**
     * 按职位统计员工数量
     */
    @GetMapping("/count-by-position")
    public Result<List<Object>> countByPosition() {
        try {
            QueryWrapper<Employee> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("position, COUNT(*) as count")
                    .groupBy("position")
                    .orderByDesc("count");

            List<Object> result = Collections.singletonList(employeeService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按职位统计员工异常: ", e);
            return Result.error("按职位统计失败: " + e.getMessage());
        }
    }

    /**
     * 按状态统计员工数量
     */
    @GetMapping("/count-by-status")
    public Result<List<Object>> countByStatus() {
        try {
            QueryWrapper<Employee> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("is_active, COUNT(*) as count")
                    .groupBy("is_active")
                    .orderByAsc("is_active");

            List<Object> result = Collections.singletonList(employeeService.listMaps(queryWrapper));
            return Result.success("统计成功", result);
        } catch (Exception e) {
            log.error("按状态统计员工异常: ", e);
            return Result.error("按状态统计失败: " + e.getMessage());
        }
    }

    /**
     * 检查员工编号是否已存在
     */
    @GetMapping("/check-code")
    public Result<Boolean> checkEmployeeCodeExists(
            @RequestParam String employeeCode,
            @RequestParam(required = false) Integer excludeId) {
        try {
            LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<Employee>()
                    .eq(Employee::getEmployeeCode, employeeCode);

            if (excludeId != null) {
                queryWrapper.ne(Employee::getEmployeeId, excludeId);
            }

            long count = employeeService.count(queryWrapper);
            return Result.success("检查成功", count > 0);
        } catch (Exception e) {
            log.error("检查员工编号异常: ", e);
            return Result.error("检查员工编号失败: " + e.getMessage());
        }
    }

    /**
     * 检查邮箱是否已存在
     */
    @GetMapping("/check-email")
    public Result<Boolean> checkEmailExists(
            @RequestParam String email,
            @RequestParam(required = false) Integer excludeId) {
        try {
            LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<Employee>()
                    .eq(Employee::getEmail, email);

            if (excludeId != null) {
                queryWrapper.ne(Employee::getEmployeeId, excludeId);
            }

            long count = employeeService.count(queryWrapper);
            return Result.success("检查成功", count > 0);
        } catch (Exception e) {
            log.error("检查邮箱异常: ", e);
            return Result.error("检查邮箱失败: " + e.getMessage());
        }
    }
}