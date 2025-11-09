package com.example.accesstolinuxdatabase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("user")
public class User {
    @TableId(value = "id", type = IdType.AUTO)
    private int id;
    @TableField("account")
    private String account;
    @TableField("password")
    private String password;
    @TableField("name")
    private String name;
    @TableField("birthday")
    private Date birthday;
    @TableField("sex")
    private String sex;
    @TableField("phone")
    private String phone;

    @TableField("roleId")
    private String roleId;
    @TableField("isValid")
    private String isValid;

    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", account='" + account + '\'' +
                ", name='" + name + '\'' +
                ", birthday=" + birthday +
                '}';
    }
}

