package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import jakarta.annotation.PostConstruct;

@SpringBootApplication
public class PaymentSystemApplication {

    public static void main(String[] args) {

        ConfigurableApplicationContext context =
                SpringApplication.run(PaymentSystemApplication.class, args);
    }

    @PostConstruct
    public void initialize() {
        System.out.println("PaymentSystemApplication has been initialized successfully");
    }
}
