package com.example.agent.dto;
import com.example.agent.entity.AgentStatus;
import jakarta.validation.constraints.NotNull;
public record UpdateAgentStatusRequest(@NotNull AgentStatus status) {}
