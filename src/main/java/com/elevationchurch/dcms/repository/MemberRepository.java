package com.elevationchurch.dcms.repository;

import com.elevationchurch.dcms.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    // By simply extending JpaRepository, Spring Boot automatically gives you 
    // the power to save, delete, and search for members in MySQL!
}