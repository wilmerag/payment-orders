package com.bank.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Payment Order Service Application.
 * Spring Boot application with JPA and MVC Hexagonal Architecture.
 */
@SpringBootApplication
@EnableJpaRepositories
public class PaymentOrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentOrderServiceApplication.class, args);
    }
}
