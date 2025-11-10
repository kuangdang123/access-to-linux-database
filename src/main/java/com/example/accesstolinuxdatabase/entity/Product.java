package com.example.accesstolinuxdatabase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("products")
public class Product {
    @TableId(value = "product_id", type = IdType.AUTO)
    private int product_id;
    @TableField("product_name")
    private String productName;
    @TableField("description")
    private String description;
    @TableField("category_id")
    private int categoryId;
    @TableField("price")
    private Double price;
    @TableField("stock_quantity")
    private Integer stockQuantity;
    @TableField("sku")
    private String sku;
    @TableField("is_active")
    private int is_active;
    @TableField("created_at")
    private Date createdAt;
}
