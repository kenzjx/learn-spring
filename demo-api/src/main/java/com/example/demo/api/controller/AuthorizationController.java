package com.example.demo.api.controller;

import com.example.demo.application.dto.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * API demo phân quyền – xem user hiện tại và danh sách quyền (authorities).
 */
@RestController
@RequestMapping("/api/v1/authorization")
public class AuthorizationController {

    @GetMapping("/me")
    public ApiResponse<MeResponse> me(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ApiResponse.ok(new MeResponse(null, null));
        }
        String username = auth.getName();
        List<String> authorities = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        return ApiResponse.ok(new MeResponse(username, authorities));
    }

    public record MeResponse(String username, List<String> authorities) {}
}
