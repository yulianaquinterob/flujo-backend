package com.flujo.planner.service;

import com.flujo.planner.dto.TaskDTO;
import com.flujo.planner.model.AppUser;
import com.flujo.planner.model.Task;
import com.flujo.planner.model.TaskStatus;
import com.flujo.planner.repository.AppUserRepository;
import com.flujo.planner.repository.TaskRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final AppUserRepository appUserRepository;

    private TaskDTO mapToDTO(Task task) {
        return new TaskDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDate(),
                task.getStatus(),
                task.getAssigneeName()
        );
    }

    public TaskDTO createTask(TaskDTO dto, String userEmail) {
        AppUser owner = appUserRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        TaskStatus initialStatus = (dto.status() != null) ? dto.status() : TaskStatus.TO_DO;

        Task newTask = new Task(
                dto.title(),
                dto.description(),
                dto.date(),
                initialStatus,
                dto.assigneeName(),
                owner
        );

        Task savedTask = taskRepository.save(newTask);
        return mapToDTO(savedTask);
    }

    public List<TaskDTO> getUserTasks(String userEmail) {
        // Buscamos al dueño por su correo
        AppUser owner = appUserRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        // Traemos sus entidades Task desde MySQL
        List<Task> tasks = taskRepository.findByOwnerId(owner.getId());

        // Transformamos cada entidad Task en un TaskDTO limpio
        return tasks.stream()
                .map(this::mapToDTO)
                .toList();
    }

    public TaskDTO updateTask(Long taskId, TaskDTO dto, String userEmail) {
        AppUser owner = appUserRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Tarea no encontrada"));

        // Validación de propiedad
        if (!task.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("No tienes permiso para modificar esta tarea");
        }

        // Actualizamos los campos
        task.setTitle(dto.title());
        task.setDescription(dto.description());
        task.setDate(dto.date());
        task.setStatus(dto.status());
        task.setAssigneeName(dto.assigneeName());

        Task updatedTask = taskRepository.save(task);
        return mapToDTO(updatedTask);
    }
    public TaskDTO updateTaskStatus(Long taskId, TaskStatus newStatus, String userEmail) {
        AppUser owner = appUserRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Tarea no encontrada"));

        if (!task.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("No tienes permiso para modificar esta tarea");
        }
        if(newStatus == null){
            throw new IllegalArgumentException("El nuevo estado es obligatorio");
        }

        //Solo modificamos el estado; el resto de campos quedan intactos
        task.setStatus(newStatus);

        return mapToDTO(taskRepository.save(task));
    }

    public void deleteTask(Long taskId, String userEmail) {
        AppUser owner = appUserRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Tarea no encontrada"));

        // Validación de propiedad
        if (!task.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("No tienes permiso para eliminar esta tarea");
        }

        taskRepository.delete(task);
    }
}
