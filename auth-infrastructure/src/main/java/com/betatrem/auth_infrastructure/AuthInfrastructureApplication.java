package com.betatrem.auth_infrastructure;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.betatrem")
public class AuthInfrastructureApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthInfrastructureApplication.class, args);
    }
}

