package com.example.accesstolinuxdatabase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.accesstolinuxdatabase.entity.ProductTag;
import com.example.accesstolinuxdatabase.mapper.ProductTagMapper;
import com.example.accesstolinuxdatabase.service.ProductTagService;
import org.springframework.stereotype.Service;

@Service
public class ProductTagServiceImpl extends ServiceImpl<ProductTagMapper, ProductTag> implements ProductTagService {

}
