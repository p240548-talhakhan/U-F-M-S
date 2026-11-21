package model;

/** Stores fuel requests in an array (Assignment 3: FuelRequestRepository, data store D2). */
public class FuelRequestRepository {
    private FuelRequest[] requests = new FuelRequest[100];
    private int requestCount = 0;
    private int lastSequenceNumber = 0;

    public boolean save(FuelRequest request) {
        if (requestCount >= requests.length) {
            return false;
        }
        requests[requestCount] = request;
        requestCount++;
        return true;
    }

    public FuelRequest findByNumber(String requestNumber) {
        for (int i = 0; i < requestCount; i++) {
            if (requests[i].getRequestNumber().equalsIgnoreCase(requestNumber)) {
                return requests[i];
            }
        }
        return null;
    }

    /** Assumption A-3: last reading = highest odometer reading saved for that vehicle (0 if none). */
    public int findLastOdometer(String registrationNumber) {
        int last = 0;
        for (int i = 0; i < requestCount; i++) {
            boolean sameVehicle = requests[i].getVehicle().getRegistrationNumber().equalsIgnoreCase(registrationNumber);
            if (sameVehicle && requests[i].getOdometerReading() > last) {
                last = requests[i].getOdometerReading();
            }
        }
        return last;
    }

    public String nextRequestNumber() {
        lastSequenceNumber++;
        return "REQ-" + (1000 + lastSequenceNumber);
    }

    public FuelRequest[] getRequests() { return requests; }
    public int getRequestCount() { return requestCount; }
}
