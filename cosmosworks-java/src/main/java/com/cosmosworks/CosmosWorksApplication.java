package com.cosmosworks;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.cosmosworks.mapper")
public class CosmosWorksApplication {

    public static void main(String[] args) {
        SpringApplication.run(CosmosWorksApplication.class, args);
    }
}