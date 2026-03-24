package com.elevationchurch.dcms.controller;

import com.elevationchurch.dcms.model.User;
import com.elevationchurch.dcms.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // 1. SIGN UP
    @PostMapping("/signup")
    public String registerUser(@RequestBody User newUser) {
        newUser.setStatus("PENDING");
        userRepository.save(newUser);
        return "{\"message\": \"Account requested successfully! Awaiting Admin approval.\"}";
    }

    // 2. GET PENDING QUEUE
    @GetMapping("/pending")
    public List<User> getPendingApprovals() {
        return userRepository.findByStatus("PENDING");
    }

    // 3. PROCESS APPROVAL
    @PutMapping("/process/{id}")
    public String processUser(@PathVariable Long id, @RequestBody User statusUpdate) {
        return userRepository.findById(id).map(user -> {
            user.setStatus(statusUpdate.getStatus());
            userRepository.save(user);
            return "{\"message\": \"User status updated successfully!\"}";
        }).orElse("{\"message\": \"Error: User not found.\"}");
    }

    // 4. REAL DATABASE LOGIN (NEW!)
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody User loginRequest) {
        Optional<User> userOptional = userRepository.findByEmail(loginRequest.getEmail());
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            
            // Check if password matches
            if (!user.getPassword().equals(loginRequest.getPassword())) {
                return ResponseEntity.status(401).body("{\"error\": \"Incorrect password.\"}");
            }
            
            // Check if Admin has approved them
            if (!"APPROVED".equals(user.getStatus())) {
                return ResponseEntity.status(403).body("{\"error\": \"Account is pending or rejected.\"}");
            }
            
            // Success! Return the user's role so the frontend knows where to route them
            return ResponseEntity.ok("{\"message\": \"Success\", \"role\": \"" + user.getRole() + "\"}");
            
        } else {
            return ResponseEntity.status(404).body("{\"error\": \"Email not found in database.\"}");
        }
    }
}