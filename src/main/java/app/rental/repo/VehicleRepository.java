package app.rental.repo;


import app.rental.model.Vehicle;

import java.util.*;


public interface VehicleRepository {
    Vehicle save(Vehicle vehicle);
    Optional<Vehicle> findById(UUID id);
    List<Vehicle> findAll();
    void deleteById(UUID id);
}
