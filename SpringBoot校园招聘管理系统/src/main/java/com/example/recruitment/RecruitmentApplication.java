package com.example.recruitment;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 校园招聘管理系统主启动类
 * 
 * @author system
 * @SpringBootApplication 标识为Spring Boot应用
 * @MapperScan 扫描指定包下的Mapper接口，使其能够被Spring管理
 */
@SpringBootApplication
@MapperScan("com.example.recruitment.mapper")
public class RecruitmentApplication {

    /**
     * 应用程序入口
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(RecruitmentApplication.class, args);
    }
}

