package com.moviebooking.notification.service;

import com.moviebooking.common.dto.PageResponse;
import com.moviebooking.notification.dto.NotificationRequest;
import com.moviebooking.notification.entity.Notification;
import com.moviebooking.notification.event.EmailRequestedEvent;
import com.moviebooking.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final NotificationRepository repository;
    private final ApplicationEventPublisher publisher;

    /** Stores the notification and publishes an event; the actual "sending" happens asynchronously. */
    @Transactional
    public Notification accept(NotificationRequest r) {
        Notification n = new Notification();
        n.setRecipient(r.getTo());
        n.setType(r.getType());
        n.setSubject(r.getSubject());
        n.setBody(r.getBody());
        n.setStatus("QUEUED");
        repository.save(n);
        publisher.publishEvent(new EmailRequestedEvent(n.getId()));
        return n;
    }

    @Transactional
    public void simulateSend(Long id) {
        repository.findById(id).ifPresent(n -> {
            log.info("\n=========== EMAIL (simulated) ===========\nTo: {}\nSubject: {}\n{}\n=========================================",
                    n.getRecipient(), n.getSubject(), n.getBody());
            n.setStatus("SENT");
            n.setSentAt(LocalDateTime.now());
        });
    }

    @Transactional(readOnly = true)
    public PageResponse<Notification> list(Pageable pageable) {
        return PageResponse.of(repository.findAll(pageable), n -> n);
    }
}
