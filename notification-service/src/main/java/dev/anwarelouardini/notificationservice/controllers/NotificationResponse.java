package dev.anwarelouardini.notificationservice.controllers;

import dev.anwarelouardini.notificationservice.entities.Notification;
import dev.anwarelouardini.notificationservice.events.CreditStatus;

import java.time.Instant;

public record NotificationResponse(Long id, String reference, CreditStatus status, String reason, Instant decidedAt) {

    static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getReference(),
                notification.getStatus(),
                notification.getReason(),
                notification.getDecidedAt());
    }

}
