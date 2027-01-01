package dev.anwarelouardini.notificationservice.repository;

import dev.anwarelouardini.notificationservice.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByCustomerIdOrderByDecidedAtDesc(String customerId);
}
