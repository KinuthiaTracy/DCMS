package com.elevationchurch.dcms.controller;

import com.elevationchurch.dcms.model.PrayerRequest;
import com.elevationchurch.dcms.repository.PrayerRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/prayers")
public class PrayerRequestController {

    @Autowired
    private PrayerRequestRepository prayerRepository;

    // 1. CREATE a new prayer request
    @PostMapping("/submit")
    public String submitPrayer(@RequestBody PrayerRequest newRequest) {
        prayerRepository.save(newRequest);
        return "{\"message\": \"Prayer request successfully submitted!\"}";
    }

    // 2. READ all requests
    @GetMapping("/all")
    public List<PrayerRequest> getAllPrayers() {
        return prayerRepository.findAll();
    }

    // 3. UPDATE the status (e.g., from "New" to "Answered")
    @PutMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestBody java.util.Map<String, String> statusUpdate) {
        return prayerRepository.findById(id).map(existingRequest -> {
            existingRequest.setStatus(statusUpdate.get("status"));
            prayerRepository.save(existingRequest);
            return "{\"message\": \"Prayer status updated!\"}";
        }).orElse("{\"message\": \"Error: Request not found.\"}");
    }

    // 4. DELETE a request
    @DeleteMapping("/{id}")
    public String deletePrayer(@PathVariable Long id) {
        prayerRepository.deleteById(id);
        return "{\"message\": \"Prayer request removed.\"}";
    }
}