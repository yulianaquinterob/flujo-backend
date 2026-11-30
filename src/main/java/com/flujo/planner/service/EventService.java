package com.flujo.planner.service;



import com.flujo.planner.dto.EventDTO;
import com.flujo.planner.model.AppUser;
import com.flujo.planner.model.Event;
import com.flujo.planner.repository.AppUserRepository;
import com.flujo.planner.repository.EventRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final AppUserRepository appUserRepository;

    private EventDTO mapToDTO (Event event){
        return new EventDTO(
                event.getId(),
                event.getTitle(),
                event.getDate(),
                event.getTime(),
                event.getPlace(),
                event.getNote()
        );
    }

    public EventDTO createEvent(EventDTO dto, String userEmail){
        AppUser owner = appUserRepository.findByEmail(userEmail)
                .orElseThrow(()-> new EntityNotFoundException("Usuario no encontrado"));

        LocalDate initialDate = (dto.date() != null) ? dto.date() : LocalDate.now();

        Event newEvent = new Event(
                dto.title(),
                initialDate,
                dto.time(),
                dto.place(),
                dto.note(),
                owner
        );
        Event savedEvent = eventRepository.save(newEvent);
        return mapToDTO(savedEvent);

    }

    public List<EventDTO> getUserEvents(String userEmail){
        AppUser owner = appUserRepository.findByEmail(userEmail)
                .orElseThrow(()-> new EntityNotFoundException("Usuario no encontrado"));

        List<Event> events = eventRepository.findByOwnerId(owner.getId());

        return events.stream()
                .map(this::mapToDTO)
                .toList();
    }
    public EventDTO updateEvent(Long eventId, EventDTO dto, String userEmail){
        AppUser owner = appUserRepository.findByEmail(userEmail)
                .orElseThrow(()-> new EntityNotFoundException("Usuario no encontrado"));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(()-> new EntityNotFoundException("Evento no encontrado"));
        if(!event.getOwner().getId().equals(owner.getId())){
            throw new AccessDeniedException("No tienes permiso para modificar este evento");
        }

        event.setTitle(dto.title());
        event.setDate(dto.date());
        event.setTime(dto.time());
        event.setPlace(dto.place());
        event.setNote(dto.note());

        Event updateEvent = eventRepository.save(event);
        return mapToDTO(updateEvent);
    }

    public EventDTO updateEventDate(Long eventId, LocalDate newDate, String userEmail){
        AppUser owner = appUserRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Evento no encontrado"));

        if (!event.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("No tienes permiso para modificar este evento");
        }

        if (newDate == null) {
            throw new IllegalArgumentException("La nueva fecha es obligatoria");
        }
        event.setDate(newDate);
        return mapToDTO(eventRepository.save(event));

    }

    public void deleteEvent(Long eventId, String userEmail) {
        AppUser owner = appUserRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Evento no encontrado"));

        if (!event.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("No tienes permiso para modificar este evento");
        }

        eventRepository.delete(event);
    }

}
