package com.example.accesstolinuxdatabase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.accesstolinuxdatabase.entity.City;
import com.example.accesstolinuxdatabase.service.CityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 相当与一个测试类
 * */

@RequestMapping("/citys")
@RestController
public class HelloController {
    @GetMapping
    public String hello(){
        return "hello world";
    }

    @Autowired
    private CityService cityService;    // 注入服接口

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

    // 查询
    @GetMapping("/list")
    public List<City> list() {
        return cityService.list();
    }

    // 新增
    @PostMapping("/save")
    public String save(@RequestBody City city) {
        boolean res = cityService.save(city);
        if(res) {return "success: " + city.toString();}
        else{return "error";}
    }

    // 修改
    @PostMapping("/mod")
    public String mod(@RequestBody City city) {
        boolean res = cityService.updateById(city);
        if(res) {return "success: " + city.toString();}
        else{return "error";}
    }

    // 新增或修改
    @PostMapping("/saveormod")
    public String saveOrMod(@RequestBody City city) {
        boolean res = cityService.saveOrUpdate(city);   // 存在则更改，不存在则添加
        if(res) {return "success: " + city.toString();}
        else{return "error";}
    }

    // 删除
    @DeleteMapping("/delete")
    public boolean delete(Integer id) {
        return cityService.removeById(id);
    }

    // 模糊查询
    @PostMapping("/listP")
    public List<City> listP(@RequestBody City city) {
        LambdaQueryWrapper<City> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.like(City::getCountrycode, city.getCountrycode());
        return cityService.list(lambdaQueryWrapper);
    }
}
