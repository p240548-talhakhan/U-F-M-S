package repository;

import java.util.List;
import model.Driver;

/** Storage contract for drivers only (ISP: split out of the old FleetRepository). */
public interface DriverRepository {
    boolean saveDriver(Driver driver);             // false if the employee ID already exists (FR-03)
    Driver findDriver(String employeeId);          // null if not found
    List<Driver> findAllDrivers();
}
