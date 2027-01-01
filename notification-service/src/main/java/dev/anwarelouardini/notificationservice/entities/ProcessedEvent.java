package dev.anwarelouardini.notificationservice.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_processed_event_event_id", columnNames = "eventId"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProcessedEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String eventId;
    @Column(nullable = false)
    private Instant processedAt;
}
