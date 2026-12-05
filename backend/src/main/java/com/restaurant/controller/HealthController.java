package com.restaurant.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Provides a simple application readiness endpoint. */
@RestController("helthCntr")
@RequestMapping("/api/v1")
public class HealthController {
    /** Returns API status information. */
    @GetMapping("/statusv2")
    public Map<String, String> status() {
        return Map.of("status", "UP", "application", "restaurant-management");
    }
}
