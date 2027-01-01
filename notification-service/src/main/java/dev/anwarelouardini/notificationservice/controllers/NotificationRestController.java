package dev.anwarelouardini.notificationservice.controllers;

import dev.anwarelouardini.notificationservice.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class NotificationRestController {
    private final NotificationService notificationService;

    public NotificationRestController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/notifications/me")
    public List<NotificationResponse> findMyNotifications(@AuthenticationPrincipal Jwt jwt) {
        return notificationService.findByCustomer(jwt.getSubject()).stream()
                .map(NotificationResponse::from)
                .toList();
    }

}
