package com.dgms.mineinspection.repository;

import com.dgms.mineinspection.entity.HazardReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HazardReportRepository extends JpaRepository<HazardReport, Long> {
    List<HazardReport> findByOfficialsNotifiedFalse();
    List<HazardReport> findByInspectionId(Long inspectionId);
}
