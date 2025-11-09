package com.example.accesstolinuxdatabase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("city")
public class City {
    @TableId(value = "ID", type = IdType.AUTO)
    private int id;
    @TableField("Name")
    private String name;
    @TableField("CountryCode")
    private String countrycode;
    @TableField("District")
    private String district;
    @TableField("Population")
    private int population;
}
