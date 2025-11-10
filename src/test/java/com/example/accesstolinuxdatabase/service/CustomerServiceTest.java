package com.example.accesstolinuxdatabase.service;

import com.example.accesstolinuxdatabase.entity.Customer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class CustomerServiceTest {
    @Autowired
    private CustomerService customerService;
    @Test
    public void TestGetAllCustomers() {
        List<Customer> customers = customerService.list();
        System.out.println(customers);
    }
}