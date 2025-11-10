package com.example.accesstolinuxdatabase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.accesstolinuxdatabase.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {
    List<Category> getCategoryPath(Integer categoryId);
}

