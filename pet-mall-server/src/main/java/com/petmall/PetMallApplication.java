package com.petmall;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.petmall.mapper")
public class PetMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetMallApplication.class, args);
    }
}
