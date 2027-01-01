package dev.anwarelouardini.notificationservice.controllers;

import dev.anwarelouardini.notificationservice.entities.Notification;
import dev.anwarelouardini.notificationservice.events.CreditStatus;
import dev.anwarelouardini.notificationservice.security.SecurityConfig;
import dev.anwarelouardini.notificationservice.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationRestController.class)
@Import(SecurityConfig.class)
class NotificationRestControllerTests {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private NotificationService notificationService;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void refuseUneRequeteSansToken() throws Exception {
        mockMvc.perform(get("/notifications/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void refuseUnConseiller() throws Exception {
        givenToken("conseiller", "CONSEILLER");

        mockMvc.perform(get("/notifications/me").header("Authorization", "Bearer token"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(notificationService);
    }

    @Test
    void renvoieLesNotificationsDuClientConnecte() throws Exception {
        givenToken("client", "CLIENT");
        when(notificationService.findByCustomer("client")).thenReturn(List.of(Notification.builder()
                .id(1L).customerId("client").reference("CR-1").status(CreditStatus.ACCEPTED)
                .reason("Dossier complet").decidedAt(Instant.parse("2027-01-02T10:00:00Z")).build()));

        mockMvc.perform(get("/notifications/me").header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].reference").value("CR-1"))
                .andExpect(jsonPath("$[0].status").value("ACCEPTED"))
                .andExpect(jsonPath("$[0].decidedAt").value("2027-01-02T10:00:00Z"));
    }

    private void givenToken(String subject, String role) {
        when(jwtDecoder.decode("token")).thenReturn(Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject(subject)
                .claim("realm_access", Map.of("roles", List.of(role)))
                .build());
    }

}
