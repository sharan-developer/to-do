package com.todo.dto;

import jakarta.validation.constraints.*;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 190) String email,
            @NotBlank @Size(min = 8, max = 72, message = "must be between 8 and 72 characters") String password) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    public record UserResponse(Long id, String name, String email, String theme) {}

    public record AuthResponse(String token, UserResponse user) {}

    public record PreferencesRequest(
            @NotBlank @Pattern(regexp = "light|dark|system", message = "must be light, dark or system") String theme) {}
}
