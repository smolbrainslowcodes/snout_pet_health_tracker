package com.pethealthtracker.service.impl;

import com.pethealthtracker.dto.AuthRequestDTO;
import com.pethealthtracker.dto.AuthResponseDTO;
import com.pethealthtracker.dto.RegisterRequestDTO;
import com.pethealthtracker.exception.DuplicateResourceException;
import com.pethealthtracker.exception.UnauthorizedException;
import com.pethealthtracker.model.User;
import com.pethealthtracker.repository.UserRepository;
import com.pethealthtracker.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    // ── Register ───────────────────────────────────────────────

    @Override
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO dto) {
        log.info("Registering user: username={}", dto.getUsername());

        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new DuplicateResourceException(
                "Username '" + dto.getUsername() + "' is already taken"
            );
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException(
                "Email '" + dto.getEmail() + "' is already registered"
            );
        }

        // NOTE: Plain-text password storage is intentional per spec
        // (no JWT / Spring Security required). Replace with
        // BCryptPasswordEncoder when security is added later.
        User user = User.builder()
                .username(dto.getUsername())
                .password(dto.getPassword())
                .email(dto.getEmail())
                .build();

        User saved = userRepository.save(user);
        log.info("User registered with id={}", saved.getId());

        return AuthResponseDTO.builder()
                .userId(saved.getId())
                .username(saved.getUsername())
                .message("Registration successful")
                .build();
    }

    // ── Login ──────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public AuthResponseDTO login(AuthRequestDTO dto) {
        log.info("Login attempt for username={}", dto.getUsername());

        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!user.getPassword().equals(dto.getPassword())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        log.info("Login successful for userId={}", user.getId());

        return AuthResponseDTO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .message("Login successful")
                .build();
    }
}
