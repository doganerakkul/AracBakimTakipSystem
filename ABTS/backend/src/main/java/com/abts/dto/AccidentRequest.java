package com.abts.dto;

import com.abts.model.enums.AccidentFaultStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class AccidentRequest {
    @NotNull
    private Long vehicleId;

    @NotNull
    private LocalDate date;

    @Size(max = 180)
    private String location;

    @NotNull
    private AccidentFaultStatus faultStatus;

    @Size(max = 1500)
    private String description;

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
}
