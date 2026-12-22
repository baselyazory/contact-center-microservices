package com.example.callmanagement.client;

import com.example.callmanagement.exception.ReferencedEntityNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class CustomerClient {

    private final RestClient restClient;

    public CustomerClient(
            @Qualifier("customerRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public void validateCustomer(String customerId) {

        try {
            restClient.get()
                    .uri("/api/v1/customers/{id}", customerId)
                    .retrieve()
                    .toBodilessEntity();

        } catch (HttpClientErrorException.NotFound ex) {
            throw new ReferencedEntityNotFoundException(
                    "Customer not found with ID: " + customerId
            );
        }
    }
}