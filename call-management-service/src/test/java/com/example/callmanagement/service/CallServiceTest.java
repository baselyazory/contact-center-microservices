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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CallServiceTest {

    private static final String CUSTOMER_ID =
            "e3f9805f-f26d-42c0-afda-5515bd6af2da";

    private static final String AGENT_ID =
            "32e7031a-a8db-4c3c-a694-e1ce77170b40";

    @Mock
    private CallRepository callRepository;

    @Mock
    private CustomerClient customerClient;

    @Mock
    private AgentClient agentClient;

    @InjectMocks
    private CallService callService;

    @Test
    void createCallSuccessfully() {
        stubSave();

        CreateCallRequest request = new CreateCallRequest();
        request.setCustomerId(CUSTOMER_ID);
        request.setAgentId(AGENT_ID);

        CallResponse response = callService.createCall(request);

        assertEquals(100L, response.getId());
        assertEquals(CUSTOMER_ID, response.getCustomerId());
        assertEquals(AGENT_ID, response.getAgentId());
        assertEquals(CallStatus.INITIATED, response.getStatus());
        assertNotNull(response.getStartTime());

        verify(customerClient).validateCustomer(CUSTOMER_ID);
        verify(agentClient).validateAgent(AGENT_ID);
        verify(callRepository).save(any(Call.class));
    }

    @Test
    void createCallWhenCustomerDoesNotExist() {
        CreateCallRequest request = new CreateCallRequest();
        request.setCustomerId(CUSTOMER_ID);
        request.setAgentId(AGENT_ID);

        doThrow(new ReferencedEntityNotFoundException("Customer not found"))
                .when(customerClient).validateCustomer(CUSTOMER_ID);

        assertThrows(
                ReferencedEntityNotFoundException.class,
                () -> callService.createCall(request)
        );

        verify(agentClient, never()).validateAgent(any());
        verify(callRepository, never()).save(any(Call.class));
    }

    @Test
    void createCallWhenAgentDoesNotExist() {
        CreateCallRequest request = new CreateCallRequest();
        request.setCustomerId(CUSTOMER_ID);
        request.setAgentId(AGENT_ID);

        doThrow(new ReferencedEntityNotFoundException("Agent not found"))
                .when(agentClient).validateAgent(AGENT_ID);

        assertThrows(
                ReferencedEntityNotFoundException.class,
                () -> callService.createCall(request)
        );

        verify(customerClient).validateCustomer(CUSTOMER_ID);
        verify(callRepository, never()).save(any(Call.class));
    }

    @Test
    void getCallByIdSuccessfully() {
        Call call = createCall(1L, CallStatus.INITIATED);
        when(callRepository.findById(1L)).thenReturn(Optional.of(call));

        CallResponse response = callService.getCallById(1L);

        assertEquals(1L, response.getId());
        assertEquals(CallStatus.INITIATED, response.getStatus());
        assertEquals(CUSTOMER_ID, response.getCustomerId());
    }

    @Test
    void getCallByIdWhenCallDoesNotExist() {
        when(callRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                CallNotFoundException.class,
                () -> callService.getCallById(99L)
        );
    }

    @Test
    void getAllCallsSuccessfully() {
        Call first = createCall(1L, CallStatus.INITIATED);
        Call second = createCall(2L, CallStatus.COMPLETED);

        when(callRepository.findAll()).thenReturn(List.of(first, second));

        List<CallResponse> responses = callService.getAllCalls();

        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).getId());
        assertEquals(2L, responses.get(1).getId());
    }

    @Test
    void getCallsByCustomerIdSuccessfully() {
        Call call = createCall(1L, CallStatus.INITIATED);

        when(callRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(List.of(call));

        List<CallResponse> responses =
                callService.getCallsByCustomerId(CUSTOMER_ID);

        assertEquals(1, responses.size());
        assertEquals(CUSTOMER_ID, responses.get(0).getCustomerId());

        verify(callRepository).findByCustomerId(CUSTOMER_ID);
    }

    @Test
    void getCallsByAgentIdSuccessfully() {
        Call call = createCall(1L, CallStatus.INITIATED);

        when(callRepository.findByAgentId(AGENT_ID))
                .thenReturn(List.of(call));

        List<CallResponse> responses =
                callService.getCallsByAgentId(AGENT_ID);

        assertEquals(1, responses.size());
        assertEquals(AGENT_ID, responses.get(0).getAgentId());

        verify(callRepository).findByAgentId(AGENT_ID);
    }

    @Test
    void updateCallStatusToRingingSuccessfully() {
        Call call = createCall(1L, CallStatus.INITIATED);
        when(callRepository.findById(1L)).thenReturn(Optional.of(call));
        stubSave();

        CallResponse response =
                callService.updateCallStatus(1L, CallStatus.RINGING);

        assertEquals(CallStatus.RINGING, response.getStatus());
        verify(callRepository).save(call);
    }

    @Test
    void updateCallStatusToAnsweredSuccessfully() {
        Call call = createCall(1L, CallStatus.RINGING);
        when(callRepository.findById(1L)).thenReturn(Optional.of(call));
        stubSave();

        CallResponse response =
                callService.updateCallStatus(1L, CallStatus.ANSWERED);

        assertEquals(CallStatus.ANSWERED, response.getStatus());
        assertNotNull(response.getAnswerTime());
        verify(callRepository).save(call);
    }

    @Test
    void cancelInitiatedCallSuccessfully() {
        Call call = createCall(1L, CallStatus.INITIATED);
        when(callRepository.findById(1L)).thenReturn(Optional.of(call));
        stubSave();

        CallResponse response =
                callService.updateCallStatus(1L, CallStatus.CANCELLED);

        assertEquals(CallStatus.CANCELLED, response.getStatus());
        assertNotNull(response.getEndTime());
        assertEquals(0L, response.getDurationSeconds());
    }

    @Test
    void failInitiatedCallSuccessfully() {
        Call call = createCall(1L, CallStatus.INITIATED);
        when(callRepository.findById(1L)).thenReturn(Optional.of(call));
        stubSave();

        CallResponse response =
                callService.updateCallStatus(1L, CallStatus.FAILED);

        assertEquals(CallStatus.FAILED, response.getStatus());
        assertNotNull(response.getEndTime());
        assertEquals(0L, response.getDurationSeconds());
    }

    @Test
    void rejectInvalidStatusTransition() {
        Call call = createCall(1L, CallStatus.COMPLETED);
        when(callRepository.findById(1L)).thenReturn(Optional.of(call));

        assertThrows(
                IllegalStateException.class,
                () -> callService.updateCallStatus(1L, CallStatus.RINGING)
        );

        verify(callRepository, never()).save(any(Call.class));
    }

    @Test
    void rejectNullCallStatus() {
        assertThrows(
                IllegalArgumentException.class,
                () -> callService.updateCallStatus(1L, null)
        );

        verify(callRepository, never()).findById(any());
        verify(callRepository, never()).save(any(Call.class));
    }

    @Test
    void completeAnsweredCallSuccessfully() {
        Call call = createCall(1L, CallStatus.ANSWERED);
        call.setAnswerTime(LocalDateTime.now().minusSeconds(30));

        when(callRepository.findById(1L)).thenReturn(Optional.of(call));
        stubSave();

        CallResponse response = callService.completeCall(1L);

        assertEquals(CallStatus.COMPLETED, response.getStatus());
        assertNotNull(response.getEndTime());
        assertNotNull(response.getDurationSeconds());
        assertTrue(response.getDurationSeconds() >= 0);
        assertTrue(response.getDurationSeconds() <= 60);

        verify(callRepository).save(call);
    }

    @Test
    void rejectCompletingCallThatIsNotAnswered() {
        Call call = createCall(1L, CallStatus.INITIATED);
        when(callRepository.findById(1L)).thenReturn(Optional.of(call));

        assertThrows(
                IllegalStateException.class,
                () -> callService.completeCall(1L)
        );

        verify(callRepository, never()).save(any(Call.class));
    }

    @Test
    void completeCallWhenCallDoesNotExist() {
        when(callRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                CallNotFoundException.class,
                () -> callService.completeCall(99L)
        );

        verify(callRepository, never()).save(any(Call.class));
    }

    private Call createCall(Long id, CallStatus status) {
        Call call = new Call();
        call.setId(id);
        call.setCustomerId(CUSTOMER_ID);
        call.setAgentId(AGENT_ID);
        call.setStartTime(LocalDateTime.now().minusMinutes(2));
        call.setStatus(status);
        return call;
    }

    private void stubSave() {
        when(callRepository.save(any(Call.class))).thenAnswer(invocation -> {
            Call savedCall = invocation.getArgument(0);
            if (savedCall.getId() == null) {
                savedCall.setId(100L);
            }
            return savedCall;
        });
    }
}