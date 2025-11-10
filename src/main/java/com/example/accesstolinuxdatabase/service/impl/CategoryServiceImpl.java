package com.example.accesstolinuxdatabase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.accesstolinuxdatabase.entity.Category;
import com.example.accesstolinuxdatabase.mapper.CategoryMapper;
import com.example.accesstolinuxdatabase.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
    @Override
    public List<Category> getCategoryPath(Integer categoryId) {
        List<Category> path = new ArrayList<>();
        Category current = this.getById(categoryId);

        while (current != null) {
            path.add(0, current); // 添加到开头，保证顺序从根到当前

            if (current.getParentCategoryId() == 0) {
                break;
            }

            current = this.getById(current.getParentCategoryId());
        }

        return path;
    }
}
