package com.dgms.mineinspection.repository;

import com.dgms.mineinspection.entity.InspectionItemResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InspectionItemResultRepository extends JpaRepository<InspectionItemResult, Long> {
    List<InspectionItemResult> findByInspectionId(Long inspectionId);
}
