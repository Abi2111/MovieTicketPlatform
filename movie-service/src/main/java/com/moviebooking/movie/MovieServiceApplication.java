package com.moviebooking.movie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.moviebooking")
public class MovieServiceApplication {
    public static void main(String[] args) { com.moviebooking.common.config.AppTimeZone.apply(); SpringApplication.run(MovieServiceApplication.class, args); }
}
