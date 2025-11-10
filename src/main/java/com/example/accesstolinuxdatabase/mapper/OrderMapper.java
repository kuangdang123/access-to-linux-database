package com.example.accesstolinuxdatabase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.accesstolinuxdatabase.entity.Order;
import com.example.accesstolinuxdatabase.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

}
