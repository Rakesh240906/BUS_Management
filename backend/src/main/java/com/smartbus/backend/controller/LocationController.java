package com.smartbus.backend.controller;

import com.smartbus.backend.dto.LocationUpdateRequest;
import com.smartbus.backend.entity.BusLocation;
import com.smartbus.backend.service.LocationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/location")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @PostMapping("/update")
    public BusLocation updateLocation(@RequestBody LocationUpdateRequest request) {
        return locationService.updateLocation(request);
    }

    @GetMapping("/{tripId}")
    public BusLocation getLocation(@PathVariable Long tripId) {
        return locationService.getLocation(tripId);
    }
}