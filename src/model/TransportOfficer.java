package model;

/** Staff member responsible for vehicles and drivers (Assignment 3: TransportOfficer). Child of User. */
public class TransportOfficer extends User {

    public TransportOfficer(String employeeId, String fullName, String contactNumber) {
        super(employeeId, fullName, contactNumber);
    }

    public TransportOfficer(String employeeId, String fullName) {
        super(employeeId, fullName);
    }

    // Own method (not in the parent)
    public String getRoleName() { return "Transport Officer"; }

    @Override
    public String[] getPermittedActions() {
        return new String[] { "Manage Vehicles", "Manage Drivers", "View Fuel Records",
                "Generate Fuel Consumption Report" };
    }
}
