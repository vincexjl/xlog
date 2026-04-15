package com.blog.xlog;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.blog.xlog.mapper")
@EnableScheduling
public class XlogApplication {
    public static void main(String[] args) {
        SpringApplication.run(XlogApplication.class, args);
    }
}
