package com.example.ecommerce_be;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan("com.example.ecommerce_be.model")
@EnableJpaRepositories("com.example.ecommerce_be.repository")
public class EcommerceBeApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceBeApplication.class, args);
    }

}
