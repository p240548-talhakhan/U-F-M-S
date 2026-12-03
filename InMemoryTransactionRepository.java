package repository;

import java.util.ArrayList;
import java.util.List;
import model.FuelTransaction;

/**
 * Keeps fuel transactions in memory (data store D3). No delete method (FR-09).
 * ISP: implements the two focused interfaces TransactionReader and TransactionWriter.
 */
public class InMemoryTransactionRepository implements TransactionReader, TransactionWriter {
    private final List<FuelTransaction> transactions = new ArrayList<>();
    private int lastSequenceNumber = 0;

    @Override
    public boolean saveIssuedTransaction(FuelTransaction transaction) {
        transactions.add(transaction);
        lastSequenceNumber++;
        return true;
    }

    @Override
    public String nextTransactionId() {
        return "TXN-" + (5000 + lastSequenceNumber + 1);
    }

    @Override
    public List<FuelTransaction> findAll() { return new ArrayList<>(transactions); }

    /** Search by vehicle only ("ALL" returns every transaction). */
    @Override
    public List<FuelTransaction> search(String registrationNumber) {
        return search(registrationNumber, "ANY");
    }

    /** Search by vehicle and fuel type (overloaded method; "ANY" accepts every fuel type). */
    @Override
    public List<FuelTransaction> search(String registrationNumber, String fuelType) {
        List<FuelTransaction> found = new ArrayList<>();
        for (FuelTransaction t : transactions) {
            boolean vehicleMatch = registrationNumber.equalsIgnoreCase("ALL")
                    || t.getVehicle().getRegistrationNumber().equalsIgnoreCase(registrationNumber);
            boolean fuelMatch = fuelType.equalsIgnoreCase("ANY")
                    || t.getFuelType().equalsIgnoreCase(fuelType);
            if (vehicleMatch && fuelMatch) {
                found.add(t);
            }
        }
        return found;
    }
}
