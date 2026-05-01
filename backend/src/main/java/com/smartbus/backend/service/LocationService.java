package com.smartbus.backend.service;

import com.smartbus.backend.dto.LocationUpdateRequest;
import com.smartbus.backend.entity.BusLocation;
import com.smartbus.backend.entity.Trip;
import com.smartbus.backend.repository.BusLocationRepository;
import com.smartbus.backend.repository.TripRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class LocationService {

    private final BusLocationRepository busLocationRepository;
    private final TripRepository tripRepository;

    public LocationService(BusLocationRepository busLocationRepository,
                           TripRepository tripRepository) {
        this.busLocationRepository = busLocationRepository;
        this.tripRepository = tripRepository;
    }

    public BusLocation updateLocation(LocationUpdateRequest request) {

        Trip trip = tripRepository.findById(request.getTripId())
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        BusLocation location = busLocationRepository
                .findByTrip(trip)
                .orElse(new BusLocation());

        location.setTrip(trip);
        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        location.setTraffic(request.getTraffic());
        location.setTimestamp(LocalDateTime.now());
        location.setSpeed(request.getSpeed());
        location.setAccuracy(request.getAccuracy());

        return busLocationRepository.save(location);
    }

    public BusLocation getLocation(Long tripId) {

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        return busLocationRepository.findByTrip(trip)
                .orElseThrow(() -> new RuntimeException("Location not found"));
    }
}