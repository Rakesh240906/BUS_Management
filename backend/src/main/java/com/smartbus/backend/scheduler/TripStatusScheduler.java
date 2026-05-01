package com.smartbus.backend.scheduler;

import com.smartbus.backend.entity.Trip;
import com.smartbus.backend.repository.TripRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class TripStatusScheduler {

    private final TripRepository tripRepository;

    public TripStatusScheduler(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    @Scheduled(fixedRate = 60000) // runs every 60 seconds
    public void updateTripStatus() {

        List<Trip> trips = tripRepository.findAll();
        LocalDateTime now = LocalDateTime.now();
        List<Trip> changedTrips = new ArrayList<>();

        for (Trip trip : trips) {
            String nextStatus = trip.getStatus();

            if (now.isBefore(trip.getStartTime())) {
                nextStatus = "SCHEDULED";
            }

            else if (now.isAfter(trip.getStartTime()) && now.isBefore(trip.getEndTime())) {
                nextStatus = "RUNNING";
            }

            else if (now.isAfter(trip.getEndTime())) {
                nextStatus = "COMPLETED";
            }

            if (!nextStatus.equals(trip.getStatus())) {
                trip.setStatus(nextStatus);
                changedTrips.add(trip);
            }
        }

        if (!changedTrips.isEmpty()) {
            tripRepository.saveAll(changedTrips);
        }

        System.out.println("Trip status updated at: " + now);
    }
}
