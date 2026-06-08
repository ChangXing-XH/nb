package com.example.recruitment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@TableName("job_fair")
public class JobFair {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private LocalDate fairDate;
    private String location;
    private Integer capacity;
    private Integer companyCount;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
