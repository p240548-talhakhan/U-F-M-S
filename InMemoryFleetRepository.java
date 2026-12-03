package repository;

import java.util.ArrayList;
import java.util.List;
import model.Driver;
import model.Vehicle;

/**
 * Keeps vehicles and drivers in memory (data store D1).
 * ISP: one class implements TWO small interfaces, VehicleRepository and DriverRepository.
 */
public class InMemoryFleetRepository implements VehicleRepository, DriverRepository {
    private final List<Vehicle> vehicles = new ArrayList<>();
    private final List<Driver> drivers = new ArrayList<>();

    @Override
    public boolean saveVehicle(Vehicle vehicle) {
        if (findVehicle(vehicle.getRegistrationNumber()) != null) {
            return false;                       // registration number must be unique (FR-01)
        }
        vehicles.add(vehicle);
        return true;
    }

    @Override
    public Vehicle findVehicle(String registrationNumber) {
        for (Vehicle v : vehicles) {
            if (v.getRegistrationNumber().equalsIgnoreCase(registrationNumber)) {
                return v;
            }
        }
        return null;
    }

    @Override
    public List<Vehicle> findAllVehicles() { return new ArrayList<>(vehicles); }

    @Override
    public boolean saveDriver(Driver driver) {
        if (findDriver(driver.getEmployeeId()) != null) {
            return false;                       // employee ID must be unique (FR-03)
        }
        drivers.add(driver);
        return true;
    }

    @Override
    public Driver findDriver(String employeeId) {
        for (Driver d : drivers) {
            if (d.getEmployeeId().equalsIgnoreCase(employeeId)) {
                return d;
            }
        }
        return null;
    }

    @Override
    public List<Driver> findAllDrivers() { return new ArrayList<>(drivers); }
}
