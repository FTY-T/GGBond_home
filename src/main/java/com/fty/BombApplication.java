package com.fty;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.fty.mapper")
public class BombApplication {
    public static void main(String[] args) {
        SpringApplication.run(BombApplication.class, args);
    }
}