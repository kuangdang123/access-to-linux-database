package com.example.accesstolinuxdatabase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("orders")
public class Order {
    @TableId(value = "order_id", type = IdType.AUTO)
    private int orderId;
    @TableField("customer_id")
    private int customerId;
    @TableField("employee_id")
    private int employeeId;
    @TableField("order_date")
    private Date orderDate;
    @TableField("total_amount")
    private double totalAmount;
    @TableField("status")
    private String status;
    @TableField("shipping_address")
    private String shippingAddress;
    @TableField("payment_method")
    private String paymentMethod;
    @TableField("created_at")
    private Date createdAt;
}
