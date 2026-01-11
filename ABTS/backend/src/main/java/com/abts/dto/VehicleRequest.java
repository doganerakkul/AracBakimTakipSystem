package com.abts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class VehicleRequest {
    @NotBlank
    @Size(max = 32)
    private String plate;

    @Size(max = 60)
    private String brand;

    @Size(max = 60)
    private String model;

    private Integer modelYear;

    private Integer mileage;

    @Size(max = 60)
    private String fuelTransmission;

    @Size(max = 1000)
    private String notes;

    @Size(max = 180)
    private String ownerEmail;

    public String getPlate() {
        return plate;
    }

    public void setPlate(String plate) {
        this.plate = plate;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getModelYear() {
        return modelYear;
    }

    public void setModelYear(Integer modelYear) {
        this.modelYear = modelYear;
    }

    public Integer getMileage() {
        return mileage;
    }

    public void setMileage(Integer mileage) {
        this.mileage = mileage;
    }

    public String getFuelTransmission() {
        return fuelTransmission;
    }

    public void setFuelTransmission(String fuelTransmission) {
        this.fuelTransmission = fuelTransmission;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public void setOwnerEmail(String ownerEmail) {
        this.ownerEmail = ownerEmail;
    }
}
