package com.abts.repository;

import com.abts.model.Maintenance;
import com.abts.model.enums.MaintenanceStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {
    List<Maintenance> findByVehicleId(Long vehicleId);
    List<Maintenance> findByVehicleOwnerEmail(String ownerEmail);

    long countByStatus(MaintenanceStatus status);

    List<Maintenance> findTop10ByStatusOrderByDateAsc(MaintenanceStatus status);

    List<Maintenance> findTop10ByStatusAndDateGreaterThanEqualOrderByDateAsc(
        MaintenanceStatus status,
        LocalDate date
    );

    @Query("select coalesce(sum(m.cost), 0) from Maintenance m where m.date >= :start and m.date < :end")
    BigDecimal sumCostBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("select coalesce(sum(m.estimatedCost), 0) from Maintenance m where m.date >= :start and m.date < :end")
    BigDecimal sumEstimatedCostBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
