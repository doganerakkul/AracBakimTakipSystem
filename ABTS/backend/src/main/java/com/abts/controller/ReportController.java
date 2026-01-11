package com.abts.controller;

import com.abts.dto.FaultResponse;
import com.abts.dto.MaintenanceResponse;
import com.abts.dto.ReportSummaryResponse;
import com.abts.model.Fault;
import com.abts.model.Maintenance;
import com.abts.model.Vehicle;
import com.abts.model.enums.FaultStatus;
import com.abts.model.enums.MaintenanceStatus;
import com.abts.repository.FaultRepository;
import com.abts.repository.MaintenanceRepository;
import com.abts.repository.VehicleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final VehicleRepository vehicleRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final FaultRepository faultRepository;

    public ReportController(
        VehicleRepository vehicleRepository,
        MaintenanceRepository maintenanceRepository,
        FaultRepository faultRepository
    ) {
        this.vehicleRepository = vehicleRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.faultRepository = faultRepository;
    }

    @GetMapping("/summary")
    public ReportSummaryResponse summary(@RequestParam(required = false) String ownerEmail) {
        ReportSummaryResponse response = new ReportSummaryResponse();
        LocalDate now = LocalDate.now();
        LocalDate start = now.withDayOfMonth(1);
        LocalDate end = start.plusMonths(1);

        if (ownerEmail != null && !ownerEmail.isBlank()) {
            List<Vehicle> vehicles = vehicleRepository.findByOwnerEmail(ownerEmail);
            List<Maintenance> maintenances = maintenanceRepository.findByVehicleOwnerEmail(ownerEmail);
            List<Fault> faults = faultRepository.findByVehicleOwnerEmail(ownerEmail);

            response.setTotalVehicles(vehicles.size());
            response.setActiveMaintenances(maintenances.stream()
                .filter(item -> item.getStatus() == MaintenanceStatus.PLANNED)
                .count());
            response.setOpenFaults(faults.stream()
                .filter(item -> item.getStatus() == FaultStatus.OPEN)
                .count());
            BigDecimal cost = maintenances.stream()
                .filter(item -> item.getDate() != null && !item.getDate().isBefore(start) && item.getDate().isBefore(end))
                .map(Maintenance::getCost)
                .filter(item -> item != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal estimated = maintenances.stream()
                .filter(item -> item.getDate() != null && !item.getDate().isBefore(start) && item.getDate().isBefore(end))
                .map(Maintenance::getEstimatedCost)
                .filter(item -> item != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            response.setMonthlyCost(cost);
            response.setMonthlyEstimatedCost(estimated);
        } else {
            response.setTotalVehicles(vehicleRepository.count());
            response.setActiveMaintenances(maintenanceRepository.countByStatus(MaintenanceStatus.PLANNED));
            response.setOpenFaults(faultRepository.countByStatus(FaultStatus.OPEN));

            BigDecimal cost = maintenanceRepository.sumCostBetween(start, end);
            BigDecimal estimated = maintenanceRepository.sumEstimatedCostBetween(start, end);
            response.setMonthlyCost(cost);
            response.setMonthlyEstimatedCost(estimated);
        }
        return response;
    }

    @GetMapping("/open-faults")
    public List<FaultResponse> openFaults(@RequestParam(required = false) String ownerEmail) {
        List<Fault> faults = (ownerEmail != null && !ownerEmail.isBlank())
            ? faultRepository.findByVehicleOwnerEmail(ownerEmail).stream()
                .filter(item -> item.getStatus() == FaultStatus.OPEN)
                .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
                .limit(10)
                .collect(Collectors.toList())
            : faultRepository.findTop10ByStatusOrderByDateDesc(FaultStatus.OPEN);
        return faults.stream()
            .map(this::toFaultResponse)
            .collect(Collectors.toList());
    }

    @GetMapping("/upcoming-maintenance")
    public List<MaintenanceResponse> upcomingMaintenance(@RequestParam(required = false) String ownerEmail) {
        LocalDate today = LocalDate.now();
        List<Maintenance> maintenances = (ownerEmail != null && !ownerEmail.isBlank())
            ? maintenanceRepository.findByVehicleOwnerEmail(ownerEmail).stream()
                .filter(item -> item.getStatus() == MaintenanceStatus.PLANNED)
                .filter(item -> item.getDate() != null && !item.getDate().isBefore(today))
                .sorted((a, b) -> a.getDate().compareTo(b.getDate()))
                .limit(10)
                .collect(Collectors.toList())
            : maintenanceRepository
                .findTop10ByStatusAndDateGreaterThanEqualOrderByDateAsc(MaintenanceStatus.PLANNED, today);

        return maintenances.stream()
            .map(this::toMaintenanceResponse)
            .collect(Collectors.toList());
    }

    private FaultResponse toFaultResponse(Fault fault) {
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

    private MaintenanceResponse toMaintenanceResponse(Maintenance maintenance) {
        MaintenanceResponse response = new MaintenanceResponse();
        response.setId(maintenance.getId());
        response.setVehicleId(maintenance.getVehicle().getId());
        response.setType(maintenance.getType());
        response.setDate(maintenance.getDate());
        response.setMileage(maintenance.getMileage());
        response.setCost(maintenance.getCost());
        response.setNotes(maintenance.getNotes());
        response.setStatus(maintenance.getStatus());
        response.setCreatedAt(maintenance.getCreatedAt());
        return response;
    }
}
