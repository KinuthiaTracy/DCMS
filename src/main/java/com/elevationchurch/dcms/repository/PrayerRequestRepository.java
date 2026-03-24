package com.elevationchurch.dcms.repository;

import com.elevationchurch.dcms.model.PrayerRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrayerRequestRepository extends JpaRepository<PrayerRequest, Long> {
}