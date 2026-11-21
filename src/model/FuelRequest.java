package model;

/** A driver's request for fuel for one vehicle (Assignment 3: FuelRequest). */
public class FuelRequest {
    private String requestNumber;
    private Vehicle vehicle;
    private Driver driver;
    private double requestedQuantityLitres;
    private int odometerReading;
    private String purpose;
    private String status;              // "PENDING", "ISSUED" or "REJECTED"
    private String rejectionReason;

    public FuelRequest(String requestNumber, Vehicle vehicle, Driver driver,
                       double requestedQuantityLitres, int odometerReading, String purpose) {
        this.requestNumber = requestNumber;
        this.vehicle = vehicle;
        this.driver = driver;
        this.requestedQuantityLitres = requestedQuantityLitres;
        this.odometerReading = odometerReading;
        this.purpose = purpose;
        this.status = "PENDING";        // FR-04: valid requests start as Pending
        this.rejectionReason = "";
    }

    public String getRequestNumber() { return requestNumber; }
    public Vehicle getVehicle() { return vehicle; }
    public Driver getDriver() { return driver; }
    public double getRequestedQuantityLitres() { return requestedQuantityLitres; }
    public void setRequestedQuantityLitres(double requestedQuantityLitres) { this.requestedQuantityLitres = requestedQuantityLitres; }
    public int getOdometerReading() { return odometerReading; }
    public void setOdometerReading(int odometerReading) { this.odometerReading = odometerReading; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public String getStatus() { return status; }
    public String getRejectionReason() { return rejectionReason; }

    public boolean hasValidQuantity() {
        return requestedQuantityLitres > 0;
    }

    public boolean isOdometerAcceptable(int lastReading) {
        return odometerReading >= lastReading;
    }

    public boolean isPending() {
        return status.equals("PENDING");
    }

    public void markIssued() {
        status = "ISSUED";
    }

    public void markRejected(String reason) {
        status = "REJECTED";
        rejectionReason = reason;
    }

    public String getDetails() {
        return requestNumber + " | " + vehicle.getRegistrationNumber() + " | " + driver.getFullName()
                + " | " + requestedQuantityLitres + " L | odometer " + odometerReading
                + " | " + purpose + " | " + status;
    }
}
