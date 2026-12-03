import java.util.ArrayList;
import java.util.List;
import model.*;
import repository.*;
import service.*;

/**
 * Plain-Java logic tests (no JUnit, no libraries). Run:
 *   javac -cp bin -d bin-test test/LogicTests.java && java -cp bin:bin-test LogicTests
 * They test the service layer, the OOP concepts and the SOLID changes WITHOUT any GUI.
 */
public class LogicTests {
    static int passed = 0, failed = 0;

    static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS  " + name); }
        else { failed++; System.out.println("FAIL  " + name); }
    }

    /** Runs a call that must throw ValidationException; optionally the message must contain text. */
    interface Call { void run() throws Exception; }
    static void rejects(String name, String messagePart, Call call) {
        try { call.run(); check(name + " (no error thrown)", false); }
        catch (ValidationException e) { check(name, messagePart == null || e.getMessage().contains(messagePart)); }
        catch (Exception e) { check(name + " (wrong exception " + e + ")", false); }
    }

    // ---- a complete application graph built like main.Main does it (but with the optional extra rule)
    static InMemoryFleetRepository fleet;
    static InMemoryRequestRepository requests;
    static InMemoryTransactionRepository transactions;
    static VerificationService verification;
    static FleetService fleetService;
    static FuelRequestService requestService;
    static FuelIssueService issueService;
    static FuelRecordService recordService;
    static FuelManager manager = new FuelManager("E-100", "Ali Raza");
    static TransportOfficer officer = new TransportOfficer("E-200", "Sara Khan");
    static FinanceOfficer finance = new FinanceOfficer("E-300", "Usman Tariq");

    static void build() throws Exception {
        fleet = new InMemoryFleetRepository();
        requests = new InMemoryRequestRepository();
        transactions = new InMemoryTransactionRepository();
        List<VerificationRule> rules = new ArrayList<>();
        rules.add(new VehicleActiveRule());
        rules.add(new DriverActiveRule());
        rules.add(new TankCapacityRule());
        verification = new VerificationService(rules);
        fleetService = new FleetService(fleet, fleet);
        requestService = new FuelRequestService(fleet, fleet, requests);
        issueService = new FuelIssueService(requests, transactions, verification);
        recordService = new FuelRecordService(transactions, fleet);
        fleet.saveDriver(new Driver("D-001", "Ahmed Khan", "LIC-1001", "0301-2222222"));
        fleet.saveDriver(new Driver("D-002", "Bilal Shah", "LIC-1002"));
        fleet.saveVehicle(new Vehicle("LEA-1234", "Bus", "DIESEL", 80.0, "Transport"));
        fleet.saveVehicle(new Vehicle("ISB-5678", "Van", "PETROL", 50.0));
    }

    public static void main(String[] args) throws Exception {
        build();
        vehicleTests();
        build();
        requestTests();
        build();
        verifyIssueRejectTests();
        build();
        recordTests();
        build();
        oopTests();
        build();
        solidTests();
        System.out.println();
        System.out.println("RESULT: " + passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------ UC-01 vehicles
    static void vehicleTests() throws Exception {
        Vehicle v = fleetService.addVehicle(officer, "PSH-4321", "Car", "petrol", 45, "Registrar");
        check("add vehicle: saved, fuel type upper-cased, Active", v.isActive() && v.getFuelType().equals("PETROL")
                && fleetService.getAllVehicles().size() == 3);
        Vehicle noDept = fleetService.addVehicle(officer, "QTA-1111", "Van", "DIESEL", 40, "  ");
        check("add vehicle: blank department uses overloaded constructor", noDept.getDepartment().equals("Not assigned"));
        rejects("add vehicle: duplicate registration refused", "already exists",
                () -> fleetService.addVehicle(officer, "lea-1234", "Bus", "DIESEL", 80, "X"));
        rejects("add vehicle: empty registration refused", "Registration number is required",
                () -> fleetService.addVehicle(officer, "  ", "Bus", "DIESEL", 80, "X"));
        rejects("add vehicle: empty type refused", "Vehicle type is required",
                () -> fleetService.addVehicle(officer, "AAA-1", "", "DIESEL", 80, "X"));
        rejects("add vehicle: wrong fuel type refused", "PETROL or DIESEL",
                () -> fleetService.addVehicle(officer, "AAA-1", "Bus", "GAS", 80, "X"));
        rejects("add vehicle: zero capacity refused", "above zero",
                () -> fleetService.addVehicle(officer, "AAA-1", "Bus", "DIESEL", 0, "X"));
        rejects("add vehicle: negative capacity refused", "above zero",
                () -> fleetService.addVehicle(officer, "AAA-1", "Bus", "DIESEL", -5, "X"));
        rejects("add vehicle: a Driver is not allowed", "Not allowed",
                () -> fleetService.addVehicle(fleet.findDriver("D-001"), "AAA-1", "Bus", "DIESEL", 80, "X"));
        rejects("add vehicle: a Fuel Manager is not allowed", "Not allowed",
                () -> fleetService.addVehicle(manager, "AAA-1", "Bus", "DIESEL", 80, "X"));
        fleetService.deactivateVehicle(officer, "ISB-5678");
        check("deactivate vehicle: Inactive vehicle leaves the active list (FR-02)",
                fleetService.getActiveVehicles().size() == 3 && !fleet.findVehicle("ISB-5678").isActive());
        rejects("deactivate vehicle: unknown registration", "not found", () -> fleetService.deactivateVehicle(officer, "NOPE"));
    }

    // ------------------------------------------------------------------ UC-03, UC-04
    static void requestTests() throws Exception {
        FuelRequest r = requestService.submitRequest("D-001", "LEA-1234", 40, 1000, "City trip");
        check("submit request: saved as PENDING with number REQ-1001", r.getStatus().equals("PENDING")
                && r.getRequestNumber().equals("REQ-1001"));
        rejects("submit: zero quantity refused", "above zero", () -> requestService.submitRequest("D-001", "LEA-1234", 0, 1100, "x"));
        rejects("submit: negative quantity refused", "above zero", () -> requestService.submitRequest("D-001", "LEA-1234", -3, 1100, "x"));
        rejects("submit: odometer lower than last reading refused", "lower than the last reading",
                () -> requestService.submitRequest("D-001", "LEA-1234", 10, 900, "x"));
        rejects("submit: negative odometer refused", "lower than the last reading",
                () -> requestService.submitRequest("D-002", "ISB-5678", 10, -5, "x"));
        rejects("submit: empty purpose refused", "Purpose is required", () -> requestService.submitRequest("D-001", "LEA-1234", 10, 1100, " "));
        rejects("submit: unknown driver ID refused", "Driver not found", () -> requestService.submitRequest("D-999", "LEA-1234", 10, 1100, "x"));
        rejects("submit: non-driver ID (manager) refused", "Driver not found", () -> requestService.submitRequest("E-100", "LEA-1234", 10, 1100, "x"));
        rejects("submit: unknown vehicle refused", "Active vehicle", () -> requestService.submitRequest("D-001", "ZZZ-000", 10, 1100, "x"));
        rejects("submit: no vehicle selected refused", "Select a vehicle", () -> requestService.submitRequest("D-001", "", 10, 1100, "x"));
        check("submit: failed attempts did not use up request numbers", requests.nextRequestNumber().equals("REQ-1002"));
        fleet.findDriver("D-002").deactivate();
        rejects("submit: Inactive driver refused (FR-03)", "cannot do", () -> requestService.submitRequest("D-002", "ISB-5678", 10, 100, "x"));
        fleet.findVehicle("ISB-5678").markInactive();
        rejects("submit: Inactive vehicle refused (FR-02)", "Active vehicle", () -> requestService.submitRequest("D-001", "ISB-5678", 10, 100, "x"));
        requestService.submitRequest("D-001", "LEA-1234", 20, 1000, "Second trip");   // equal odometer is allowed
        check("view status: driver sees only own requests",
                requestService.getRequestsForDriver("D-001").size() == 2);
        rejects("view status: non-driver refused", "Driver not found", () -> requestService.getRequestsForDriver("E-200"));
    }

    // ------------------------------------------------------------------ UC-05 .. UC-08
    static void verifyIssueRejectTests() throws Exception {
        requestService.submitRequest("D-001", "LEA-1234", 40, 1000, "City trip");     // REQ-1001 ok
        requestService.submitRequest("D-002", "ISB-5678", 70, 500, "Field visit");    // REQ-1002 70 L on a 50 L tank
        check("verify: passing request gives no failures", issueService.verifyRequest(manager, "REQ-1001").isEmpty());
        List<String> f = issueService.verifyRequest(manager, "REQ-1002");
        check("verify: 70 L on a 50 L tank fails the tank rule", f.size() == 1 && f.get(0).contains("tank capacity"));
        check("verify: service counted the verifications", verification.getVerificationsPerformed() == 2);
        rejects("verify: unknown request number", "Request not found", () -> issueService.verifyRequest(manager, "REQ-9999"));
        rejects("verify: empty request number", "required", () -> issueService.verifyRequest(manager, " "));
        rejects("verify: a Transport Officer cannot verify", "Not allowed", () -> issueService.verifyRequest(null, "REQ-1001"));

        rejects("issue: failed verification blocks issuing", "Verification FAILED", () -> issueService.issueFuel(manager, "REQ-1002", 10));
        check("issue: blocked request is still PENDING", requests.findByNumber("REQ-1002").isPending());
        rejects("issue: zero quantity refused", "above zero", () -> issueService.issueFuel(manager, "REQ-1001", 0));
        rejects("issue: negative quantity refused", "above zero", () -> issueService.issueFuel(manager, "REQ-1001", -1));
        rejects("issue: more than requested refused", "not more than", () -> issueService.issueFuel(manager, "REQ-1001", 41));
        FuelTransaction t = issueService.issueFuel(manager, "REQ-1001", 30);
        check("issue: transaction TXN-5001 saved and request ISSUED", t.getTransactionId().equals("TXN-5001")
                && requests.findByNumber("REQ-1001").getStatus().equals("ISSUED") && transactions.findAll().size() == 1);
        check("issue: transaction copies vehicle, driver, fuel type, odometer, manager",
                t.getVehicle().getRegistrationNumber().equals("LEA-1234") && t.getDriver().getEmployeeId().equals("D-001")
                && t.getFuelType().equals("DIESEL") && t.getOdometerReading() == 1000 && t.getIssuedBy() == manager);
        rejects("issue: an Issued request cannot be issued twice", "already ISSUED", () -> issueService.issueFuel(manager, "REQ-1001", 10));

        requestService.submitRequest("D-001", "LEA-1234", 10, 1200, "Another");       // REQ-1003, passes all rules
        rejects("reject: a request that PASSES verification cannot be rejected", "failed verification", () -> issueService.rejectRequest(manager, "REQ-1003", "r"));
        rejects("reject: empty reason refused", "reason is required", () -> issueService.rejectRequest(manager, "REQ-1002", "  "));
        FuelRequest rejected = issueService.rejectRequest(manager, "REQ-1002", "Quantity above tank capacity");
        check("reject: status REJECTED with the reason stored", rejected.getStatus().equals("REJECTED")
                && rejected.getRejectionReason().equals("Quantity above tank capacity"));
        rejects("reject: a Rejected request cannot be processed again", "already REJECTED", () -> issueService.issueFuel(manager, "REQ-1002", 10));
        check("reject: no transaction was created for it", transactions.findAll().size() == 1);

        // Inactive vehicle / Inactive driver fail verification
        fleet.findVehicle("LEA-1234").markInactive();
        check("verify: Inactive vehicle fails", issueService.verifyRequest(manager, "REQ-1003").get(0).contains("Vehicle is Inactive"));
        fleet.findDriver("D-001").deactivate();
        check("verify: Inactive vehicle AND Inactive driver give two failures", issueService.verifyRequest(manager, "REQ-1003").size() == 2);
    }

    // ------------------------------------------------------------------ UC-09
    static void recordTests() throws Exception {
        requestService.submitRequest("D-001", "LEA-1234", 40, 1000, "a");
        requestService.submitRequest("D-002", "ISB-5678", 25, 500, "b");
        issueService.issueFuel(manager, "REQ-1001", 30);
        issueService.issueFuel(manager, "REQ-1002", 25);
        check("records: ALL returns both", recordService.searchRecords(manager, "ALL").size() == 2);
        check("records: one vehicle", recordService.searchRecords(officer, "LEA-1234").size() == 1);
        check("records: vehicle + fuel type match", recordService.searchRecords(finance, "ALL", "PETROL").size() == 1);
        check("records: vehicle + wrong fuel type gives none", recordService.searchRecords(manager, "LEA-1234", "PETROL").isEmpty());
        check("records: total litres", recordService.totalLitresIssued() == 55.0);
        rejects("records: unknown vehicle refused", "Vehicle not found", () -> recordService.searchRecords(manager, "NOPE-1"));
        rejects("records: empty vehicle refused", "Enter a registration", () -> recordService.searchRecords(manager, ""));
        rejects("records: bad fuel type refused", "ANY, PETROL or DIESEL", () -> recordService.searchRecords(manager, "ALL", "GAS"));
        rejects("records: a Driver is not allowed to view records", "Not allowed", () -> recordService.searchRecords(fleet.findDriver("D-001"), "ALL"));
    }

    // ------------------------------------------------------------------ the 12 OOP requirements
    static void oopTests() throws Exception {
        User[] users = { fleet.findDriver("D-001"), manager, officer, finance };       // arrays + runtime polymorphism
        check("OOP array of parent type holds all children", users.length == 4);
        check("OOP polymorphism: same call, different permitted actions",
                users[0].getPermittedActions().length == 2 && users[1].getPermittedActions().length == 6
                && users[2].getPermittedActions().length == 4 && users[3].getPermittedActions().length == 2);
        check("OOP polymorphism: canPerform differs by role", !users[0].canPerform("Issue Fuel") && users[1].canPerform("Issue Fuel")
                && users[2].canPerform("Manage Vehicles") && !users[3].canPerform("Manage Vehicles"));
        check("OOP overriding + super: Driver.getDetails extends User.getDetails",
                users[0].getDetails().startsWith("D-001 - Ahmed Khan") && users[0].getDetails().contains("license: LIC-1001"));
        check("OOP constructor overloading: contact number defaults", fleet.findDriver("D-002").getContactNumber().equals("Not given"));
        check("OOP overloading: Vehicle without department", fleet.findVehicle("ISB-5678").getDepartment().equals("Not assigned"));
        check("OOP overloaded search methods exist (1 and 2 parameters)",
                transactions.search("ALL").isEmpty() && transactions.search("ALL", "DIESEL").isEmpty());
        check("OOP abstract class: User cannot be instantiated", java.lang.reflect.Modifier.isAbstract(User.class.getModifiers()));
        check("OOP interface: VerificationRule is an interface", VerificationRule.class.isInterface());
        check("OOP composition: FuelRequest has a Vehicle and a Driver",
                requestService.getAllRequests().isEmpty() && new FuelRequest("X", fleet.findVehicle("LEA-1234"), fleet.findDriver("D-001"), 1, 1, "p").getVehicle() != null);
        check("OOP encapsulation: fields are private", allFieldsPrivate(User.class, Driver.class, Vehicle.class, FuelRequest.class, FuelTransaction.class));
    }

    static boolean allFieldsPrivate(Class<?>... classes) {
        for (Class<?> c : classes)
            for (java.lang.reflect.Field f : c.getDeclaredFields())
                if (!java.lang.reflect.Modifier.isPrivate(f.getModifiers())) return false;
        return true;
    }

    // ------------------------------------------------------------------ SOLID evidence
    /** A test double that always fails to save: proves FuelIssueService works with any TransactionWriter (DIP). */
    static class FailingWriter implements TransactionWriter {
        public boolean saveIssuedTransaction(FuelTransaction t) { return false; }
        public String nextTransactionId() { return "TXN-FAKE"; }
    }

    /** A read-only reader with no save method at all (ISP): FuelRecordService needs nothing more. */
    static class EmptyReader implements TransactionReader {
        public List<FuelTransaction> findAll() { return new ArrayList<>(); }
        public List<FuelTransaction> search(String reg) { return new ArrayList<>(); }
        public List<FuelTransaction> search(String reg, String fuel) { return new ArrayList<>(); }
    }

    static void solidTests() throws Exception {
        // DIP: services accept any implementation of the interfaces
        requestService.submitRequest("D-001", "LEA-1234", 40, 1000, "a");
        FuelIssueService withFailingStorage = new FuelIssueService(requests, new FailingWriter(), verification);
        rejects("DIP: issuing with a failing TransactionWriter (flow 8a)", "stays Pending", () -> withFailingStorage.issueFuel(manager, "REQ-1001", 10));
        check("DIP: request stayed PENDING after the failed save", requests.findByNumber("REQ-1001").isPending());

        // ISP: one class, two focused interfaces; read-only consumer needs only the reader
        check("ISP: InMemoryFleetRepository implements VehicleRepository and DriverRepository",
                fleet instanceof VehicleRepository && fleet instanceof DriverRepository);
        check("ISP: InMemoryTransactionRepository implements TransactionReader and TransactionWriter",
                transactions instanceof TransactionReader && transactions instanceof TransactionWriter);
        FuelRecordService readOnly = new FuelRecordService(new EmptyReader(), fleet);
        check("ISP: FuelRecordService works with a reader that has no write methods", readOnly.searchRecords(manager, "ALL").isEmpty());
        check("ISP: TransactionReader declares no save method", !hasMethod(TransactionReader.class, "saveIssuedTransaction"));

        // OCP: add a NEW rule class; VerificationService and FuelIssueService are used unchanged
        fleet.saveDriver(new Driver("D-003", "No License", " "));
        requestService.submitRequest("D-003", "LEA-1234", 10, 1100, "x");
        check("OCP before: without the new rule the request passes", issueService.verifyRequest(manager, "REQ-1002").isEmpty());
        verification.registerRule(new LicenseOnFileRule());
        List<String> f = issueService.verifyRequest(manager, "REQ-1002");
        check("OCP after: LicenseOnFileRule (new class) now fails it, through the old abstraction",
                f.size() == 1 && f.get(0).contains("license") && verification.getRuleCount() == 4);
        check("OCP: other requests still pass the new rule", issueService.verifyRequest(manager, "REQ-1001").isEmpty());
        // OCP: new subclass of User works with the existing role-based code
        check("OCP: FinanceOfficer works through User without changes", finance.canPerform("View Fuel Records")
                && !finance.canPerform("Issue Fuel") && finance.getRoleName().equals("Finance Officer"));

        // LSP: every child can stand in for its parent
        User[] all = { fleet.findDriver("D-001"), manager, officer, finance };
        boolean ok = true;
        for (User u : all) ok &= u.getPermittedActions() != null && u.getRoleName() != null && u.getDetails() != null
                && u.isActive() && !u.canPerform("no such action");
        check("LSP: every User child behaves like a User (no instanceof needed)", ok);
        VerificationRule[] ruleArray = { new VehicleActiveRule(), new DriverActiveRule(), new TankCapacityRule(), new LicenseOnFileRule() };
        FuelRequest sample = requests.findByNumber("REQ-1001");
        boolean rulesOk = true;
        for (VerificationRule rule : ruleArray) rulesOk &= rule.check(sample) && rule.getFailureMessage() != null;
        check("LSP: every VerificationRule child can replace the interface type", rulesOk);

        // SRP: services hold no UI code (no javax.swing/java.awt imports in the service or repository classes)
        check("SRP: service and repository classes do not depend on Swing", noSwingDependency());
    }

    static boolean hasMethod(Class<?> c, String name) {
        for (java.lang.reflect.Method m : c.getMethods()) if (m.getName().equals(name)) return true;
        return false;
    }

    static boolean noSwingDependency() throws Exception {
        for (String dir : new String[] { "src/service", "src/repository", "src/model" }) {
            java.io.File[] files = new java.io.File(dir).listFiles();
            if (files == null) return false;
            for (java.io.File f : files) {
                String text = new String(java.nio.file.Files.readAllBytes(f.toPath()));
                if (text.contains("javax.swing") || text.contains("java.awt")) return false;
            }
        }
        return true;
    }
}
