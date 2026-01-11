package com.abts.dto;

import com.abts.model.enums.AccidentFaultStatus;
import java.time.Instant;
import java.time.LocalDate;

public class AccidentResponse {
    private Long id;
    private Long vehicleId;
    private LocalDate date;
    private String location;
    private AccidentFaultStatus faultStatus;
    private String description;
    private Instant createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public AccidentFaultStatus getFaultStatus() {
        return faultStatus;
    }

    public void setFaultStatus(AccidentFaultStatus faultStatus) {
        this.faultStatus = faultStatus;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
