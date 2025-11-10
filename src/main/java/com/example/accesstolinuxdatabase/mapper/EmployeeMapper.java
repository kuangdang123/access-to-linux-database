package com.example.accesstolinuxdatabase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.accesstolinuxdatabase.entity.Customer;
import com.example.accesstolinuxdatabase.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {

}
