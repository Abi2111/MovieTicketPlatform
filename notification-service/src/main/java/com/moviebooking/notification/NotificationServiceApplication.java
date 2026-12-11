package com.moviebooking.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication(scanBasePackages = "com.moviebooking")
@EnableAsync
public class NotificationServiceApplication {
    public static void main(String[] args) { com.moviebooking.common.config.AppTimeZone.apply(); SpringApplication.run(NotificationServiceApplication.class, args); }
}
