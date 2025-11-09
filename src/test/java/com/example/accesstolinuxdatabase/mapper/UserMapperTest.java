package com.example.accesstolinuxdatabase.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.accesstolinuxdatabase.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class UserMapperTest {
    @Autowired
    private UserMapper userMapper;
    @Test
    void testSelectById() {
        User user = userMapper.selectById(18);
        System.out.println("user: " + user);
    }

    @Test
    void testQueryWrapper(){
        // 1. 构建查询条件
        QueryWrapper<User> wrapper = new QueryWrapper<User>()
                .select("id", "account", "password", "birthday");
        // 2. 查询
        List<User> users = userMapper.selectList(wrapper);
        // 使用 Jackson 转换为 JSON 字符串
        ObjectMapper mapper = new ObjectMapper();
        users.forEach(user -> {
            try {
                System.out.println(mapper.writeValueAsString(user));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        users.forEach(System.out::println);
    }
}