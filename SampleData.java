package main;

import model.Driver;
import model.FuelManager;
import model.TransportOfficer;
import model.Vehicle;
import repository.DriverRepository;
import repository.VehicleRepository;
import service.FuelIssueService;
import service.FuelRequestService;
import service.ValidationException;

/**
 * Preloads a few consistent sample records so the GUI is not empty at start-up.
 * The requests and the issued fuel go through the real services, so every rule is applied.
 */
final class SampleData {
    private SampleData() { }

    static void load(VehicleRepository vehicles, DriverRepository drivers, FuelRequestService requests,
                     FuelIssueService issuing, FuelManager manager) throws ValidationException {
        drivers.saveDriver(new Driver("D-001", "Ahmed Khan", "LIC-1001", "0301-2222222"));
        drivers.saveDriver(new Driver("D-002", "Bilal Shah", "LIC-1002"));

        vehicles.saveVehicle(new Vehicle("LEA-1234", "Bus", "DIESEL", 80.0, "Transport"));
        vehicles.saveVehicle(new Vehicle("ISB-5678", "Van", "PETROL", 50.0, "Administration"));
        vehicles.saveVehicle(new Vehicle("PSH-4321", "Car", "PETROL", 45.0, "Registrar Office"));
        Vehicle old = new Vehicle("KHI-9012", "Pickup", "DIESEL", 60.0, "Maintenance");
        old.markInactive();                                    // an Inactive vehicle (FR-02)
        vehicles.saveVehicle(old);

        // Two requests that were already issued (they give two fuel transactions)
        requests.submitRequest("D-001", "LEA-1234", 30, 15000, "Campus shuttle");
        issuing.issueFuel(manager, "REQ-1001", 30);
        requests.submitRequest("D-002", "ISB-5678", 25, 8200, "Admin errand");
        issuing.issueFuel(manager, "REQ-1002", 25);
        // Two Pending requests; REQ-1004 asks for 70 L on a 50 L tank, so it will fail verification
        requests.submitRequest("D-001", "LEA-1234", 40, 15300, "Faculty trip");
        requests.submitRequest("D-002", "ISB-5678", 70, 8400, "Field visit");
    }
}
