package service;

import java.util.List;
import model.FuelTransaction;
import model.User;
import repository.TransactionReader;
import repository.VehicleRepository;

/**
 * View Fuel Records (UC-09, FR-10).
 * ISP: depends only on the read-only TransactionReader, so it cannot save or change a transaction.
 */
public class FuelRecordService {
    private final TransactionReader transactionReader;
    private final VehicleRepository vehicleRepository;

    public FuelRecordService(TransactionReader transactionReader, VehicleRepository vehicleRepository) {
        this.transactionReader = transactionReader;
        this.vehicleRepository = vehicleRepository;
    }

    /** Search by vehicle only ("ALL" = every vehicle). Overloaded: see the two-parameter version. */
    public List<FuelTransaction> searchRecords(User actor, String registrationNumber) throws ValidationException {
        String reg = checkSearch(actor, registrationNumber);
        return transactionReader.search(reg);
    }

    /** Search by vehicle and fuel type ("ANY" = every fuel type). */
    public List<FuelTransaction> searchRecords(User actor, String registrationNumber, String fuelType)
            throws ValidationException {
        String reg = checkSearch(actor, registrationNumber);
        String fuel = fuelType == null ? "" : fuelType.trim().toUpperCase();
        if (!fuel.equals("ANY") && !fuel.equals("PETROL") && !fuel.equals("DIESEL")) {
            throw new ValidationException("Fuel type must be ANY, PETROL or DIESEL.");
        }
        return transactionReader.search(reg, fuel);
    }

    public double totalLitres(List<FuelTransaction> transactions) {
        double total = 0;
        for (FuelTransaction t : transactions) {
            total += t.getQuantityIssuedLitres();
        }
        return total;
    }

    public int countTransactions() { return transactionReader.findAll().size(); }

    public double totalLitresIssued() { return totalLitres(transactionReader.findAll()); }

    private String checkSearch(User actor, String registrationNumber) throws ValidationException {
        if (actor == null || !actor.canPerform("View Fuel Records")) {
            throw new ValidationException("Not allowed: \"View Fuel Records\" is not in this user's permissions.");
        }
        String reg = registrationNumber == null ? "" : registrationNumber.trim();
        if (reg.isEmpty()) throw new ValidationException("Enter a registration number or ALL.");
        if (!reg.equalsIgnoreCase("ALL") && vehicleRepository.findVehicle(reg) == null) {
            throw new ValidationException("Vehicle not found: " + reg);
        }
        return reg;
    }
}
