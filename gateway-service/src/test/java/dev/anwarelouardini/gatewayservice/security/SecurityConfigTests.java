package dev.anwarelouardini.gatewayservice.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockJwt;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.springSecurity;

@SpringBootTest
class SecurityConfigTests {

    @Autowired
    private ApplicationContext context;

    private WebTestClient client;

    @BeforeEach
    void setUp() {
        client = WebTestClient.bindToApplicationContext(context)
                .apply(springSecurity())
                .configureClient()
                .baseUrl("http://localhost:9999")
                .build();
    }

    @Test
    void refuseUneRequeteSansToken() {
        client.get().uri("/EBANK-SERVICE/accounts").exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void laissePasserUnUtilisateurConnecte() {
        // Aucun service n'est lancé pendant le test : 404 montre que la sécurité a laissé passer la requête
        client.mutateWith(mockJwt()).get().uri("/EBANK-SERVICE/accounts").exchange()
                .expectStatus().isNotFound();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/CUSTOMER-SERVICE/mcp", "/CUSTOMER-SERVICE/h2-console/login.do", "/EBANK-SERVICE/actuator/health"})
    void bloqueLesCheminsInternes(String path) {
        client.mutateWith(mockJwt()).get().uri(path).exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void accepteLesRequetesDuFrontAngular() {
        preflight("http://localhost:4200")
                .expectStatus().isOk()
                .expectHeader().valueEquals(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200");
    }

    @Test
    void refuseUneOrigineInconnue() {
        preflight("http://site-inconnu.test").expectStatus().isForbidden();
    }

    private WebTestClient.ResponseSpec preflight(String origin) {
        return client.options().uri("/EBANK-SERVICE/accounts")
                .header(HttpHeaders.ORIGIN, origin)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization")
                .exchange();
    }

}
