package model;

/** Stores vehicles and drivers in arrays (Assignment 3: FleetRepository, data store D1). */
public class FleetRepository {
    private Vehicle[] vehicles = new Vehicle[20];
    private Driver[] drivers = new Driver[20];
    private int vehicleCount = 0;
    private int driverCount = 0;

    public boolean saveVehicle(Vehicle vehicle) {
        if (findVehicle(vehicle.getRegistrationNumber()) != null || vehicleCount >= vehicles.length) {
            return false;                       // registration number must be unique (FR-01)
        }
        vehicles[vehicleCount] = vehicle;
        vehicleCount++;
        return true;
    }

    public Vehicle findVehicle(String registrationNumber) {
        for (int i = 0; i < vehicleCount; i++) {
            if (vehicles[i].getRegistrationNumber().equalsIgnoreCase(registrationNumber)) {
                return vehicles[i];
            }
        }
        return null;
    }

    public boolean saveDriver(Driver driver) {
        if (findDriver(driver.getEmployeeId()) != null || driverCount >= drivers.length) {
            return false;                       // employee ID must be unique (FR-03)
        }
        drivers[driverCount] = driver;
        driverCount++;
        return true;
    }

    public Driver findDriver(String employeeId) {
        for (int i = 0; i < driverCount; i++) {
            if (drivers[i].getEmployeeId().equalsIgnoreCase(employeeId)) {
                return drivers[i];
            }
        }
        return null;
    }

    /** Array passed to a method: counts the Active vehicles in the given array. */
    public int countActiveVehicles(Vehicle[] list, int count) {
        int active = 0;
        for (int i = 0; i < count; i++) {
            if (list[i].isActive()) {
                active++;
            }
        }
        return active;
    }

    public Vehicle[] getVehicles() { return vehicles; }
    public int getVehicleCount() { return vehicleCount; }
    public int getDriverCount() { return driverCount; }
}
