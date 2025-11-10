package com.example.accesstolinuxdatabase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("categories")
public class Category {
    @TableId(value = "category_id", type = IdType.AUTO)
    private int categoryId;
    @TableField("category_name")
    private String categoryName;
    @TableField("parent_category_id")
    private int parentCategoryId;
    @TableField("description")
    private String description;
    @TableField("created_at")
    private Date createdAt;
}
