package com.example.accesstolinuxdatabase;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.accesstolinuxdatabase.mapper")
public class AccessToLinuxDatabaseApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccessToLinuxDatabaseApplication.class, args);
    }

}
