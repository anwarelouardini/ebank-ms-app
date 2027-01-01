package dev.anwarelouardini.notificationservice.entities;

import dev.anwarelouardini.notificationservice.events.CreditStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(indexes = @Index(columnList = "customerId"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String customerId;
    @Column(nullable = false)
    private String reference;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CreditStatus status;
    @Column(length = 2000)
    private String reason;
    @Column(nullable = false)
    private Instant decidedAt;
}
