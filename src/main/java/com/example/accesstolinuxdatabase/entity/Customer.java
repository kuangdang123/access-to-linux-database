package com.example.accesstolinuxdatabase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("customers")
public class Customer {
    @TableId(value = "customer_id", type = IdType.AUTO)
    private int customerId;
    private String username;
    private String email;
    private String phone;
    @TableField("registration_date")
    private Date registrationDate;
    @TableField("loyalty_level")
    private String loyaltyLevel;
    @TableField("total_spent")
    private double totalSpent;
    @TableField("created_at")
    private Date createdAt;
}
