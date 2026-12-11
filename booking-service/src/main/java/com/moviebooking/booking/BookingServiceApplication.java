package com.moviebooking.booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.moviebooking")
@EnableFeignClients
@EnableAsync
@EnableScheduling
public class BookingServiceApplication {
    public static void main(String[] args) { com.moviebooking.common.config.AppTimeZone.apply(); SpringApplication.run(BookingServiceApplication.class, args); }
}
