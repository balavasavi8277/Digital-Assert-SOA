package com.digitalasset.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "eureka.client.enabled=false",
    "management.endpoints.web.exposure.include=health,info,gateway"
})
class GatewayConfigurationIntegrationTest {
    @Autowired Environment environment;

    @Test
    void gatewayRoutesPointToRegisteredMicroservices() {
        assertThat(environment.getProperty("spring.cloud.gateway.routes[0].uri")).isEqualTo("lb://ASSET-SERVICE");
        assertThat(environment.getProperty("spring.cloud.gateway.routes[1].uri")).isEqualTo("lb://USER-SERVICE");
        assertThat(environment.getProperty("spring.cloud.gateway.routes[2].uri")).isEqualTo("lb://USER-SERVICE");
        assertThat(environment.getProperty("server.port")).isEqualTo("8000");
    }

    @Test
    void gatewayHasConnectionAndResponseTimeouts() {
        assertThat(environment.getProperty("spring.cloud.gateway.httpclient.connect-timeout")).isEqualTo("3000");
        assertThat(environment.getProperty("spring.cloud.gateway.httpclient.response-timeout")).isEqualTo("10s");
    }
}
