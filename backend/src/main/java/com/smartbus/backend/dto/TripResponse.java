package com.smartbus.backend.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TripResponse {

    @JsonProperty("tripId")
    private Long tripId;
    @JsonProperty("busNumber")
    private String busNumber;
    @JsonProperty("routeId")
    private Long routeId;
    @JsonProperty("routeName")
    private String routeName;
    @JsonProperty("startTime")
    private LocalDateTime startTime;
    @JsonProperty("endTime")
    private LocalDateTime endTime;
    @JsonProperty("totalSeats")
    private int totalSeats;
    @JsonProperty("availableSeats")
    private int availableSeats;
    @JsonProperty("status")
    private String status;
    @JsonProperty("isFemaleFree")
    private boolean isFemaleFree;
    @JsonProperty("fare")
    private double fare;

    public TripResponse() {}

    public TripResponse(Long tripId,
                        String busNumber,
                        Long routeId,
                        String routeName,
                        LocalDateTime startTime,
                        LocalDateTime endTime,
                        int totalSeats,
                        int availableSeats,
                        String status,
                        boolean isFemaleFree,
                        double fare) {
        this.tripId = tripId;
        this.busNumber = busNumber;
        this.routeId = routeId;
        this.routeName = routeName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.status = status;
        this.isFemaleFree = isFemaleFree;
        this.fare = fare;
    }

    @JsonProperty("tripId")
    public Long getTripId() { return tripId; }
    @JsonProperty("busNumber")
    public String getBusNumber() { return busNumber; }
    @JsonProperty("routeId")
    public Long getRouteId() { return routeId; }
    @JsonProperty("routeName")
    public String getRouteName() { return routeName; }
    @JsonProperty("status")
    public String getStatus() { return status; }
    @JsonProperty("startTime")
    public LocalDateTime getStartTime() { return startTime; }
    @JsonProperty("endTime")
    public LocalDateTime getEndTime() { return endTime; }
    @JsonProperty("totalSeats")
    public int getTotalSeats() { return totalSeats; }
    @JsonProperty("availableSeats")
    public int getAvailableSeats() { return availableSeats; }
    @JsonProperty("isFemaleFree")
    public boolean isFemaleFree() { return isFemaleFree; }
    @JsonProperty("fare")
    public double getFare() { return fare; }
}