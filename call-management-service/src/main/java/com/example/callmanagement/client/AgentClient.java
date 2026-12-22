package com.example.callmanagement.client;

import com.example.callmanagement.exception.ReferencedEntityNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class AgentClient {

    private final RestClient restClient;

    public AgentClient(
            @Qualifier("agentRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public void validateAgent(String agentId) {

        try {
            restClient.get()
                    .uri("/api/v1/agents/{id}", agentId)
                    .retrieve()
                    .toBodilessEntity();

        } catch (HttpClientErrorException.NotFound ex) {
            throw new ReferencedEntityNotFoundException(
                    "Agent not found with ID: " + agentId
            );
        }
    }
}