package com.example.recruitment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 投递记录实体类
 * 对应数据库application表
 * 
 * @author system
 */
@Data
@NoArgsConstructor
@TableName("application")
public class Application {
    
    /** 投递记录ID，主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 学生用户ID，外键关联user表 */
    private Long studentId;
    
    /** 职位ID，外键关联job表 */
    private Long jobId;
    
    /** 简历ID，外键关联resume表 */
    private Long resumeId;
    
    /** 申请状态：pending-待处理, approved-已通过, rejected-已拒绝, interviewed-已面试, offered-已录用 */
    private String status;
    
    /** 申请时间 */
    private LocalDateTime applyTime;
    
    /** 审核时间 */
    private LocalDateTime reviewTime;
    
    /** 备注 */
    private String remark;

    /** 非持久字段：岗位信息 */
    @TableField(exist = false)
    private Job job;

    /** 非持久字段：简历信息 */
    @TableField(exist = false)
    private Resume resume;

    /** 非持久字段：学生信息 */
    @TableField(exist = false)
    private User student;
}









