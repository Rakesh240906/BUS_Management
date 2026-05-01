package com.smartbus.backend.dto;

import java.util.List;

public class RouteRequest {
    private String routeName;
    private List<Long> stopIds;
    private Long busId;

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public List<Long> getStopIds() { return stopIds; }
    public void setStopIds(List<Long> stopIds) { this.stopIds = stopIds; }

    public Long getBusId() { return busId; }
    public void setBusId(Long busId) { this.busId = busId; }
}
