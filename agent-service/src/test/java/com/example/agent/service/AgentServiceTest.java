package com.example.agent.service;

import com.example.agent.dto.CreateAgentRequest;
import com.example.agent.entity.Agent;
import com.example.agent.entity.AgentStatus;
import com.example.agent.repository.AgentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgentServiceTest {

    @Mock
    private AgentRepository repository;

    @InjectMocks
    private AgentService service;

    @Test
    void createAgentSuccessfully() {
        CreateAgentRequest request = new CreateAgentRequest(
                "Basel Elyazouri",
                "basel@example.com",
                "1001",
                "SUPPORT",
                AgentStatus.AVAILABLE
        );

        when(repository.save(any(Agent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Agent result = service.create(request);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("Basel Elyazouri", result.getFullName());
        assertEquals("basel@example.com", result.getEmail());
        assertEquals("1001", result.getExtension());
        assertEquals("SUPPORT", result.getRole());
        assertEquals(AgentStatus.AVAILABLE, result.getStatus());
        assertNotNull(result.getCreatedAt());

        verify(repository, times(1)).save(any(Agent.class));
    }

    @Test
    void getAgentSuccessfully() {
        Agent agent = new Agent(
                "Basel Elyazouri",
                "basel@example.com",
                "1001",
                "SUPPORT",
                AgentStatus.AVAILABLE
        );

        when(repository.findById(agent.getId()))
                .thenReturn(Optional.of(agent));

        Agent result = service.get(agent.getId());

        assertNotNull(result);
        assertEquals(agent.getId(), result.getId());
        assertEquals(agent.getFullName(), result.getFullName());
        assertEquals(agent.getStatus(), result.getStatus());

        verify(repository, times(1)).findById(agent.getId());
    }

    @Test
    void getAgentNotFound() {
        String agentId = "non-existing-id";

        when(repository.findById(agentId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.get(agentId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals(
                "Agent not found: " + agentId,
                exception.getReason()
        );

        verify(repository, times(1)).findById(agentId);
    }

    @Test
    void getAllAgentsSuccessfully() {
        List<Agent> agents = List.of(
                new Agent("Agent One", "one@example.com",
                        "1001", "SUPPORT", AgentStatus.AVAILABLE),
                new Agent("Agent Two", "two@example.com",
                        "1002", "SALES", AgentStatus.BUSY)
        );

        when(repository.findAll()).thenReturn(agents);

        List<Agent> result = service.all();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Agent One", result.get(0).getFullName());
        assertEquals("Agent Two", result.get(1).getFullName());

        verify(repository, times(1)).findAll();
    }

    @Test
    void updateAgentStatusSuccessfully() {
        Agent agent = new Agent(
                "Basel Elyazouri",
                "basel@example.com",
                "1001",
                "SUPPORT",
                AgentStatus.AVAILABLE
        );

        when(repository.findById(agent.getId()))
                .thenReturn(Optional.of(agent));

        when(repository.save(any(Agent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Agent result = service.updateStatus(
                agent.getId(),
                AgentStatus.BUSY
        );

        assertNotNull(result);
        assertEquals(AgentStatus.BUSY, result.getStatus());

        verify(repository, times(1)).findById(agent.getId());
        verify(repository, times(1)).save(agent);
    }

    @Test
    void updateAgentStatusWhenAgentNotFound() {
        String agentId = "non-existing-id";

        when(repository.findById(agentId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateStatus(agentId, AgentStatus.BUSY)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals(
                "Agent not found: " + agentId,
                exception.getReason()
        );

        verify(repository, times(1)).findById(agentId);
        verify(repository, never()).save(any(Agent.class));
    }
}