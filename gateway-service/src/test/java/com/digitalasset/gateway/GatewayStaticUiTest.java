package com.digitalasset.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "eureka.client.enabled=false"
})
class GatewayStaticUiTest {

    @Autowired WebTestClient client;

    @Test
    void gatewayServesTheDemoUserInterface() {
        client.get().uri("/index.html").exchange()
            .expectStatus().isOk()
            .expectBody(String.class)
            .value(body -> assertThat(body).contains("Digital Asset Management").contains("/api/assets/search"));
    }
}
