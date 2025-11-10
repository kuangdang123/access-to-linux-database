package com.example.accesstolinuxdatabase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.accesstolinuxdatabase.entity.Order;
import com.example.accesstolinuxdatabase.entity.ProductTagRelation;

import java.util.List;


public interface ProductTagRelationService extends IService<ProductTagRelation> {
    /**
     * 获取热门标签
     */
    List<Object> getPopularTags(Integer topN);
}
