package com.dgms.mineinspection.repository;

import com.dgms.mineinspection.entity.Inspection;
import com.dgms.mineinspection.entity.enums.WorkflowStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InspectionRepository extends JpaRepository<Inspection, Long> {
    List<Inspection> findByStageNot(WorkflowStage stage);
    List<Inspection> findByStage(WorkflowStage stage);
}
