package model;

/** A university driver (Assignment 3: Driver). Child of User. */
public class Driver extends User {
    private String licenseNumber;

    public Driver(String employeeId, String fullName, String licenseNumber, String contactNumber) {
        super(employeeId, fullName, contactNumber);   // super in constructor
        this.licenseNumber = licenseNumber;
    }

    // Constructor overloading: contact number not given
    public Driver(String employeeId, String fullName, String licenseNumber) {
        super(employeeId, fullName);
        this.licenseNumber = licenseNumber;
    }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public void updateDetails(String fullName, String licenseNumber, String contactNumber) {
        setFullName(fullName);
        this.licenseNumber = licenseNumber;
        setContactNumber(contactNumber);
    }

    @Override
    public String getRoleName() { return "Driver"; }

    @Override
    public String[] getPermittedActions() {
        return new String[] { "Submit Fuel Request", "View Request Status" };
    }

    @Override
    public String getDetails() {
        return super.getDetails() + ", license: " + licenseNumber;   // super in method
    }
}
