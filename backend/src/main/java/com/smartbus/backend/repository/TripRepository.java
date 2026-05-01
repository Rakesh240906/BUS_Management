package com.smartbus.backend.repository;

import com.smartbus.backend.entity.Trip;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByStatus(String status);
    List<Trip> findByStatusOrderByStartTimeAsc(String status);
}