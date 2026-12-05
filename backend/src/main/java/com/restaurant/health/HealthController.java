package com.restaurant.health;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Exposes a lightweight application status endpoint. */
@RestController
@RequestMapping("/api/v1")
public class HealthController {
    /** Returns API status. @return status payload */
    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of("application", "restaurant-api", "status", "UP");
    }
}
