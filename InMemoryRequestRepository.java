package repository;

import java.util.ArrayList;
import java.util.List;
import model.FuelRequest;

/** Keeps fuel requests in memory (data store D2). */
public class InMemoryRequestRepository implements RequestRepository {
    private final List<FuelRequest> requests = new ArrayList<>();
    private int lastSequenceNumber = 0;

    @Override
    public boolean save(FuelRequest request) {
        requests.add(request);
        lastSequenceNumber++;                   // the number is used up only when the request is really saved
        return true;
    }

    @Override
    public FuelRequest findByNumber(String requestNumber) {
        for (FuelRequest r : requests) {
            if (r.getRequestNumber().equalsIgnoreCase(requestNumber)) {
                return r;
            }
        }
        return null;
    }

    @Override
    public List<FuelRequest> findAll() { return new ArrayList<>(requests); }

    /** Assumption A-3: last reading = highest odometer reading saved for that vehicle (0 if none). */
    @Override
    public int findLastOdometer(String registrationNumber) {
        int last = 0;
        for (FuelRequest r : requests) {
            boolean sameVehicle = r.getVehicle().getRegistrationNumber().equalsIgnoreCase(registrationNumber);
            if (sameVehicle && r.getOdometerReading() > last) {
                last = r.getOdometerReading();
            }
        }
        return last;
    }

    @Override
    public String nextRequestNumber() {
        return "REQ-" + (1000 + lastSequenceNumber + 1);
    }
}
