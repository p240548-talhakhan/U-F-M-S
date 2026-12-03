package model;

/** One official university vehicle (Assignment 3: Vehicle). */
public class Vehicle {
    private String registrationNumber;
    private String vehicleType;
    private String fuelType;            // "PETROL" or "DIESEL"
    private double tankCapacityLitres;
    private String department;
    private boolean active;

    public Vehicle(String registrationNumber, String vehicleType, String fuelType,
                   double tankCapacityLitres, String department) {
        this.registrationNumber = registrationNumber;
        this.vehicleType = vehicleType;
        this.fuelType = fuelType;
        this.tankCapacityLitres = tankCapacityLitres;
        this.department = department;
        this.active = true;             // FR-01: a new vehicle is Active
    }

    // Constructor overloading: department not given
    public Vehicle(String registrationNumber, String vehicleType, String fuelType,
                   double tankCapacityLitres) {
        this(registrationNumber, vehicleType, fuelType, tankCapacityLitres, "Not assigned");
    }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public double getTankCapacityLitres() { return tankCapacityLitres; }
    public void setTankCapacityLitres(double tankCapacityLitres) { this.tankCapacityLitres = tankCapacityLitres; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public boolean isActive() { return active; }
    public void markInactive() { active = false; }

    public boolean exceedsTankCapacity(double litres) {
        return litres > tankCapacityLitres;
    }

    public void updateDetails(String vehicleType, String fuelType, double tankCapacityLitres, String department) {
        this.vehicleType = vehicleType;
        this.fuelType = fuelType;
        this.tankCapacityLitres = tankCapacityLitres;
        this.department = department;
    }

    public String getDetails() {
        return registrationNumber + " | " + vehicleType + " | " + fuelType + " | tank "
                + tankCapacityLitres + " L | " + department + " | " + (active ? "Active" : "Inactive");
    }
}
