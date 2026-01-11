package com.abts.repository;

import com.abts.model.Fault;
import com.abts.model.enums.FaultStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FaultRepository extends JpaRepository<Fault, Long> {
    List<Fault> findByVehicleId(Long vehicleId);
    List<Fault> findByVehicleOwnerEmail(String ownerEmail);

    long countByStatus(FaultStatus status);

    List<Fault> findTop10ByStatusOrderByDateDesc(FaultStatus status);
}
