package com.abts.controller;

import com.abts.dto.FaultRequest;
import com.abts.dto.FaultResponse;
import com.abts.exception.ResourceNotFoundException;
import com.abts.model.Fault;
import com.abts.model.Vehicle;
import com.abts.repository.FaultRepository;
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
@RequestMapping("/api/faults")
public class FaultController {
    private final FaultRepository faultRepository;
    private final VehicleRepository vehicleRepository;

    public FaultController(FaultRepository faultRepository, VehicleRepository vehicleRepository) {
        this.faultRepository = faultRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping
    public List<FaultResponse> list(
        @RequestParam(required = false) Long vehicleId,
        @RequestParam(required = false) String ownerEmail
    ) {
        List<Fault> faults;
        if (ownerEmail != null && !ownerEmail.isBlank()) {
            faults = faultRepository.findByVehicleOwnerEmail(ownerEmail);
        } else if (vehicleId != null) {
            faults = faultRepository.findByVehicleId(vehicleId);
        } else {
            faults = faultRepository.findAll();
        }
        return faults.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public FaultResponse get(@PathVariable Long id) {
        Fault fault = faultRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Fault not found"));
        return toResponse(fault);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FaultResponse create(@Valid @RequestBody FaultRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        Fault fault = new Fault();
        fault.setVehicle(vehicle);
        applyRequest(fault, request);
        return toResponse(faultRepository.save(fault));
    }

    @PutMapping("/{id}")
    public FaultResponse update(@PathVariable Long id, @Valid @RequestBody FaultRequest request) {
        Fault fault = faultRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Fault not found"));

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        fault.setVehicle(vehicle);
        applyRequest(fault, request);
        return toResponse(faultRepository.save(fault));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!faultRepository.existsById(id)) {
            throw new ResourceNotFoundException("Fault not found");
        }
        faultRepository.deleteById(id);
    }

    private void applyRequest(Fault fault, FaultRequest request) {
        fault.setTitle(request.getTitle());
        fault.setPriority(request.getPriority());
        fault.setDate(request.getDate());
        fault.setMileage(request.getMileage());
        fault.setDetails(request.getDetails());
        fault.setStatus(request.getStatus());
    }

    private FaultResponse toResponse(Fault fault) {
        FaultResponse response = new FaultResponse();
        response.setId(fault.getId());
        response.setVehicleId(fault.getVehicle().getId());
        response.setTitle(fault.getTitle());
        response.setPriority(fault.getPriority());
        response.setDate(fault.getDate());
        response.setMileage(fault.getMileage());
        response.setDetails(fault.getDetails());
        response.setStatus(fault.getStatus());
        response.setCreatedAt(fault.getCreatedAt());
        return response;
    }
}
