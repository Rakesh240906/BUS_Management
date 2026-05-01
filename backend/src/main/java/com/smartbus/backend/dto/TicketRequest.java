package com.smartbus.backend.dto;

public class TicketRequest {

    private Long tripId;
    private Long boardingStopId;
    private Long destinationStopId;
    private int numberOfPassengers;
    private double fare;
    private String passengerCategory;

    public Long getTripId() { return tripId; }
    public void setTripId(Long tripId) { this.tripId = tripId; }

    public Long getBoardingStopId() { return boardingStopId; }
    public void setBoardingStopId(Long boardingStopId) { this.boardingStopId = boardingStopId; }

    public Long getDestinationStopId() { return destinationStopId; }
    public void setDestinationStopId(Long destinationStopId) { this.destinationStopId = destinationStopId; }

    public int getNumberOfPassengers() { return numberOfPassengers; }
    public void setNumberOfPassengers(int numberOfPassengers) { this.numberOfPassengers = numberOfPassengers; }

    public double getFare() { return fare; }
    public void setFare(double fare) { this.fare = fare; }

    public String getPassengerCategory() { return passengerCategory; }
    public void setPassengerCategory(String passengerCategory) { this.passengerCategory = passengerCategory; }
}