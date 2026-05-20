package com.bloodbank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BloodBankApplication {
    public static void main(String[] args) {
        SpringApplication.run(BloodBankApplication.class, args);
        System.out.println("\n==========================================");
        System.out.println(" AI Blood Bank System Started Successfully");
        System.out.println(" URL: http://localhost:8080");
        System.out.println(" Swagger: http://localhost:8080/swagger-ui.html");
        System.out.println("==========================================\n");
    }
}
