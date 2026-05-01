package com.smartbus.backend.controller;

import org.springframework.web.bind.annotation.*;

import com.smartbus.backend.dto.TicketRequest;
import com.smartbus.backend.entity.*;
import com.smartbus.backend.repository.*;
import org.springframework.http.ResponseEntity;
import java.util.Optional;

@RestController
@RequestMapping("/conductor")
public class ConductorController {

    private final TripRepository tripRepository;
    private final StopRepository stopRepository;
    private final TicketRepository ticketRepository;

    public ConductorController(TripRepository tripRepository,
                            StopRepository stopRepository,
                            TicketRepository ticketRepository) {
        this.tripRepository = tripRepository;
        this.stopRepository = stopRepository;
        this.ticketRepository = ticketRepository;
    }

    @GetMapping("/test")
    public String conductorAccess() {
        return "Conductor access granted";
    }

    @PostMapping("/tickets")
    public ResponseEntity<?> sellTicket(@RequestBody TicketRequest request) {

        // 1. Fetch Trip
        Optional<Trip> tripOptional = tripRepository.findById(request.getTripId());
        if (tripOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("Trip not found");
        }

        Trip trip = tripOptional.get();

        // 2. Check seat availability
        if (trip.getAvailableSeats() < request.getNumberOfPassengers()) {
            return ResponseEntity.badRequest().body("Not enough seats available");
        }

        // 3. Fetch Stops
        Stop boarding = stopRepository.findById(request.getBoardingStopId())
                .orElseThrow(() -> new RuntimeException("Boarding stop not found"));

        Stop destination = stopRepository.findById(request.getDestinationStopId())
                .orElseThrow(() -> new RuntimeException("Destination stop not found"));

        // 4. Create Ticket
        Ticket ticket = new Ticket();
        ticket.setTrip(trip);
        ticket.setBoardingStop(boarding);
        ticket.setDestinationStop(destination);
        ticket.setNumberOfPassengers(request.getNumberOfPassengers());
        ticket.setFare(request.getFare());
        ticket.setPassengerCategory(request.getPassengerCategory());
        ticket.setStatus("BOOKED");

        // 5. Reduce seats
        trip.setAvailableSeats(trip.getAvailableSeats() - request.getNumberOfPassengers());

        // 6. Save both
        ticketRepository.save(ticket);
        tripRepository.save(trip);

        return ResponseEntity.ok("Ticket booked successfully");
    }
}