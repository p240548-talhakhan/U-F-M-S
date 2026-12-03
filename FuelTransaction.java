package model;

/**
 * The permanent record of fuel that was issued (Assignment 3: FuelTransaction).
 * It has no set methods and no delete method, so a saved record cannot be changed (FR-09).
 */
public class FuelTransaction {
    private String transactionId;
    private FuelRequest request;
    private Vehicle vehicle;
    private Driver driver;
    private FuelManager issuedBy;
    private String fuelType;
    private double quantityIssuedLitres;
    private int odometerReading;

    public FuelTransaction(String transactionId, FuelRequest request,
                           double quantityIssuedLitres, FuelManager issuedBy) {
        this.transactionId = transactionId;
        this.request = request;
        this.vehicle = request.getVehicle();
        this.driver = request.getDriver();
        this.fuelType = request.getVehicle().getFuelType();
        this.odometerReading = request.getOdometerReading();
        this.quantityIssuedLitres = quantityIssuedLitres;
        this.issuedBy = issuedBy;
    }

    public String getTransactionId() { return transactionId; }
    public FuelRequest getRequest() { return request; }
    public Vehicle getVehicle() { return vehicle; }
    public Driver getDriver() { return driver; }
    public String getFuelType() { return fuelType; }
    public double getQuantityIssuedLitres() { return quantityIssuedLitres; }
    public int getOdometerReading() { return odometerReading; }
    public FuelManager getIssuedBy() { return issuedBy; }

    public String getDetails() {
        return transactionId + " | " + vehicle.getRegistrationNumber() + " | " + driver.getFullName()
                + " | " + fuelType + " | " + quantityIssuedLitres + " L | odometer " + odometerReading
                + " | issued by " + issuedBy.getFullName();
    }
}
