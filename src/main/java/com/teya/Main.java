package com.teya;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main class for the Simple Ledger Application.
 * This is a Spring Boot application that provides REST APIs for basic ledger operations.
 */
@SpringBootApplication
public class Main {
    
    public static void main(String[] args) {
        System.out.println("Starting Simple Ledger Application...");
        SpringApplication.run(Main.class, args);
        System.out.println("Simple Ledger Application started successfully!");
        System.out.println("API endpoints available at: http://localhost:8080/api/ledger/");
        System.out.println("Health check: http://localhost:8080/api/ledger/health");
    }
} 