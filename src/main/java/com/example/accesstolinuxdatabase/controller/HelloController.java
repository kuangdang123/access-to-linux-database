package com.example.accesstolinuxdatabase.controller;

import com.example.accesstolinuxdatabase.entity.City;
import com.example.accesstolinuxdatabase.entity.User;
import com.example.accesstolinuxdatabase.mapper.CityMapper;
import com.example.accesstolinuxdatabase.mapper.UserMapper;
import com.example.accesstolinuxdatabase.service.CityService;
import com.example.accesstolinuxdatabase.service.UserService;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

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
    @Autowired
    private UserService userService;


    @Autowired
    private UserMapper userMapper;

    @GetMapping("/testrawjdbc")
    public void testRawJdbc() {
        // 使用原生 JDBC 测试
        List<Map<String, Object>> result = userMapper.selectMaps(null);
        System.out.println("原生查询结果数量: " + result.size());
        if (!result.isEmpty()) {
            System.out.println("第一条数据: " + result.get(0));
        }
    }

//    @GetMapping("/list")
//    public List<City> list() {
////        return cityService.list();
//        return userService.listAll();
//    }

    @GetMapping("/listuser")
    public List<User> listUser() {
        return userService.list();
    }

    @GetMapping("/getByID/{id}")
    public City getById(@PathVariable int id) {
        return cityService.getById(id);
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
