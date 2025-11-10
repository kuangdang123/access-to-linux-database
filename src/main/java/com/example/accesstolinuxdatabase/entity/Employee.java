package com.example.accesstolinuxdatabase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("employees")
public class Employee {
    @TableId(value = "employee_id", type = IdType.AUTO)
    private int employeeId;
    @TableField("user_account_id")
    private int userAccountId;
    @TableField("employee_code")
    private String employeeCode;
    @TableField("full_name")
    private String fullName;
    @TableField("department")
    private String department;
    @TableField("position")
    private String position;
    @TableField("hire_date")
    private Date hireDate;
    @TableField("email")
    private String email;
    @TableField("is_active")
    private int isActive;
    @TableField("created_at")
    private Date createdAt;
}
