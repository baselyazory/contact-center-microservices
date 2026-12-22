package com.example.callmanagement.service;

import com.example.callmanagement.client.AgentClient;
import com.example.callmanagement.client.CustomerClient;
import com.example.callmanagement.dto.CallResponse;
import com.example.callmanagement.dto.CreateCallRequest;
import com.example.callmanagement.entity.Call;
import com.example.callmanagement.entity.CallStatus;
import com.example.callmanagement.exception.CallNotFoundException;
import com.example.callmanagement.exception.ReferencedEntityNotFoundException;
import com.example.callmanagement.repository.CallRepository;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CallService {

    private final CallRepository callRepository;
    private final CustomerClient customerClient;
    private final AgentClient agentClient;

    public CallService(
            CallRepository callRepository,
            CustomerClient customerClient,
            AgentClient agentClient) {
        this.callRepository = callRepository;
        this.customerClient = customerClient;
        this.agentClient = agentClient;
    }

    // Create a new call after validating customer and agent
    public CallResponse createCall(CreateCallRequest request) {

        customerClient.validateCustomer(request.getCustomerId());
        agentClient.validateAgent(request.getAgentId());

        Call call = new Call();

        call.setCustomerId(request.getCustomerId());
        call.setAgentId(request.getAgentId());
        call.setStartTime(LocalDateTime.now());
        call.setStatus(CallStatus.INITIATED);

        Call savedCall = callRepository.save(call);

        return convertToResponse(savedCall);
    }

    // Retrieve call by ID
    public CallResponse getCallById(Long id) {

        Call call = findCallById(id);

        return convertToResponse(call);
    }

    // Retrieve all calls
    public List<CallResponse> getAllCalls() {

        return callRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Retrieve calls by customer ID
    public List<CallResponse> getCallsByCustomerId(String customerId) {

        return callRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Retrieve calls by agent ID
    public List<CallResponse> getCallsByAgentId(String agentId) {

        return callRepository.findByAgentId(agentId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Update call status according to allowed transitions
    public CallResponse updateCallStatus(Long id, CallStatus newStatus) {

        if (newStatus == null) {
            throw new IllegalArgumentException("Call status is required");
        }

        Call call = findCallById(id);

        switch (newStatus) {

            case RINGING:
                if (call.getStatus() != CallStatus.INITIATED) {
                    throw new IllegalStateException(
                            "Only an INITIATED call can become RINGING");
                }
                call.setStatus(CallStatus.RINGING);
                break;

            case ANSWERED:
                if (call.getStatus() != CallStatus.RINGING) {
                    throw new IllegalStateException(
                            "Only a RINGING call can become ANSWERED");
                }
                call.setAnswerTime(LocalDateTime.now());
                call.setStatus(CallStatus.ANSWERED);
                break;

            case FAILED:
                if (call.getStatus() != CallStatus.INITIATED
                        && call.getStatus() != CallStatus.RINGING
                        && call.getStatus() != CallStatus.ANSWERED) {
                    throw new IllegalStateException(
                            "Call cannot be marked as FAILED from its current status");
                }
                finishCall(call);
                call.setStatus(CallStatus.FAILED);
                break;

            case CANCELLED:
                if (call.getStatus() != CallStatus.INITIATED
                        && call.getStatus() != CallStatus.RINGING) {
                    throw new IllegalStateException(
                            "Only INITIATED or RINGING calls can be CANCELLED");
                }
                finishCall(call);
                call.setStatus(CallStatus.CANCELLED);
                break;

            case INITIATED:
            case COMPLETED:
                throw new IllegalStateException(
                        "This status cannot be set through the status update endpoint");
        }

        Call savedCall = callRepository.save(call);

        return convertToResponse(savedCall);
    }

    // Complete an answered call
    public CallResponse completeCall(Long id) {

        Call call = findCallById(id);

        if (call.getStatus() != CallStatus.ANSWERED) {
            throw new IllegalStateException(
                    "Only an ANSWERED call can be completed");
        }

        finishCall(call);
        call.setStatus(CallStatus.COMPLETED);

        Call savedCall = callRepository.save(call);

        return convertToResponse(savedCall);
    }

    // Find call or throw an exception
    private Call findCallById(Long id) {

        return callRepository.findById(id)
                .orElseThrow(() ->
                        new CallNotFoundException(
                                "Call not found with ID: " + id));
    }

    // Set end time and calculate call duration
    private void finishCall(Call call) {

        LocalDateTime endTime = LocalDateTime.now();

        call.setEndTime(endTime);

        if (call.getAnswerTime() != null) {
            long duration = Duration.between(
                    call.getAnswerTime(),
                    endTime
            ).getSeconds();

            call.setDurationSeconds(Math.max(0, duration));
        } else {
            call.setDurationSeconds(0L);
        }
    }

    // Convert Entity to DTO
    private CallResponse convertToResponse(Call call) {

        return new CallResponse(
                call.getId(),
                call.getCustomerId(),
                call.getAgentId(),
                call.getStartTime(),
                call.getAnswerTime(),
                call.getEndTime(),
                call.getDurationSeconds(),
                call.getStatus()
        );
    }
}
