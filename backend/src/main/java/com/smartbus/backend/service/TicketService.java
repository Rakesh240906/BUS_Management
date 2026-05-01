package com.smartbus.backend.service;

import com.smartbus.backend.entity.*;
import com.smartbus.backend.repository.*;
import org.springframework.stereotype.Service;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TripRepository tripRepository;
    private final StopRepository stopRepository;

    public TicketService(TicketRepository ticketRepository,
                         TripRepository tripRepository,
                         StopRepository stopRepository) {
        this.ticketRepository = ticketRepository;
        this.tripRepository = tripRepository;
        this.stopRepository = stopRepository;
    }

    public String bookTicket(Long tripId,
                             Long boardingStopId,
                             Long destinationStopId,
                             int passengers,
                             double fare) {

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        Stop boarding = stopRepository.findById(boardingStopId)
                .orElseThrow(() -> new RuntimeException("Boarding stop not found"));

        Stop destination = stopRepository.findById(destinationStopId)
                .orElseThrow(() -> new RuntimeException("Destination stop not found"));

        if (trip.getAvailableSeats() < passengers) {
            return "Not enough seats available";
        }

        trip.setAvailableSeats(trip.getAvailableSeats() - passengers);
        tripRepository.save(trip);

        Ticket ticket = new Ticket();
        ticket.setTrip(trip);
        ticket.setBoardingStop(boarding);
        ticket.setDestinationStop(destination);
        ticket.setNumberOfPassengers(passengers);
        ticket.setFare(fare);
        ticket.setStatus("BOOKED");

        ticketRepository.save(ticket);

        return "Ticket booked successfully";
    }

    public String cancelTicket(Long ticketId) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        if (ticket.getStatus().equals("CANCELLED")) {
            return "Ticket already cancelled";
        }

        Trip trip = ticket.getTrip();

        // Restore seats
        trip.setAvailableSeats(
                trip.getAvailableSeats() + ticket.getNumberOfPassengers()
        );

        tripRepository.save(trip);

        // Update status instead of delete
        ticket.setStatus("CANCELLED");
        ticketRepository.save(ticket);

        return "Ticket cancelled successfully";
    }
}