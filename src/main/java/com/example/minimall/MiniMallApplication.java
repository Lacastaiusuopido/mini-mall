package com.example.minimall;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 迷你商城的启动入口
 */
@MapperScan("com.example.minimall.infrastructure.persistence.mapper")
@SpringBootApplication
public class MiniMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(MiniMallApplication.class, args);
    }
}
