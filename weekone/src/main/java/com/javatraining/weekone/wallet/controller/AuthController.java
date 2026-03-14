package com.javatraining.weekone.wallet.controller;

import com.javatraining.weekone.wallet.dto.LoginRequest;
import com.javatraining.weekone.wallet.dto.LoginResponse;
import com.javatraining.weekone.wallet.dto.RegisterRequest;
import com.javatraining.weekone.wallet.dto.RegisterResponse;
import com.javatraining.weekone.wallet.entity.UserAccount;
import com.javatraining.weekone.wallet.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserAccount user = authService.register(request.username(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new RegisterResponse(user.getId(), user.getUsername())
        );
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request.username(), request.password()));
    }
}
