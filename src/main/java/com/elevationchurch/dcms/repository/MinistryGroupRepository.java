package com.elevationchurch.dcms.repository;

import com.elevationchurch.dcms.model.MinistryGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MinistryGroupRepository extends JpaRepository<MinistryGroup, Long> {
}