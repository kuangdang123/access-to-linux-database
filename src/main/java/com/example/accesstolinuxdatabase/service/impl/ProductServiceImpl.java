package com.example.accesstolinuxdatabase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.accesstolinuxdatabase.entity.Product;
import com.example.accesstolinuxdatabase.mapper.ProductMapper;
import com.example.accesstolinuxdatabase.service.ProductService;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

}
