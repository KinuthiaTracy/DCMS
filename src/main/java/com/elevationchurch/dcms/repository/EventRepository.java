package com.elevationchurch.dcms.repository;

import com.elevationchurch.dcms.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    // Spring Boot automatically handles saving and finding events!
}