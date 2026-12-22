package com.isininis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.oauth2.client.servlet.OAuth2ClientAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = OAuth2ClientAutoConfiguration.class)
@EnableScheduling
public class IsinIsApplication {
    public static void main(String[] args) {
        SpringApplication.run(IsinIsApplication.class, args);
    }
}
