package com.classtask;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.classtask.mapper")
@EnableScheduling
public class ClassTaskApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClassTaskApplication.class, args);
    }
}
