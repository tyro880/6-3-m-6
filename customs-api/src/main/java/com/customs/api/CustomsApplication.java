package com.customs.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.customs")
@EntityScan(basePackages = "com.customs.domain")
@EnableJpaRepositories(basePackages = "com.customs.domain")
public class CustomsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomsApplication.class, args);
    }
}
