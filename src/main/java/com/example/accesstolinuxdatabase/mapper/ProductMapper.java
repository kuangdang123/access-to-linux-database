package com.example.accesstolinuxdatabase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.accesstolinuxdatabase.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

}
