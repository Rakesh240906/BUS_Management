package com.smartbus.backend.service;

import com.smartbus.backend.entity.RouteStop;
import com.smartbus.backend.repository.RouteStopRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RouteStopService {

    private final RouteStopRepository routeStopRepository;

    public RouteStopService(RouteStopRepository routeStopRepository) {
        this.routeStopRepository = routeStopRepository;
    }

    public List<RouteStop> getStopsForRoute(Long routeId) {
        return routeStopRepository.findByRouteIdOrderByStopOrder(routeId);
    }
}