package com.moviebooking.chatbot.repository;

import com.moviebooking.chatbot.entity.ChatLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatLogRepository extends JpaRepository<ChatLog, Long> {}
