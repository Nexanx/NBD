package app.rental.repo;

import app.rental.model.Rent;


import java.time.LocalDateTime;
import java.util.*;

public interface RentRepository {
    Rent save(Rent rent);
    Optional<Rent> findById(UUID id);
    List<Rent> findAll();


    List<Rent> findActiveByVehicle(UUID vehicleId); // endTime IS NULL
    long countActiveByClient(UUID clientId);


    void finishRent(UUID rentId, LocalDateTime finishedAt);
}
