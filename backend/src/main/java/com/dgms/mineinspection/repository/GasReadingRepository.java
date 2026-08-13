package com.dgms.mineinspection.repository;

import com.dgms.mineinspection.entity.GasReading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GasReadingRepository extends JpaRepository<GasReading, Long> {
    List<GasReading> findByInspectionId(Long inspectionId);
}
