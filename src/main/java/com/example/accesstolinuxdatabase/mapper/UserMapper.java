package com.example.accesstolinuxdatabase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.accesstolinuxdatabase.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {

}
