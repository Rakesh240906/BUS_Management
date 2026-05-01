package com.smartbus.backend.controller;

import java.util.List;
import java.util.Comparator;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartbus.backend.dto.TripResponse;
import com.smartbus.backend.entity.Trip;
import com.smartbus.backend.repository.TripRepository;
import com.smartbus.backend.service.TripSchedulerService;

@RestController
@RequestMapping("/passenger")
public class PassengerController {
    private final TripRepository tripRepository;
    private final TripSchedulerService tripSchedulerService;

    public PassengerController(TripRepository tripRepository, TripSchedulerService tripSchedulerService) {
        this.tripRepository = tripRepository;
        this.tripSchedulerService = tripSchedulerService;
    }
    @GetMapping("/test")
    public String passengerAccess() {
        return "Passenger access granted";
    }
//     @GetMapping("/trips")
//     public List<Trip> getAvailableTrips() {

//         return tripRepository.findAll()
//                 .stream()
//                 .filter(trip ->
//                         "SCHEDULED".equals(trip.getStatus()) ||
//                         "ACTIVE".equals(trip.getStatus())
//                 )
//                 .toList();
//     }
    @GetMapping("/trips")
    public List<TripResponse> getAvailableTrips() {
        List<Trip> trips = tripRepository.findAll()
                .stream()
                .filter(trip ->
                        "SCHEDULED".equals(trip.getStatus()) ||
                        "RUNNING".equals(trip.getStatus())
                )
                .sorted(Comparator.comparing(Trip::getStartTime, Comparator.nullsLast(Comparator.naturalOrder())))
                .limit(2000)
                .toList();

        if (trips.isEmpty()) {
            tripSchedulerService.generateDailySchedule();
            trips = tripRepository.findAll()
                    .stream()
                    .filter(trip ->
                            "SCHEDULED".equals(trip.getStatus()) ||
                            "RUNNING".equals(trip.getStatus())
                    )
                    .sorted(Comparator.comparing(Trip::getStartTime, Comparator.nullsLast(Comparator.naturalOrder())))
                    .limit(2000)
                    .toList();
        }

        return trips.stream()
                .map(trip -> new TripResponse(
                        trip.getId(),
                        trip.getBus().getBusNumber(),
                        trip.getRoute().getId(),
                        trip.getRoute().getRouteName(),
                        trip.getStartTime(),
                        trip.getEndTime(),
                        trip.getTotalSeats(),
                        trip.getAvailableSeats(),
                        trip.getStatus(),
                        trip.getBus().isFemaleFree(),
                        5.0 // Default fare
                ))
                .toList();
    }

    @GetMapping("/trip/{id}")
    public ResponseEntity<?> getTripDetails(@PathVariable Long id) {

        return tripRepository.findById(id)
                .map(trip -> {

                    // Only allow SCHEDULED or RUNNING
                    if (!"SCHEDULED".equals(trip.getStatus()) &&
                        !"RUNNING".equals(trip.getStatus())) {

                        return ResponseEntity.badRequest()
                                .body("Trip not available for viewing");
                    }

                    TripResponse response = new TripResponse(
                            trip.getId(),
                            trip.getBus().getBusNumber(),
                            trip.getRoute().getId(),
                            trip.getRoute().getRouteName(),
                            trip.getStartTime(),
                            trip.getEndTime(),
                            trip.getTotalSeats(),
                            trip.getAvailableSeats(),
                            trip.getStatus(),
                            trip.getBus().isFemaleFree(),
                            5.0 // Default fare
                    );

                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.badRequest().body("Trip not found"));
    }
}
