package com.ship.management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ShipManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShipManagementApplication.class, args);
    }
}