package com.flujo.planner.controller;


import com.flujo.planner.dto.EventDTO;
import com.flujo.planner.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping
    public ResponseEntity<List<EventDTO>> getEvents(Authentication authentication){
        return ResponseEntity.ok(eventService.getUserEvents(authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<EventDTO> createEvent(@Valid @RequestBody EventDTO eventDTO, Authentication authentication){
        return ResponseEntity.ok(eventService.createEvent(eventDTO, authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventDTO> updateEvent(@PathVariable Long id,@Valid @RequestBody EventDTO eventDTO, Authentication authentication){
        return ResponseEntity.ok(eventService.updateEvent(id, eventDTO, authentication.getName()));

    }

    @PatchMapping("/{id}/date")
    public ResponseEntity<EventDTO> updateEventDate(@PathVariable Long id, @RequestBody EventDTO eventDTO, Authentication authentication){
        return ResponseEntity.ok(eventService.updateEventDate(id, eventDTO.date(), authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id, Authentication authentication){
        eventService.deleteEvent(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

}
