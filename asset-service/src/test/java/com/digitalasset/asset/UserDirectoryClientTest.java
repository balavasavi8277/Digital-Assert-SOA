package com.digitalasset.asset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.digitalasset.asset.client.UserDirectoryClient;
import com.digitalasset.asset.client.UserDirectoryClient.OwnerStatus;

class UserDirectoryClientTest {

    private static final String BASE = "http://user-service:8001";

    private MockRestServiceServer server;
    private LoadBalancerClient loadBalancer;
    private UserDirectoryClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        loadBalancer = mock(LoadBalancerClient.class);
        when(loadBalancer.choose("USER-SERVICE"))
            .thenReturn(new DefaultServiceInstance("user-1", "USER-SERVICE", "user-service", 8001, false));
        client = new UserDirectoryClient(loadBalancer, builder, "USER-SERVICE");
    }

    @Test
    void registeredUserIsVerifiedAndJwtIsForwarded() {
        server.expect(requestTo(BASE + "/api/users/by-username/alice"))
            .andExpect(method(HttpMethod.GET))
            .andExpect(header("Authorization", "Bearer abc"))
            .andRespond(withSuccess("{\"id\":1,\"username\":\"alice\"}", MediaType.APPLICATION_JSON));

        assertThat(client.lookupOwner("alice", "Bearer abc")).isEqualTo(OwnerStatus.VERIFIED);
        server.verify();
    }

    @Test
    void unknownUserIsReportedAsNotFound() {
        server.expect(requestTo(BASE + "/api/users/by-username/ghost"))
            .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThat(client.lookupOwner("ghost", "Bearer abc")).isEqualTo(OwnerStatus.NOT_FOUND);
        server.verify();
    }

    @Test
    void serverErrorMeansUserServiceUnavailable() {
        server.expect(requestTo(BASE + "/api/users/by-username/alice"))
            .andRespond(withServerError());

        assertThat(client.lookupOwner("alice", "Bearer abc")).isEqualTo(OwnerStatus.UNAVAILABLE);
        server.verify();
    }

    @Test
    void rejectedTokenMeansUnavailableNotVerified() {
        server.expect(requestTo(BASE + "/api/users/by-username/alice"))
            .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThat(client.lookupOwner("alice", "Bearer expired")).isEqualTo(OwnerStatus.UNAVAILABLE);
        server.verify();
    }

    @Test
    void noRegisteredInstanceMeansUnavailable() {
        when(loadBalancer.choose("USER-SERVICE")).thenReturn(null);

        assertThat(client.lookupOwner("alice", "Bearer abc")).isEqualTo(OwnerStatus.UNAVAILABLE);
        server.verify();
    }
}
