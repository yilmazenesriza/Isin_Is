package com.isininis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class IsinIsApplication {
    public static void main(String[] args) {
        SpringApplication.run(IsinIsApplication.class, args);
    }
}
