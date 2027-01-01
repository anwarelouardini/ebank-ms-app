package dev.anwarelouardini.notificationservice.service;

import dev.anwarelouardini.notificationservice.entities.Notification;
import dev.anwarelouardini.notificationservice.entities.ProcessedEvent;
import dev.anwarelouardini.notificationservice.events.CreditDecidedEvent;
import dev.anwarelouardini.notificationservice.repository.NotificationRepository;
import dev.anwarelouardini.notificationservice.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.Instant;
import java.util.List;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final ProcessedEventRepository processedEventRepository;

    public NotificationService(NotificationRepository notificationRepository, ProcessedEventRepository processedEventRepository) {
        this.notificationRepository = notificationRepository;
        this.processedEventRepository = processedEventRepository;
    }

    // L'événement traité et la notification sont enregistrés ensemble, ou pas du tout
    @Transactional
    public void handle(CreditDecidedEvent event) {
        validate(event);
        if (processedEventRepository.existsByEventId(event.eventId())) {
            log.info("Événement {} déjà traité, ignoré", event.eventId());
            return;
        }
        processedEventRepository.save(ProcessedEvent.builder()
                .eventId(event.eventId())
                .processedAt(Instant.now())
                .build());
        notificationRepository.save(Notification.builder()
                .customerId(event.customerId())
                .reference(event.reference())
                .status(event.status())
                .reason(event.reason())
                .decidedAt(event.occurredAt())
                .build());
        log.info("Notification créée pour la demande {}", event.reference());
    }

    @Transactional(readOnly = true)
    public List<Notification> findByCustomer(String customerId) {
        return notificationRepository.findByCustomerIdOrderByDecidedAtDesc(customerId);
    }

    private void validate(CreditDecidedEvent event) {
        Assert.hasText(event.eventId(), "eventId manquant");
        Assert.hasText(event.reference(), "reference manquante");
        Assert.hasText(event.customerId(), "customerId manquant");
        Assert.notNull(event.status(), "status manquant");
        Assert.notNull(event.occurredAt(), "occurredAt manquant");
    }

}
