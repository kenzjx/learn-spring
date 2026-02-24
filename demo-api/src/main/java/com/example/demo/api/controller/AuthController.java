package com.example.demo.api.controller;

import com.example.demo.application.dto.ApiResponse;
import com.example.demo.application.dto.LoginRequest;
import com.example.demo.application.usecase.AuthUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthUseCase authUseCase;

    public AuthController(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, String>>> login(@Valid @RequestBody LoginRequest request) {
        AuthUseCase.LoginResult result = authUseCase.login(request.username(), request.password());
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "token", result.token(),
                "username", result.username()
        )));
    }
}
