package model;

/** Stores fuel transactions in an array (Assignment 3: FuelTransactionRepository, data store D3). No delete method (FR-09). */
public class FuelTransactionRepository {
    private FuelTransaction[] transactions = new FuelTransaction[100];
    private int transactionCount = 0;
    private int lastSequenceNumber = 0;

    public boolean saveIssuedTransaction(FuelTransaction transaction) {
        if (transactionCount >= transactions.length) {
            return false;
        }
        transactions[transactionCount] = transaction;
        transactionCount++;
        return true;
    }

    public String nextTransactionId() {
        lastSequenceNumber++;
        return "TXN-" + (5000 + lastSequenceNumber);
    }

    /** Search by vehicle only ("ALL" returns every transaction). */
    public FuelTransaction[] search(String registrationNumber) {
        return search(registrationNumber, "ANY");
    }

    /** Search by vehicle and fuel type (overloaded method; "ANY" accepts every fuel type). */
    public FuelTransaction[] search(String registrationNumber, String fuelType) {
        FuelTransaction[] found = new FuelTransaction[transactionCount];
        int foundCount = 0;
        for (int i = 0; i < transactionCount; i++) {
            boolean vehicleMatch = registrationNumber.equalsIgnoreCase("ALL")
                    || transactions[i].getVehicle().getRegistrationNumber().equalsIgnoreCase(registrationNumber);
            boolean fuelMatch = fuelType.equalsIgnoreCase("ANY")
                    || transactions[i].getFuelType().equalsIgnoreCase(fuelType);
            if (vehicleMatch && fuelMatch) {
                found[foundCount] = transactions[i];
                foundCount++;
            }
        }
        FuelTransaction[] result = new FuelTransaction[foundCount];
        for (int i = 0; i < foundCount; i++) {
            result[i] = found[i];
        }
        return result;
    }

    public int getTransactionCount() { return transactionCount; }
}
