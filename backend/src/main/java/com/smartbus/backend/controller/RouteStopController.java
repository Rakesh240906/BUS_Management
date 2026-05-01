package com.smartbus.backend.controller;

import com.smartbus.backend.entity.RouteStop;
import com.smartbus.backend.service.RouteStopService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/routes")
public class RouteStopController {

    private final RouteStopService routeStopService;

    public RouteStopController(RouteStopService routeStopService) {
        this.routeStopService = routeStopService;
    }

    @GetMapping("/{routeId}/stops")
    public List<RouteStop> getRouteStops(@PathVariable Long routeId) {
        return routeStopService.getStopsForRoute(routeId);
    }
}