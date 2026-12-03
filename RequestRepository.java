package repository;

import java.util.List;
import model.FuelRequest;

/** Storage contract for fuel requests (data store D2). */
public interface RequestRepository {
    boolean save(FuelRequest request);
    FuelRequest findByNumber(String requestNumber);
    List<FuelRequest> findAll();
    int findLastOdometer(String registrationNumber);
    String nextRequestNumber();                    // the number the next saved request will get
}
