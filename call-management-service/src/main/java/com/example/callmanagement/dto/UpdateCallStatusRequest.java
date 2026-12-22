package com.example.callmanagement.dto;

import com.example.callmanagement.entity.CallStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateCallStatusRequest {

    @NotNull(message = "Call status is required")
    private CallStatus status;

    public UpdateCallStatusRequest() {
    }

    public CallStatus getStatus() {
        return status;
    }

    public void setStatus(CallStatus status) {
        this.status = status;
    }
}