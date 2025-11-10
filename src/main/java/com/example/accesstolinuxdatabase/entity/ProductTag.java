package com.example.accesstolinuxdatabase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("product_tags")
public class ProductTag {
    @TableId(value = "tag_id", type = IdType.AUTO)
    private int tagId;
    @TableField("tag_name")
    private String tagName;
    @TableField("tag_type")
    private String tagType;
    @TableField("created_at")
    private Date createdAt;
}