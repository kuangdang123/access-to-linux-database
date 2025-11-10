package com.example.accesstolinuxdatabase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.accesstolinuxdatabase.entity.Customer;
import com.example.accesstolinuxdatabase.mapper.CustomerMapper;
import com.example.accesstolinuxdatabase.service.CustomerService;
import org.springframework.stereotype.Service;

@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {
}
