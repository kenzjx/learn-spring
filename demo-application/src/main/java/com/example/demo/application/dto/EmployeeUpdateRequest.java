package com.example.demo.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EmployeeUpdateRequest {
    @NotBlank(message = "Tên không được để trống")
    @Size(min = 1, max = 255, message = "Tên từ 1 đến 255 ký tự")
    public String name;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không hợp lệ")
    @Size(max = 255)
    public String email;
}
