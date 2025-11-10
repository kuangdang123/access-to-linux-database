package com.example.accesstolinuxdatabase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("order_items")
public class OrderItem {
    @TableId(value = "order_item_id", type = IdType.AUTO)
    private int orderItemId;
    @TableField("order_id")
    private int orderId;
    @TableField("product_id")
    private int productId;
    @TableField("quantity")
    private int quantity;
    @TableField("unit_price")
    private double unitPrice;
    @TableField("discount")
    private double discount;
    @TableField("subtotal")
    private double subtotal;
    @TableField("created_at")
    private Date createdAt;
}
