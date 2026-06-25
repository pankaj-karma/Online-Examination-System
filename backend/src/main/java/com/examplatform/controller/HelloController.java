package com.examplatform.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173") // Allows your React frontend to read this data safely
public class HelloController {

    @GetMapping("/hello")
    public Map<String, String> sayHello() {
        return Map.of(
            "message", "Hello from Backend! Initial setup is complete.",
            "status", "SUCCESS",
            "timestamp", String.valueOf(System.currentTimeMillis())
        );
    }
}