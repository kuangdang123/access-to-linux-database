package com.example.accesstolinuxdatabase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.accesstolinuxdatabase.entity.City;
import com.example.accesstolinuxdatabase.mapper.CityMapper;
import com.example.accesstolinuxdatabase.service.CityService;
import org.springframework.stereotype.Service;

@Service
public class CityServiceImpl extends ServiceImpl<CityMapper, City> implements CityService {

}
