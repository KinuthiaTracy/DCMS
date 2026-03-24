package com.elevationchurch.dcms.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "events")
public class Event {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long eventId; 
    
    private String eventName;
    
    // Crucial: Tells Java how to parse the incoming string!
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate eventDate; 
    
    // Crucial: Tells Java how to parse the incoming time!
    @JsonFormat(pattern = "HH:mm")
    private LocalTime eventTime; 
    
    private String location;
    
    @Column(length = 1000)
    private String description;

    // --- GETTERS AND SETTERS ---
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }

    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

    public LocalTime getEventTime() { return eventTime; }
    public void setEventTime(LocalTime eventTime) { this.eventTime = eventTime; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}