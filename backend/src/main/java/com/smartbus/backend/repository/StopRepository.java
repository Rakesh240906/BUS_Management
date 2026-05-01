package com.smartbus.backend.repository;

import com.smartbus.backend.entity.Stop;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StopRepository extends JpaRepository<Stop, Long> {
}