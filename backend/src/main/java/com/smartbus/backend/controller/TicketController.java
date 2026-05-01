package com.smartbus.backend.controller;

import com.smartbus.backend.service.TicketService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/book")
    public String bookTicket(
            @RequestParam Long tripId,
            @RequestParam Long boardingStopId,
            @RequestParam Long destinationStopId,
            @RequestParam int passengers,
            @RequestParam double fare) {

        return ticketService.bookTicket(
                tripId,
                boardingStopId,
                destinationStopId,
                passengers,
                fare
        );
    }

    @DeleteMapping("/cancel/{ticketId}")
    public String cancelTicket(@PathVariable Long ticketId) {
        return ticketService.cancelTicket(ticketId);
    }


}