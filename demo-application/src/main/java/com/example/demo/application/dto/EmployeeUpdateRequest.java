package com.example.demo.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class EmployeeUpdateRequest {
    @NotBlank
    public String name;

    @Email
    public String email;
}
