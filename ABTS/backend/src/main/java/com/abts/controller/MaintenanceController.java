package com.abts.controller;

import com.abts.dto.MaintenanceRequest;
import com.abts.dto.MaintenanceResponse;
import com.abts.exception.ResourceNotFoundException;
import com.abts.model.Maintenance;
import com.abts.model.Vehicle;
import com.abts.repository.MaintenanceRepository;
import com.abts.repository.VehicleRepository;
import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/maintenances")
public class MaintenanceController {
    private final MaintenanceRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;

    public MaintenanceController(MaintenanceRepository maintenanceRepository, VehicleRepository vehicleRepository) {
        this.maintenanceRepository = maintenanceRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping
    public List<MaintenanceResponse> list(
        @RequestParam(required = false) Long vehicleId,
        @RequestParam(required = false) String ownerEmail
    ) {
        List<Maintenance> maintenances;
        if (ownerEmail != null && !ownerEmail.isBlank()) {
            maintenances = maintenanceRepository.findByVehicleOwnerEmail(ownerEmail);
        } else if (vehicleId != null) {
            maintenances = maintenanceRepository.findByVehicleId(vehicleId);
        } else {
            maintenances = maintenanceRepository.findAll();
        }

        return maintenances.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public MaintenanceResponse get(@PathVariable Long id) {
        Maintenance maintenance = maintenanceRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Maintenance not found"));
        return toResponse(maintenance);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceResponse create(@Valid @RequestBody MaintenanceRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        Maintenance maintenance = new Maintenance();
        maintenance.setVehicle(vehicle);
        applyRequest(maintenance, request);
        return toResponse(maintenanceRepository.save(maintenance));
    }

    @PutMapping("/{id}")
    public MaintenanceResponse update(@PathVariable Long id, @Valid @RequestBody MaintenanceRequest request) {
        Maintenance maintenance = maintenanceRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Maintenance not found"));

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        maintenance.setVehicle(vehicle);
        applyRequest(maintenance, request);
        return toResponse(maintenanceRepository.save(maintenance));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!maintenanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Maintenance not found");
        }
        maintenanceRepository.deleteById(id);
    }

    private void applyRequest(Maintenance maintenance, MaintenanceRequest request) {
        maintenance.setType(request.getType());
        maintenance.setDate(request.getDate());
        maintenance.setMileage(request.getMileage());
        maintenance.setEstimatedCost(request.getEstimatedCost());
        maintenance.setCost(request.getCost());
        maintenance.setNotes(request.getNotes());
        maintenance.setStatus(request.getStatus());
    }

    private MaintenanceResponse toResponse(Maintenance maintenance) {
        MaintenanceResponse response = new MaintenanceResponse();
        response.setId(maintenance.getId());
        response.setVehicleId(maintenance.getVehicle().getId());
        response.setType(maintenance.getType());
        response.setDate(maintenance.getDate());
        response.setMileage(maintenance.getMileage());
        response.setEstimatedCost(maintenance.getEstimatedCost());
        response.setCost(maintenance.getCost());
        response.setNotes(maintenance.getNotes());
        response.setStatus(maintenance.getStatus());
        response.setCreatedAt(maintenance.getCreatedAt());
        return response;
    }
}
