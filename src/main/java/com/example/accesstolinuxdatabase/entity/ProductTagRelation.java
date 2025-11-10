package com.example.accesstolinuxdatabase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("product_tag_relations")
public class ProductTagRelation {

    @TableField("product_id")
    private Integer productId;

    @TableField("tag_id")
    private Integer tagId;

    @TableField("created_at")
    private Date createdAt;
}