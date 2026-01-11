package com.abts.controller;

import com.abts.dto.AccidentRequest;
import com.abts.dto.AccidentResponse;
import com.abts.exception.ResourceNotFoundException;
import com.abts.model.Accident;
import com.abts.model.Vehicle;
import com.abts.repository.AccidentRepository;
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
@RequestMapping("/api/accidents")
public class AccidentController {
    private final AccidentRepository accidentRepository;
    private final VehicleRepository vehicleRepository;

    public AccidentController(AccidentRepository accidentRepository, VehicleRepository vehicleRepository) {
        this.accidentRepository = accidentRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping
    public List<AccidentResponse> list(
        @RequestParam(required = false) Long vehicleId,
        @RequestParam(required = false) String ownerEmail
    ) {
        List<Accident> accidents;
        if (ownerEmail != null && !ownerEmail.isBlank()) {
            accidents = accidentRepository.findByVehicleOwnerEmail(ownerEmail);
        } else if (vehicleId != null) {
            accidents = accidentRepository.findByVehicleId(vehicleId);
        } else {
            accidents = accidentRepository.findAll();
        }
        return accidents.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public AccidentResponse get(@PathVariable Long id) {
        Accident accident = accidentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Accident not found"));
        return toResponse(accident);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccidentResponse create(@Valid @RequestBody AccidentRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        Accident accident = new Accident();
        accident.setVehicle(vehicle);
        applyRequest(accident, request);
        return toResponse(accidentRepository.save(accident));
    }

    @PutMapping("/{id}")
    public AccidentResponse update(@PathVariable Long id, @Valid @RequestBody AccidentRequest request) {
        Accident accident = accidentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Accident not found"));

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        accident.setVehicle(vehicle);
        applyRequest(accident, request);
        return toResponse(accidentRepository.save(accident));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!accidentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Accident not found");
        }
        accidentRepository.deleteById(id);
    }

    private void applyRequest(Accident accident, AccidentRequest request) {
        accident.setDate(request.getDate());
        accident.setLocation(request.getLocation());
        accident.setFaultStatus(request.getFaultStatus());
        accident.setDescription(request.getDescription());
    }

    private AccidentResponse toResponse(Accident accident) {
        AccidentResponse response = new AccidentResponse();
        response.setId(accident.getId());
        response.setVehicleId(accident.getVehicle().getId());
        response.setDate(accident.getDate());
        response.setLocation(accident.getLocation());
        response.setFaultStatus(accident.getFaultStatus());
        response.setDescription(accident.getDescription());
        response.setCreatedAt(accident.getCreatedAt());
        return response;
    }
}
