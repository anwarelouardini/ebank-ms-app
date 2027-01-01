package dev.anwarelouardini.notificationservice.events;

import java.time.Instant;

public record CreditDecidedEvent(
        String eventId,
        String reference,
        String customerId,
        String channel,
        CreditStatus status,
        String reason,
        Instant requestedAt,
        Instant occurredAt
) {
}
