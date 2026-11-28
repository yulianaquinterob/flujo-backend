package com.flujo.planner.dto;

public record AuthRequestDTO(
        String name,
        String email,
        String password
) {}
