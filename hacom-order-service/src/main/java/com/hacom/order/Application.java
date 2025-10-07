package com.hacom;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Hacom Service
 * 
 * This is a Spring Boot microservice following functional-first, modular, 
 * and reactive-ready paradigms with Java 17+ features.
 */
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
