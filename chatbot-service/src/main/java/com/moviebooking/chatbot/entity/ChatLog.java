package com.moviebooking.chatbot.entity;

import com.moviebooking.common.audit.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Audit trail of questions/answers – useful later to review answers and improve the system prompt. */
@Entity @Table(name = "chat_logs")
@Getter @Setter @NoArgsConstructor
public class ChatLog extends Auditable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String userEmail;
    @Column(length = 1000)
    private String question;
    @Column(length = 4000)
    private String answer;
    private String source;
    private long latencyMs;
}
