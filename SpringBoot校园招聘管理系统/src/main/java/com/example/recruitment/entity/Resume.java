package com.example.recruitment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 简历实体类
 * 对应数据库resume表
 * 
 * @author system
 */
@Data
@NoArgsConstructor
@TableName("resume")
public class Resume {
    
    /** 简历ID，主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 学生用户ID，外键关联user表 */
    private Long studentId;
    
    /** 姓名 */
    private String name;
    
    /** 性别 */
    private String gender;
    
    /** 出生日期 */
    private LocalDate birthDate;
    
    /** 联系电话 */
    private String phone;
    
    /** 邮箱 */
    private String email;
    
    /** 学历 */
    private String education;
    
    /** 学校 */
    private String school;
    
    /** 专业 */
    private String major;
    
    /** 毕业时间 */
    private LocalDate graduationDate;
    
    /** 实习/工作经历 */
    private String experience;
    
    /** 技能 */
    private String skills;
    
    /** 自我介绍 */
    private String selfIntroduction;
    
    /** 附件URL */
    private String attachmentUrl;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}









