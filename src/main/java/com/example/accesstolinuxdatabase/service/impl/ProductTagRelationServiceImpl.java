package com.example.accesstolinuxdatabase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.accesstolinuxdatabase.entity.Order;
import com.example.accesstolinuxdatabase.entity.ProductTagRelation;
import com.example.accesstolinuxdatabase.mapper.OrderMapper;
import com.example.accesstolinuxdatabase.mapper.ProductTagRelationMapper;
import com.example.accesstolinuxdatabase.service.OrderService;
import com.example.accesstolinuxdatabase.service.ProductTagRelationService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class ProductTagRelationServiceImpl extends ServiceImpl<ProductTagRelationMapper, ProductTagRelation> implements ProductTagRelationService {
    @Override
    public List<Object> getPopularTags(Integer topN) {
        QueryWrapper<ProductTagRelation> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("tag_id, COUNT(*) as usage_count")
                .groupBy("tag_id")
                .orderByDesc("usage_count")
                .last("LIMIT " + topN);

        return Collections.singletonList(this.listMaps(queryWrapper));
    }
}
