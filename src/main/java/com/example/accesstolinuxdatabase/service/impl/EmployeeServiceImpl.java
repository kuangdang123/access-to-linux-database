package com.example.accesstolinuxdatabase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.accesstolinuxdatabase.entity.Customer;
import com.example.accesstolinuxdatabase.entity.Employee;
import com.example.accesstolinuxdatabase.mapper.CustomerMapper;
import com.example.accesstolinuxdatabase.mapper.EmployeeMapper;
import com.example.accesstolinuxdatabase.service.CustomerService;
import com.example.accesstolinuxdatabase.service.EmployeeService;
import org.springframework.stereotype.Service;

@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {
}
