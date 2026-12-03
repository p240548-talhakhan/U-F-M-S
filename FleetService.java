package service;

import java.util.ArrayList;
import java.util.List;
import model.Driver;
import model.User;
import model.Vehicle;
import repository.DriverRepository;
import repository.VehicleRepository;

/** Manage Vehicles (UC-01, FR-01, FR-02): validation and rules for vehicle records. */
public class FleetService {
    private final VehicleRepository vehicleRepository;   // DIP: interfaces, injected
    private final DriverRepository driverRepository;

    public FleetService(VehicleRepository vehicleRepository, DriverRepository driverRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
    }

    /** Adds a vehicle. A blank department is allowed (the shorter Vehicle constructor is used). */
    public Vehicle addVehicle(User actor, String registrationNumber, String vehicleType,
                              String fuelType, double tankCapacityLitres, String department)
            throws ValidationException {
        requirePermission(actor, "Manage Vehicles");
        String reg = clean(registrationNumber);
        String type = clean(vehicleType);
        String fuel = clean(fuelType).toUpperCase();
        if (reg.isEmpty()) throw new ValidationException("Registration number is required.");
        if (type.isEmpty()) throw new ValidationException("Vehicle type is required.");
        if (!fuel.equals("PETROL") && !fuel.equals("DIESEL")) {
            throw new ValidationException("Fuel type must be PETROL or DIESEL.");
        }
        if (!(tankCapacityLitres > 0) || Double.isInfinite(tankCapacityLitres)) {
            throw new ValidationException("Tank capacity must be a number above zero.");
        }
        String dept = clean(department);
        Vehicle vehicle = dept.isEmpty()
                ? new Vehicle(reg, type, fuel, tankCapacityLitres)               // constructor overloading
                : new Vehicle(reg, type, fuel, tankCapacityLitres, dept);
        if (!vehicleRepository.saveVehicle(vehicle)) {
            throw new ValidationException("Registration number " + reg + " already exists.");
        }
        return vehicle;
    }

    /** Marks a vehicle Inactive (FR-02). An Inactive vehicle no longer appears in the request form. */
    public Vehicle deactivateVehicle(User actor, String registrationNumber) throws ValidationException {
        requirePermission(actor, "Manage Vehicles");
        Vehicle vehicle = vehicleRepository.findVehicle(clean(registrationNumber));
        if (vehicle == null) throw new ValidationException("Vehicle not found: " + registrationNumber);
        if (!vehicle.isActive()) throw new ValidationException(vehicle.getRegistrationNumber() + " is already Inactive.");
        vehicle.markInactive();
        return vehicle;
    }

    public List<Vehicle> getAllVehicles() { return vehicleRepository.findAllVehicles(); }

    /** Only Active vehicles (used by the fuel request form). */
    public List<Vehicle> getActiveVehicles() {
        List<Vehicle> active = new ArrayList<>();
        for (Vehicle v : vehicleRepository.findAllVehicles()) {
            if (v.isActive()) active.add(v);
        }
        return active;
    }

    public int countActiveVehicles() { return getActiveVehicles().size(); }

    public Vehicle findVehicle(String registrationNumber) {
        return vehicleRepository.findVehicle(clean(registrationNumber));
    }

    public Driver findDriver(String employeeId) {
        return driverRepository.findDriver(clean(employeeId));
    }

    private void requirePermission(User actor, String action) throws ValidationException {
        if (actor == null || !actor.canPerform(action)) {
            throw new ValidationException("Not allowed: only a user with permission \"" + action + "\" can do this.");
        }
    }

    private String clean(String text) { return text == null ? "" : text.trim(); }
}
