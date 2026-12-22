package com.example.agent.dto;
import com.example.agent.entity.AgentStatus;
import jakarta.validation.constraints.*;
public record CreateAgentRequest(@NotBlank @Size(max=120) String fullName,
 @NotBlank @Email @Size(max=160) String email, @NotBlank @Size(max=20) String extension,
 @NotBlank @Size(max=30) String role, @NotNull AgentStatus status) {}
