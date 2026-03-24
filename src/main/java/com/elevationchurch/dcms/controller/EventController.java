package com.elevationchurch.dcms.controller;

import com.elevationchurch.dcms.model.Event;
import com.elevationchurch.dcms.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    @Autowired
    private EventRepository eventRepository;

    // 1. CREATE an event
    @PostMapping("/create")
    public String createEvent(@NonNull @RequestBody Event newEvent) {
        // Validate required fields
        if (newEvent.getEventName() == null || newEvent.getEventName().trim().isEmpty()) {
            return "{\"message\": \"Error: Event name is required.\"}";
        }
        eventRepository.save(newEvent);
        return "{\"message\": \"Event successfully created!\"}";
    }

    // 2. READ all events
    @GetMapping("/all")
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    // 3. UPDATE an event
    @PutMapping("/{id}")
    public String updateEvent(@NonNull @PathVariable Long id, @NonNull @RequestBody Event updatedData) {
        // Validate required fields
        if (updatedData.getEventName() == null || updatedData.getEventName().trim().isEmpty()) {
            return "{\"message\": \"Error: Event name is required.\"}";
        }
        return eventRepository.findById(id).map(existingEvent -> {
            existingEvent.setEventName(updatedData.getEventName());
            existingEvent.setEventDate(updatedData.getEventDate());
            existingEvent.setEventTime(updatedData.getEventTime());
            existingEvent.setLocation(updatedData.getLocation());
            existingEvent.setDescription(updatedData.getDescription());
            
            eventRepository.save(existingEvent);
            return "{\"message\": \"Event successfully updated!\"}";
        }).orElse("{\"message\": \"Error: Event not found.\"}");
    }

    // 4. DELETE an event
    @DeleteMapping("/{id}")
    public String deleteEvent(@NonNull @PathVariable Long id) {
        if (!eventRepository.existsById(id)) {
            return "{\"message\": \"Error: Event not found.\"}";
        }
        eventRepository.deleteById(id);
        return "{\"message\": \"Event successfully removed.\"}";
    }
}