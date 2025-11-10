package com.example.accesstolinuxdatabase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.accesstolinuxdatabase.entity.Customer;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {

}
