package com.example.carrerbriage;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@MapperScan("com.example.carrerbriage.mapper")
@ConfigurationPropertiesScan
public class CarrerBriageApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarrerBriageApplication.class, args);
    }

}
