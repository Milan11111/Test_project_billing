package com.restaurant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/** Boots the Restaurant Management REST API. */
@SpringBootApplication
@EnableCaching
public class RestaurantApplication {
    /** Starts the Spring application context. @param args command-line arguments */
    public static void main(String[] args) {
        SpringApplication.run(RestaurantApplication.class, args);
    }
}
