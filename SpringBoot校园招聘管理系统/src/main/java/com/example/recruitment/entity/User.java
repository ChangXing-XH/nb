package com.example.recruitment.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库user表
 * 
 * @author system
 */
@Data
@NoArgsConstructor
@TableName("user")
public class User {
    
    /** 用户ID，主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 用户名，唯一 */
    private String username;
    
    /** 密码 */
    private String password;
    
    /** 姓名 */
    private String name;
    
    /** 用户角色：学生、公司、管理员 */
    @EnumValue
    private Role role;
    
    /** 邮箱 */
    private String email;
    
    /** 电话 */
    private String phone;

    /** 头像URL */
    private String avatarUrl;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /**
     * 用户角色枚举
     */
    public enum Role {
        /** 学生 */
        student, 
        /** 公司 */
        company, 
        /** 管理员 */
        admin
    }
}

