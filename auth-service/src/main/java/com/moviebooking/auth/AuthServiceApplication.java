package com.moviebooking.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.moviebooking")
public class AuthServiceApplication {
    public static void main(String[] args) { com.moviebooking.common.config.AppTimeZone.apply(); SpringApplication.run(AuthServiceApplication.class, args); }
}
