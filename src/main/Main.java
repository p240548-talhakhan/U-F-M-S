package main;

import java.util.Scanner;
import model.*;

/** Console menu for the University Fuel Management System (UFMS). */
public class Main {
    static Scanner input = new Scanner(System.in);
    static FleetRepository fleet = new FleetRepository();
    static FuelRequestRepository requestRepo = new FuelRequestRepository();
    static FuelTransactionRepository transactionRepo = new FuelTransactionRepository();
    static VerificationService verificationService = new VerificationService();
    static FuelManager manager = new FuelManager("E-100", "Ali Raza", "0300-1111111");
    static TransportOfficer officer = new TransportOfficer("E-200", "Sara Khan");

    public static void main(String[] args) {
        // Sample data so that the demo can start immediately
        fleet.saveDriver(new Driver("D-001", "Ahmed Khan", "LIC-1001", "0301-2222222"));
        fleet.saveDriver(new Driver("D-002", "Bilal Shah", "LIC-1002"));
        fleet.saveVehicle(new Vehicle("LEA-1234", "Bus", "DIESEL", 80.0, "Transport"));
        fleet.saveVehicle(new Vehicle("ISB-5678", "Van", "PETROL", 50.0));

        // Array of parent type holding child objects (runtime polymorphism)
        User[] users = { fleet.findDriver("D-001"), fleet.findDriver("D-002"), manager, officer };

        int choice;
        do {
            System.out.println();
            System.out.println("===== University Fuel Management System =====");
            System.out.println("1. Add vehicle            (UC-01 Manage Vehicles)");
            System.out.println("2. Submit fuel request    (UC-03)");
            System.out.println("3. View my requests       (UC-04)");
            System.out.println("4. Issue fuel             (UC-05, with UC-06, UC-07, UC-08)");
            System.out.println("5. View fuel records      (UC-09)");
            System.out.println("6. Show user permissions  (polymorphism demo)");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");
            choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1:
                    addVehicle();
                    break;
                case 2:
                    submitFuelRequest();
                    break;
                case 3:
                    viewMyRequests();
                    break;
                case 4:
                    issueFuel();
                    break;
                case 5:
                    viewFuelRecords();
                    break;
                case 6:
                    showPermissions(users);
                    break;
                case 0:
                    System.out.println("Goodbye.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 0);
    }

    // UC-01 Manage Vehicles (add part)
    static void addVehicle() {
        if (!officer.canPerform("Manage Vehicles")) {
            System.out.println("Not allowed.");
            return;
        }
        System.out.print("Registration number: ");
        String reg = input.nextLine();
        System.out.print("Vehicle type: ");
        String type = input.nextLine();
        System.out.print("Fuel type (PETROL or DIESEL): ");
        String fuel = input.nextLine().toUpperCase();
        System.out.print("Tank capacity in litres: ");
        double capacity = input.nextDouble();
        input.nextLine();
        System.out.print("Department: ");
        String department = input.nextLine();

        boolean fuelOk = fuel.equals("PETROL") || fuel.equals("DIESEL");
        if (!fuelOk || capacity <= 0) {
            System.out.println("Error: fuel type must be PETROL or DIESEL and capacity must be above zero.");
            return;
        }
        Vehicle vehicle = new Vehicle(reg, type, fuel, capacity, department);
        if (fleet.saveVehicle(vehicle)) {
            System.out.println("Vehicle added: " + vehicle.getDetails());
        } else {
            System.out.println("Error: registration number already exists.");
        }
    }

    // UC-03 Submit Fuel Request
    static void submitFuelRequest() {
        System.out.print("Enter your employee ID: ");
        Driver driver = fleet.findDriver(input.nextLine());
        if (driver == null) {
            System.out.println("Error: driver not found.");
            return;
        }
        if (!driver.isActive() || !driver.canPerform("Submit Fuel Request")) {
            System.out.println("Error: this driver cannot submit a fuel request.");
            return;
        }

        // Pass the vehicle array to a method (flow 3a: no Active vehicle)
        int activeVehicles = fleet.countActiveVehicles(fleet.getVehicles(), fleet.getVehicleCount());
        if (activeVehicles == 0) {
            System.out.println("No Active vehicle is available. Contact the Transport Officer.");
            return;
        }
        System.out.println("Active vehicles (" + activeVehicles + "):");
        for (int i = 0; i < fleet.getVehicleCount(); i++) {
            Vehicle v = fleet.getVehicles()[i];
            if (v.isActive()) {
                System.out.println("  " + v.getDetails());
            }
        }
        System.out.print("Registration number of the vehicle: ");
        String reg = input.nextLine();
        Vehicle vehicle = fleet.findVehicle(reg);
        if (vehicle == null || !vehicle.isActive()) {
            System.out.println("Error: select an Active vehicle.");
            return;
        }
        System.out.print("Requested quantity in litres: ");
        double quantity = input.nextDouble();
        System.out.print("Current odometer reading (km): ");
        int odometer = input.nextInt();
        input.nextLine();
        System.out.print("Purpose: ");
        String purpose = input.nextLine();

        if (purpose.equals("")) {
            System.out.println("Error: purpose is required.");
            return;
        }
        FuelRequest request = new FuelRequest(requestRepo.nextRequestNumber(), vehicle, driver,
                quantity, odometer, purpose);
        if (!request.hasValidQuantity()) {
            System.out.println("Error: quantity must be above zero.");
            return;
        }
        int lastReading = requestRepo.findLastOdometer(reg);
        if (!request.isOdometerAcceptable(lastReading)) {
            System.out.println("Error: odometer is lower than the last reading (" + lastReading + " km).");
            return;
        }
        if (requestRepo.save(request)) {
            System.out.println("Request saved. Request number: " + request.getRequestNumber()
                    + " (status " + request.getStatus() + ")");
        } else {
            System.out.println("Error: request could not be saved.");
        }
    }

    // UC-04 View Request Status
    static void viewMyRequests() {
        System.out.print("Enter your employee ID: ");
        Driver driver = fleet.findDriver(input.nextLine());
        if (driver == null || !driver.canPerform("View Request Status")) {
            System.out.println("Error: driver not found or not allowed.");
            return;
        }
        int found = 0;
        for (int i = 0; i < requestRepo.getRequestCount(); i++) {
            FuelRequest r = requestRepo.getRequests()[i];
            if (r.getDriver().getEmployeeId().equals(driver.getEmployeeId())) {
                String line = r.getDetails();
                if (r.getStatus().equals("REJECTED")) {
                    line = line + " | reason: " + r.getRejectionReason();
                }
                System.out.println(line);
                found++;
            }
        }
        System.out.println(found + " request(s) found.");
    }

    // UC-05 Issue Fuel (includes UC-06 Verify, UC-08 Record; extended by UC-07 Reject)
    static void issueFuel() {
        if (!manager.canPerform("Issue Fuel")) {
            System.out.println("Not allowed.");
            return;
        }
        int pending = 0;
        System.out.println("Pending requests:");
        for (int i = 0; i < requestRepo.getRequestCount(); i++) {
            FuelRequest r = requestRepo.getRequests()[i];
            if (r.isPending()) {
                System.out.println("  " + r.getDetails());
                pending++;
            }
        }
        if (pending == 0) {
            System.out.println("No Pending requests.");
            return;
        }
        System.out.print("Enter request number: ");
        FuelRequest request = requestRepo.findByNumber(input.nextLine());
        if (request == null || !request.isPending()) {
            System.out.println("Error: request not found or not Pending.");
            return;
        }

        // UC-06 Verify Fuel Request
        String failures = verificationService.verifyRequest(request);
        if (!failures.equals("")) {
            System.out.println("Verification FAILED:");
            System.out.print(failures);
            // UC-07 Reject Fuel Request
            System.out.print("Enter rejection reason: ");
            String reason = input.nextLine();
            if (reason.equals("")) {
                System.out.println("A reason is required. Request stays Pending.");
                return;
            }
            request.markRejected(reason);
            System.out.println("Request " + request.getRequestNumber() + " Rejected. No fuel issued.");
            return;
        }
        System.out.println("Verification PASSED (" + verificationService.getRuleCount() + " rules checked).");

        System.out.print("Quantity issued in litres (requested "
                + request.getRequestedQuantityLitres() + "): ");
        double issued = input.nextDouble();
        input.nextLine();
        if (!(issued > 0 && issued <= request.getRequestedQuantityLitres())) {
            System.out.println("Error: quantity must be above zero and not more than the requested quantity.");
            return;
        }

        // UC-08 Record Fuel Transaction
        FuelTransaction transaction = new FuelTransaction(transactionRepo.nextTransactionId(),
                request, issued, manager);
        if (transactionRepo.saveIssuedTransaction(transaction)) {
            request.markIssued();
            int percent = (int) (issued / request.getVehicle().getTankCapacityLitres() * 100);  // type casting
            System.out.println("Fuel issued. Transaction ID: " + transaction.getTransactionId()
                    + " (" + percent + "% of the tank capacity)");
        } else {
            System.out.println("Error: transaction not saved. Request stays Pending.");
        }
    }

    // UC-09 View Fuel Records
    static void viewFuelRecords() {
        if (!manager.canPerform("View Fuel Records")) {
            System.out.println("Not allowed.");
            return;
        }
        System.out.print("Vehicle registration number (or ALL): ");
        String reg = input.nextLine();
        System.out.print("Fuel type (PETROL, DIESEL or ANY): ");
        String fuel = input.nextLine();

        FuelTransaction[] result;
        if (fuel.equalsIgnoreCase("ANY")) {
            result = transactionRepo.search(reg);          // overloaded method, 1 parameter
        } else {
            result = transactionRepo.search(reg, fuel);    // overloaded method, 2 parameters
        }
        double totalLitres = 0;
        for (int i = 0; i < result.length; i++) {
            System.out.println(result[i].getDetails());
            totalLitres = totalLitres + result[i].getQuantityIssuedLitres();
        }
        System.out.println(result.length + " record(s), total " + totalLitres + " litres.");
    }

    // Runtime polymorphism: same call, different behaviour for each object
    static void showPermissions(User[] users) {
        for (int i = 0; i < users.length; i++) {
            System.out.println(users[i].getDetails());
            String[] actions = users[i].getPermittedActions();
            for (int j = 0; j < actions.length; j++) {
                System.out.println("    - " + actions[j]);
            }
        }
    }
}
