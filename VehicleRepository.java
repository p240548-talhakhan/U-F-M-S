package repository;

import java.util.List;
import model.Vehicle;

/** Storage contract for vehicles only (ISP: split out of the old FleetRepository). */
public interface VehicleRepository {
    boolean saveVehicle(Vehicle vehicle);          // false if the registration number already exists (FR-01)
    Vehicle findVehicle(String registrationNumber); // null if not found
    List<Vehicle> findAllVehicles();
}
