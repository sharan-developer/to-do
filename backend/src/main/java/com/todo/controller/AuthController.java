package com.todo.controller;

import com.todo.dto.AuthDtos.*;
import com.todo.security.AuthUser;
import com.todo.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) { return authService.register(req); }

    @PostMapping("/auth/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) { return authService.login(req); }

    @GetMapping("/users/me")
    public UserResponse me(@AuthenticationPrincipal AuthUser me) { return authService.me(me.getId()); }

    @PutMapping("/users/me/preferences")
    public UserResponse preferences(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody PreferencesRequest req) {
        return authService.updatePreferences(me.getId(), req);
    }
}
