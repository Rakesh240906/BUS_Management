package com.smartbus.backend.dto;

public class LocationUpdateRequest {

    private Long tripId;
    private Double latitude;
    private Double longitude;
    private String traffic;
    private Double speed;
    private Double accuracy;

    public Long getTripId() {
        return tripId;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getTraffic() {
        return traffic;
    }

    public Double getSpeed() {
        return speed;
    }

    public Double getAccuracy() {
        return accuracy;
    }
}