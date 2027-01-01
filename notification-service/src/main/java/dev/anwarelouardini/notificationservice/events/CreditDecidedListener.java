package dev.anwarelouardini.notificationservice.events;

import dev.anwarelouardini.notificationservice.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CreditDecidedListener {
    private final NotificationService notificationService;

    public CreditDecidedListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "${ebank.topics.credit-decided}")
    public void onCreditDecided(CreditDecidedEvent event) {
        notificationService.handle(event);
    }

}
