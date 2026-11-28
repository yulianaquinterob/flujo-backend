package com.flujo.planner.dto;


import java.time.LocalDate;
import java.time.LocalTime;
import jakarta.validation.constraints.NotBlank;

public record EventDTO (
    Long id,
    @NotBlank(message = "El título del evento es obligatorio")
    String title,
    LocalDate date,
    LocalTime time,
    String place,
    String note

){}
