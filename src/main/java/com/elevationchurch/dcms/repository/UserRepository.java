package com.elevationchurch.dcms.repository;

import com.elevationchurch.dcms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // This fetches ONLY the users waiting for Admin approval
    List<User> findByStatus(String status);
    
    // This will securely look up a user by their email address
    Optional<User> findByEmail(String email);
}