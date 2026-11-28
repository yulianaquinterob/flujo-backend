package com.flujo.planner.dto;

public record AuthResponseDTO( //record genera automaticamente getter, setter, constructores y metodos basicos
        String token,
        String name,
        String email
) {}
