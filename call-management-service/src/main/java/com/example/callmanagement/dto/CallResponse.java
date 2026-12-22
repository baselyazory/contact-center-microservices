
package com.example.callmanagement.dto;

import com.example.callmanagement.entity.CallStatus;
import java.time.LocalDateTime;

public class CallResponse {

    private Long id;
    private String customerId;
    private String agentId;
    private LocalDateTime startTime;
    private LocalDateTime answerTime;
    private LocalDateTime endTime;
    private Long durationSeconds;
    private CallStatus status;

    public CallResponse() {
    }

    public CallResponse(
            Long id,
            String customerId,
            String agentId,
            LocalDateTime startTime,
            LocalDateTime answerTime,
            LocalDateTime endTime,
            Long durationSeconds,
            CallStatus status) {

        this.id = id;
        this.customerId = customerId;
        this.agentId = agentId;
        this.startTime = startTime;
        this.answerTime = answerTime;
        this.endTime = endTime;
        this.durationSeconds = durationSeconds;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getAgentId() {
        return agentId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getAnswerTime() {
        return answerTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public Long getDurationSeconds() {
        return durationSeconds;
    }

    public CallStatus getStatus() {
        return status;
    }
}
