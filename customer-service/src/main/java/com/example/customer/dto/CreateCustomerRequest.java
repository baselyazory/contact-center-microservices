package com.example.customer.dto;
import jakarta.validation.constraints.*;
public record CreateCustomerRequest(@NotBlank @Size(max=120) String fullName,
 @NotBlank @Size(max=30) String phone, @Email @Size(max=160) String email, @Size(max=1000) String notes) {}
