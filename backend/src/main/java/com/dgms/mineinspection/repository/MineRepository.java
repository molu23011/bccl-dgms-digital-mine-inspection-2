package com.dgms.mineinspection.repository;

import com.dgms.mineinspection.entity.Mine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MineRepository extends JpaRepository<Mine, Long> {
    Optional<Mine> findByName(String name);
}
