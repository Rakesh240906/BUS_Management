package com.smartbus.backend.controller;

import com.smartbus.backend.entity.Stop;
import com.smartbus.backend.repository.StopRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/stops")
public class StopController {

    private final StopRepository stopRepository;

    public StopController(StopRepository stopRepository) {
        this.stopRepository = stopRepository;
    }

    @GetMapping
    public List<Stop> getAllStops() {
        return stopRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(
                        stop -> stop.getName() == null ? "" : stop.getName(),
                        String::compareToIgnoreCase
                ))
                .toList();
    }
}
