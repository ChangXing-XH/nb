package com.example.recruitment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.recruitment.entity.Application;
import org.apache.ibatis.annotations.Mapper;

/**
 * 投递记录数据访问层接口
 * 继承MyBatis Plus的BaseMapper，提供基础的CRUD操作
 * 
 * @author system
 */
@Mapper
public interface ApplicationMapper extends BaseMapper<Application> {
}









