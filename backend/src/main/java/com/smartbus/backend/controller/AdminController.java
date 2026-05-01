package com.smartbus.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartbus.backend.repository.*;
import com.smartbus.backend.entity.*;
import com.smartbus.backend.dto.RouteRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final TripRepository tripRepository;
    private final TicketRepository ticketRepository;
    private final BusRepository busRepository;
    private final RouteRepository routeRepository;
    private final StopRepository stopRepository;
    private final RouteStopRepository routeStopRepository;

    public AdminController(TripRepository tripRepository,
                        TicketRepository ticketRepository,
                        BusRepository busRepository,
                        RouteRepository routeRepository,
                        StopRepository stopRepository,
                        RouteStopRepository routeStopRepository) {
        this.tripRepository = tripRepository;
        this.ticketRepository = ticketRepository;
        this.busRepository = busRepository;
        this.routeRepository = routeRepository;
        this.stopRepository = stopRepository;
        this.routeStopRepository = routeStopRepository;
    }

    // @PostMapping("/generate-schedule")
    // public String generateSchedule() {
    //     return schedulerService.generateDailySchedule();
    // }

    // @GetMapping("/test")
    // public String adminAccess() {
    //     return "Admin access granted";
    // }

    @GetMapping("/analytics/total-trips")
    public long getTotalTrips() {
        return tripRepository.count();
    }

    @GetMapping("/analytics/total-tickets")
    public long getTotalTickets() {
        return ticketRepository.count();
    }

    @GetMapping("/analytics/total-revenue")
    public double getTotalRevenue() {
        return ticketRepository.findAll()
                .stream()
                .mapToDouble(ticket -> ticket.getFare())
                .sum();
    }

    @GetMapping("/analytics/occupancy")
    public double getOccupancyPercentage() {

        int totalSeats = tripRepository.findAll()
                .stream()
                .mapToInt(trip -> trip.getTotalSeats())
                .sum();

        int availableSeats = tripRepository.findAll()
                .stream()
                .mapToInt(trip -> trip.getAvailableSeats())
                .sum();

        int bookedSeats = totalSeats - availableSeats;

        if (totalSeats == 0) return 0;

        return (bookedSeats * 100.0) / totalSeats;
    }

    @GetMapping("/buses")
    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    @PostMapping("/routes/create")
    public ResponseEntity<?> createRoute(@RequestBody RouteRequest request) {
        try {
            // 1. Create and Save Route
            Route route = new Route();
            route.setRouteName(request.getRouteName());
            route.setDistanceKm(request.getStopIds().size() * 5.0); // Rough estimate
            route = routeRepository.save(route);

            // 2. Create RouteStops
            List<RouteStop> routeStops = new ArrayList<>();
            for (int i = 0; i < request.getStopIds().size(); i++) {
                Long stopId = request.getStopIds().get(i);
                Stop stop = stopRepository.findById(stopId)
                        .orElseThrow(() -> new RuntimeException("Stop not found: " + stopId));
                
                RouteStop rs = new RouteStop();
                rs.setRoute(route);
                rs.setStop(stop);
                rs.setStopOrder(i + 1);
                routeStops.add(routeStopRepository.save(rs));
            }

            // 3. Create initial Trip assigned to the mandatory Bus
            Bus bus = busRepository.findById(request.getBusId())
                    .orElseThrow(() -> new RuntimeException("Bus not found"));

            Trip trip = new Trip();
            trip.setRoute(route);
            trip.setBus(bus);
            trip.setStartTime(LocalDateTime.now().plusMinutes(5)); // Starts in 5 mins
            trip.setEndTime(LocalDateTime.now().plusMinutes(120)); // Approx 2 hours
            trip.setStatus("SCHEDULED");
            trip.setTotalSeats(bus.getCapacity());
            trip.setAvailableSeats(bus.getCapacity());
            tripRepository.save(trip);

            return ResponseEntity.ok("Route and initial trip created successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error creating route: " + e.getMessage());
        }
    }
}