package com.example.accesstolinuxdatabase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.accesstolinuxdatabase.entity.Order;
import com.example.accesstolinuxdatabase.entity.OrderItem;
import com.example.accesstolinuxdatabase.mapper.OrderItemMapper;
import com.example.accesstolinuxdatabase.mapper.OrderMapper;
import com.example.accesstolinuxdatabase.service.OrderItemService;
import com.example.accesstolinuxdatabase.service.OrderService;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
}
