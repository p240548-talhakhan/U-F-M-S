package repository;

import java.util.List;
import model.FuelTransaction;

/**
 * Read-only view of the fuel transactions (ISP). Code that only views or searches records
 * (FuelRecordService) depends on this interface and cannot save anything (FR-09).
 */
public interface TransactionReader {
    List<FuelTransaction> findAll();
    List<FuelTransaction> search(String registrationNumber);                   // "ALL" = every vehicle
    List<FuelTransaction> search(String registrationNumber, String fuelType);  // overloaded; "ANY" = every fuel type
}
