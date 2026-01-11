package com.abts.repository;

import com.abts.model.Vehicle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    boolean existsByPlate(String plate);
    boolean existsByPlateAndIdNot(String plate, Long id);
    List<Vehicle> findByOwnerEmail(String ownerEmail);
}
