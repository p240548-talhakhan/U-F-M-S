package service;

import java.util.ArrayList;
import java.util.List;
import model.Driver;
import model.FuelRequest;
import model.Vehicle;
import repository.DriverRepository;
import repository.RequestRepository;
import repository.VehicleRepository;

/** Submit Fuel Request (UC-03, FR-04) and View Request Status (UC-04, FR-05). */
public class FuelRequestService {
    private final VehicleRepository vehicleRepository;   // DIP: interfaces, injected
    private final DriverRepository driverRepository;
    private final RequestRepository requestRepository;

    public FuelRequestService(VehicleRepository vehicleRepository, DriverRepository driverRepository,
                              RequestRepository requestRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.requestRepository = requestRepository;
    }

    public FuelRequest submitRequest(String driverId, String registrationNumber, double quantityLitres,
                                     int odometerReading, String purpose) throws ValidationException {
        Driver driver = findAllowedDriver(driverId, "Submit Fuel Request");
        String reg = registrationNumber == null ? "" : registrationNumber.trim();
        if (reg.isEmpty()) throw new ValidationException("Select a vehicle.");
        Vehicle vehicle = vehicleRepository.findVehicle(reg);
        if (vehicle == null || !vehicle.isActive()) {
            throw new ValidationException("Select an Active vehicle.");            // FR-02, FR-04
        }
        if (purpose == null || purpose.trim().isEmpty()) {
            throw new ValidationException("Purpose is required.");
        }
        FuelRequest request = new FuelRequest(requestRepository.nextRequestNumber(), vehicle, driver,
                quantityLitres, odometerReading, purpose.trim());
        if (!request.hasValidQuantity()) {
            throw new ValidationException("Quantity must be above zero.");        // FR-04
        }
        int lastReading = requestRepository.findLastOdometer(reg);
        if (!request.isOdometerAcceptable(lastReading)) {
            throw new ValidationException("Odometer is lower than the last reading (" + lastReading + " km).");
        }
        if (!requestRepository.save(request)) {
            throw new ValidationException("Request could not be saved.");
        }
        return request;
    }

    /** Last odometer reading saved for a vehicle (0 if none); the form shows it as a hint. */
    public int getLastOdometer(String registrationNumber) {
        return requestRepository.findLastOdometer(registrationNumber);
    }

    /** UC-04: a driver sees only his or her own requests. */
    public List<FuelRequest> getRequestsForDriver(String driverId) throws ValidationException {
        Driver driver = findAllowedDriver(driverId, "View Request Status");
        List<FuelRequest> mine = new ArrayList<>();
        for (FuelRequest r : requestRepository.findAll()) {
            if (r.getDriver().getEmployeeId().equalsIgnoreCase(driver.getEmployeeId())) {
                mine.add(r);
            }
        }
        return mine;
    }

    public List<FuelRequest> getAllRequests() { return requestRepository.findAll(); }

    public List<FuelRequest> getPendingRequests() {
        List<FuelRequest> pending = new ArrayList<>();
        for (FuelRequest r : requestRepository.findAll()) {
            if (r.isPending()) pending.add(r);
        }
        return pending;
    }

    public int countByStatus(String status) {
        int count = 0;
        for (FuelRequest r : requestRepository.findAll()) {
            if (r.getStatus().equals(status)) count++;
        }
        return count;
    }

    private Driver findAllowedDriver(String driverId, String action) throws ValidationException {
        String id = driverId == null ? "" : driverId.trim();
        Driver driver = id.isEmpty() ? null : driverRepository.findDriver(id);
        if (driver == null) throw new ValidationException("Driver not found: " + id);
        if (!driver.isActive() || !driver.canPerform(action)) {
            throw new ValidationException("This driver cannot do \"" + action + "\".");
        }
        return driver;
    }
}
