package com.flujo.planner.service;

import com.flujo.planner.dto.AuthRequestDTO;
import com.flujo.planner.dto.AuthResponseDTO;
import com.flujo.planner.model.AppUser;
import com.flujo.planner.repository.AppUserRepository;
import com.flujo.planner.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponseDTO register(AuthRequestDTO request) {
        if (appUserRepository.existsByEmail(request.email())) {
            throw new IllegalStateException("El correo electrónico ya está registrado");
        }

        String hashedPassword = passwordEncoder.encode(request.password());
        AppUser newUser = new AppUser(request.name(), request.email(), hashedPassword);
        appUserRepository.save(newUser);

        String token = jwtUtil.generateToken(newUser.getEmail());
        return new AuthResponseDTO(token, newUser.getName(), newUser.getEmail());
    }

    public AuthResponseDTO login(AuthRequestDTO request) {
        AppUser user = appUserRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponseDTO(token, user.getName(), user.getEmail());
    }

}
