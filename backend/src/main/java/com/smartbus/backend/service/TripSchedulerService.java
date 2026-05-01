package com.smartbus.backend.service;

import com.smartbus.backend.entity.Bus;
import com.smartbus.backend.entity.Route;
import com.smartbus.backend.entity.Trip;
import com.smartbus.backend.repository.BusRepository;
import com.smartbus.backend.repository.RouteRepository;
import com.smartbus.backend.repository.TripRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TripSchedulerService {

    private final RouteRepository routeRepository;
    private final BusRepository busRepository;
    private final TripRepository tripRepository;

    public TripSchedulerService(RouteRepository routeRepository,
            BusRepository busRepository,
            TripRepository tripRepository) {
        this.routeRepository = routeRepository;
        this.busRepository = busRepository;
        this.tripRepository = tripRepository;
    }

    public String generateDailySchedule() {

        List<Route> routes = routeRepository.findAll();
        List<Bus> buses = busRepository.findAll();

        if (routes.isEmpty() || buses.isEmpty()) {
            return "Routes or Buses not found in database!";
        }

        int busPointer = 0;
        int tripCount = 0;

        LocalDate today = LocalDate.now();

        for (Route route : routes) {

            LocalDateTime currentTime = today.atTime(5, 0); // Start from 5am
            LocalDateTime endOfDay = today.atTime(23, 59);

            while (currentTime.isBefore(endOfDay)) {

                Bus assignedBus = buses.get(busPointer % buses.size());
                busPointer++;

                int durationMinutes = (int) ((route.getDistanceKm() / 25.0) * 60);
                LocalDateTime endTime = currentTime.plusMinutes(durationMinutes);

                Trip trip = new Trip();
                trip.setRoute(route);
                trip.setBus(assignedBus);
                trip.setStartTime(currentTime);
                trip.setEndTime(endTime);
                trip.setStatus("RUNNING");
                trip.setTotalSeats(assignedBus.getCapacity());

                // Assign a random occupancy between 15 and 40 passengers (no external imports
                // needed)
                int seed = currentTime.getMinute() * 31 + currentTime.getHour() * 7 + tripCount;
                int randomPassengers = 15 + (seed % 26 + 26) % 26; // value between 15 and 40
                int seatsAvailable = assignedBus.getCapacity() - randomPassengers;
                if (seatsAvailable < 0)
                    seatsAvailable = 0;
                trip.setAvailableSeats(seatsAvailable);

                tripRepository.save(trip);
                tripCount++;

                currentTime = currentTime.plusMinutes(getFrequency(currentTime));
            }
        }

        return "Schedule generated successfully. Total trips created: " + tripCount;
    }

    private int getFrequency(LocalDateTime time) {
        int hour = time.getHour();
        // Peak hours - balanced frequency
        if ((hour >= 7 && hour < 10) || (hour >= 17 && hour < 21)) {
            return 30;
        } else {
            return 60;
        }
    }
}
