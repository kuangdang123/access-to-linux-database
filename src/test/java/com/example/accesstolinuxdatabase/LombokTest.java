package com.example.accesstolinuxdatabase;

import com.example.accesstolinuxdatabase.entity.User;
import lombok.Data;

public class LombokTest {
    public static void main(String[] args) {
        TestClass obj = new TestClass();
        obj.setName("Test");
        System.out.println(obj.getName());
        System.out.println(obj.toString());
    }
}

@Data
class TestClass {
    private String name;
    private Integer value;
}
