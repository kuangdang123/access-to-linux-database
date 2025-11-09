package com.example.accesstolinuxdatabase.controller;

import com.example.accesstolinuxdatabase.entity.City;
import com.example.accesstolinuxdatabase.service.CityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 相当与一个测试类
 * */

@RestController
public class HelloController {
    @GetMapping
    public String hello(){
        return "hello world";
    }

    @Autowired
    private CityService cityService;    // 注入服接口


    @GetMapping("/list")
    public List<City> list() {
        return cityService.list();
    }

    @Autowired
    private DataSource dataSource;
    @GetMapping("/test-db")
    public String testDb(){
        try(Connection connection = dataSource.getConnection()){
            return "数据库连接成功";
        }
        catch (SQLException e){
            return "数据库连接失败:  " +  e.getMessage();
        }
    }
}
