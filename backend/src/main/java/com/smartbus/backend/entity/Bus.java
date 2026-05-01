package com.smartbus.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "buses")
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String busNumber;

    private int capacity;

    @Column(name = "is_female_free")
    private boolean isFemaleFree;

    // Getters and Setters

    public Long getId() { return id; }

    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public boolean isFemaleFree() { return isFemaleFree; }
    public void setFemaleFree(boolean femaleFree) { isFemaleFree = femaleFree; }
}