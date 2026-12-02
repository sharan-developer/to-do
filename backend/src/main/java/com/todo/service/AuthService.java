package com.todo.service;

import com.todo.dto.AuthDtos.*;
import com.todo.dto.Mappers;
import com.todo.entity.Category;
import com.todo.entity.User;
import com.todo.exception.ConflictException;
import com.todo.exception.ResourceNotFoundException;
import com.todo.exception.UnauthorizedException;
import com.todo.repository.CategoryRepository;
import com.todo.repository.UserRepository;
import com.todo.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, CategoryRepository categoryRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        User user = userRepository.save(User.builder()
                .name(req.name().trim())
                .email(email)
                .password(passwordEncoder.encode(req.password()))
                .build());
        // Starter categories so the app is useful immediately.
        categoryRepository.saveAll(List.of(
                Category.builder().name("Work").color("#6366f1").user(user).build(),
                Category.builder().name("Personal").color("#10b981").user(user).build()));
        return new AuthResponse(jwtService.generateToken(user.getEmail()), Mappers.toUser(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email().trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(req.password(), u.getPassword()))
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        return new AuthResponse(jwtService.generateToken(user.getEmail()), Mappers.toUser(user));
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        return Mappers.toUser(userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found")));
    }

    @Transactional
    public UserResponse updatePreferences(Long userId, PreferencesRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setTheme(req.theme());
        return Mappers.toUser(user);
    }
}
