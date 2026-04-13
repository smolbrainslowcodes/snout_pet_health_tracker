package com.pethealthtracker.service;

import com.pethealthtracker.dto.AuthRequestDTO;
import com.pethealthtracker.dto.AuthResponseDTO;
import com.pethealthtracker.dto.RegisterRequestDTO;

public interface AuthService {
    AuthResponseDTO register(RegisterRequestDTO requestDTO);
    AuthResponseDTO login(AuthRequestDTO requestDTO);
}
