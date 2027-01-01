package dev.anwarelouardini.configservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.config.environment.Environment;
import org.springframework.cloud.config.server.environment.EnvironmentRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ConfigServiceApplicationTests {

    @Autowired
    private EnvironmentRepository environmentRepository;

    @Test
    void sertLaConfigurationCommune() {
        Environment environment = environmentRepository.findOne("nouveau-service", "default", null);

        assertThat(environment.getPropertySources())
                .anySatisfy(source -> assertThat(source.getSource().keySet().toString())
                        .contains("spring.security.oauth2.resourceserver.jwt.issuer-uri"));
    }

}
