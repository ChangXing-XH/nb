package com.example.recruitment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.recruitment.entity.Resume;
import org.apache.ibatis.annotations.Mapper;

/**
 * 简历数据访问层接口
 * 继承MyBatis Plus的BaseMapper，提供基础的CRUD操作
 * 
 * @author system
 */
@Mapper
public interface ResumeMapper extends BaseMapper<Resume> {
}









