package com.example.rescueregistry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class RescueRegistryApplication {

    public static void main(String[] args) {
        SpringApplication.run(RescueRegistryApplication.class, args);
    }
}