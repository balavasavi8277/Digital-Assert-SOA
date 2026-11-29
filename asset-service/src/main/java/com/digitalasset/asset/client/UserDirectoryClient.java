package com.digitalasset.asset.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Calls User Service to check that an asset owner is a registered user.
 * The service address is looked up through Eureka (Spring Cloud LoadBalancer) on every call,
 * and the caller's JWT is forwarded because User Service protects its APIs with the same secret.
 */
@Component
public class UserDirectoryClient {

    public enum OwnerStatus { VERIFIED, NOT_FOUND, UNAVAILABLE }

    private static final Logger log = LoggerFactory.getLogger(UserDirectoryClient.class);

    private final LoadBalancerClient loadBalancer;
    private final RestClient.Builder builder;
    private final String serviceId;

    public UserDirectoryClient(LoadBalancerClient loadBalancer,
                               RestClient.Builder builder,
                               @Value("${app.user-service.id:USER-SERVICE}") String serviceId) {
        this.loadBalancer = loadBalancer;
        this.builder = builder;
        this.serviceId = serviceId;
    }

    public OwnerStatus lookupOwner(String username, String authorizationHeader) {
        try {
            ServiceInstance instance = loadBalancer.choose(serviceId);
            if (instance == null) {
                log.warn("No instance of {} registered in Eureka", serviceId);
                return OwnerStatus.UNAVAILABLE;
            }
            RestClient client = builder.clone().baseUrl(instance.getUri().toString()).build();
            RestClient.RequestHeadersSpec<?> request = client.get()
                    .uri("/api/users/by-username/{username}", username);
            if (authorizationHeader != null && !authorizationHeader.isBlank()) {
                request = request.header(HttpHeaders.AUTHORIZATION, authorizationHeader);
            }
            request.retrieve().toBodilessEntity();
            return OwnerStatus.VERIFIED;
        } catch (HttpClientErrorException.NotFound ex) {
            return OwnerStatus.NOT_FOUND;
        } catch (RuntimeException ex) {
            log.warn("User Service lookup failed for owner '{}': {}", username, ex.getMessage());
            return OwnerStatus.UNAVAILABLE;
        }
    }
}
