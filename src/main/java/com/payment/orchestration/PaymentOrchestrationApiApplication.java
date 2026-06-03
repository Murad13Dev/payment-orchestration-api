package com.payment.orchestration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
public class PaymentOrchestrationApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentOrchestrationApiApplication.class, args);
    }
}
