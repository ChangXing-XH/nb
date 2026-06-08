package com.example.recruitment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 职位实体类
 * 对应数据库job表
 * 
 * @author system
 */
@Data
@NoArgsConstructor
@TableName("job")
public class Job {
    
    /** 职位ID，主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 公司用户ID，外键关联user表 */
    private Long companyId;
    
    /** 职位名称 */
    private String title;
    
    /** 职位描述 */
    private String description;
    
    /** 职位要求 */
    private String requirements;
    
    /** 最低薪资 */
    private BigDecimal salaryMin;
    
    /** 最高薪资 */
    private BigDecimal salaryMax;
    
    /** 工作地点 */
    private String location;
    
    /** 工作类型（全职/兼职/实习） */
    private String workType;
    
    /** 状态：1-发布，0-下架 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 薪资范围（展示字段，不入库） */
    @TableField(exist = false)
    private String salaryRange;

    /** 公司名称（展示字段，不入库） */
    @TableField(exist = false)
    private String companyName;
}

