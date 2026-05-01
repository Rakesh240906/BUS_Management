package com.smartbus.backend.repository;

import com.smartbus.backend.entity.BusLocation;
import com.smartbus.backend.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BusLocationRepository extends JpaRepository<BusLocation, Long> {

    Optional<BusLocation> findByTrip(Trip trip);

    Optional<BusLocation> findTopByTripIdOrderByTimestampDesc(Long tripId);

}