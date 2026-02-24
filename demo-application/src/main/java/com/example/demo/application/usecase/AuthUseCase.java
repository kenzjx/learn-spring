package com.example.demo.application.usecase;

/**
 * Use case đăng nhập – implementation ở infrastructure (JWT, Spring Security).
 */
public interface AuthUseCase {

    /**
     * Xác thực và trả token + username.
     *
     * @param username tên đăng nhập
     * @param password mật khẩu
     * @return [0]=token, [1]=username
     * @throws org.springframework.security.authentication.BadCredentialsException nếu sai thông tin
     */
    LoginResult login(String username, String password);

    record LoginResult(String token, String username) {}
}
