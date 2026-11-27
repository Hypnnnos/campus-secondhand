package com.campus.secondhand;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 【文件职责】开启自动配置、Mapper 扫描、定时任务
 * 【所在层】启动类
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@EnableScheduling
@MapperScan("com.campus.secondhand.mapper")
@SpringBootApplication
public class SecondhandApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecondhandApplication.class, args);
    }
}
