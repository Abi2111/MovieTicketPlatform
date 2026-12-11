package com.moviebooking.chatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.moviebooking")
@EnableFeignClients
public class ChatbotServiceApplication {
    public static void main(String[] args) { com.moviebooking.common.config.AppTimeZone.apply(); SpringApplication.run(ChatbotServiceApplication.class, args); }
}
