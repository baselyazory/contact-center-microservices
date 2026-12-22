package com.example.callmanagement.controller;

import com.example.callmanagement.dto.CallResponse;
import com.example.callmanagement.dto.CreateCallRequest;
import com.example.callmanagement.dto.UpdateCallStatusRequest;
import com.example.callmanagement.service.CallService;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/calls")
public class CallController {

    private final CallService callService;

    public CallController(CallService callService) {
        this.callService = callService;
    }

    @PostMapping
    public CallResponse createCall(@Valid @RequestBody CreateCallRequest request) {
        return callService.createCall(request);
    }

    @GetMapping("/{id}")
    public CallResponse getCallById(@PathVariable Long id) {
        return callService.getCallById(id);
    }

    @GetMapping
    public List<CallResponse> getAllCalls() {
        return callService.getAllCalls();
    }

    @GetMapping("/customer/{customerId}")
    public List<CallResponse> getCallsByCustomerId(
            @PathVariable String customerId) {
        return callService.getCallsByCustomerId(customerId);
    }

    @GetMapping("/agent/{agentId}")
    public List<CallResponse> getCallsByAgentId(
            @PathVariable String agentId) {
        return callService.getCallsByAgentId(agentId);
    }

    @PatchMapping("/{id}/status")
    public CallResponse updateCallStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCallStatusRequest request) {
        return callService.updateCallStatus(id, request.getStatus());
    }

    @PostMapping("/{id}/complete")
    public CallResponse completeCall(@PathVariable Long id) {
        return callService.completeCall(id);
    }
}