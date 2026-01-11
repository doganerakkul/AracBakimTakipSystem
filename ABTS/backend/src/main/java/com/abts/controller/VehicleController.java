package com.abts.controller;

import com.abts.dto.VehicleRequest;
import com.abts.dto.VehicleResponse;
import com.abts.exception.ResourceNotFoundException;
import com.abts.model.Vehicle;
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
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {
    private final VehicleRepository vehicleRepository;

    public VehicleController(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping
    public List<VehicleResponse> list(@RequestParam(required = false) String ownerEmail) {
        List<Vehicle> vehicles = (ownerEmail == null || ownerEmail.isBlank())
            ? vehicleRepository.findAll()
            : vehicleRepository.findByOwnerEmail(ownerEmail);
        return vehicles.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public VehicleResponse get(@PathVariable Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        return toResponse(vehicle);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(@Valid @RequestBody VehicleRequest request) {
        if (vehicleRepository.existsByPlate(request.getPlate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Plate already exists");
        }
        Vehicle vehicle = new Vehicle();
        applyRequest(vehicle, request);
        return toResponse(vehicleRepository.save(vehicle));
    }

    @PutMapping("/{id}")
    public VehicleResponse update(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        Vehicle vehicle = vehicleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (vehicleRepository.existsByPlateAndIdNot(request.getPlate(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Plate already exists");
        }

        applyRequest(vehicle, request);
        return toResponse(vehicleRepository.save(vehicle));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicle not found");
        }
        vehicleRepository.deleteById(id);
    }

    private void applyRequest(Vehicle vehicle, VehicleRequest request) {
        vehicle.setPlate(request.getPlate());
        vehicle.setBrand(request.getBrand());
        vehicle.setModel(request.getModel());
        vehicle.setModelYear(request.getModelYear());
        vehicle.setMileage(request.getMileage());
        vehicle.setFuelTransmission(request.getFuelTransmission());
        vehicle.setNotes(request.getNotes());
        if (request.getOwnerEmail() != null && !request.getOwnerEmail().isBlank()) {
            vehicle.setOwnerEmail(request.getOwnerEmail());
        }
    }

    private VehicleResponse toResponse(Vehicle vehicle) {
        VehicleResponse response = new VehicleResponse();
        response.setId(vehicle.getId());
        response.setPlate(vehicle.getPlate());
        response.setBrand(vehicle.getBrand());
        response.setModel(vehicle.getModel());
        response.setModelYear(vehicle.getModelYear());
        response.setMileage(vehicle.getMileage());
        response.setFuelTransmission(vehicle.getFuelTransmission());
        response.setNotes(vehicle.getNotes());
        response.setOwnerEmail(vehicle.getOwnerEmail());
        response.setCreatedAt(vehicle.getCreatedAt());
        response.setUpdatedAt(vehicle.getUpdatedAt());
        return response;
    }
}
