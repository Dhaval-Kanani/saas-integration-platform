package com.cloudeagle.integration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class IntegrationBuilderApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntegrationBuilderApplication.class, args);
    }
}
