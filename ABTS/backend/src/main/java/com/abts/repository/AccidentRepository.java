package com.abts.repository;

import com.abts.model.Accident;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccidentRepository extends JpaRepository<Accident, Long> {
    List<Accident> findByVehicleId(Long vehicleId);
    List<Accident> findByVehicleOwnerEmail(String ownerEmail);
}
