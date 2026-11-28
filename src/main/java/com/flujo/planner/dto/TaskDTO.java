package com.flujo.planner.dto;

import com.flujo.planner.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record TaskDTO(
        Long id,
        @NotBlank(message = "El título de la tarea es obligatorio")
        String title,
        @NotBlank(message = "La descripción de la tarea es obligatoria")
        String description,
        @NotNull(message = "La fecha de la tarea es obligatoria")
        LocalDate date,
        @NotNull(message = "El estado de la tarea es obligatorio")
        TaskStatus status,
        @NotBlank(message = "El nombre de la persona asignada es obligatorio")
        String assigneeName
) {}
