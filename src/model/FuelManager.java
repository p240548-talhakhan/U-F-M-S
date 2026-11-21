package model;

/** Staff member in charge of the fuel point (Assignment 3: FuelManager). Child of User. */
public class FuelManager extends User {

    public FuelManager(String employeeId, String fullName, String contactNumber) {
        super(employeeId, fullName, contactNumber);
    }

    public FuelManager(String employeeId, String fullName) {
        super(employeeId, fullName);
    }

    // Own method (not in the parent)
    public String getRoleName() { return "Fuel Manager"; }

    @Override
    public String[] getPermittedActions() {
        return new String[] { "Issue Fuel", "Verify Fuel Request", "Reject Fuel Request",
                "Record Fuel Transaction", "View Fuel Records", "Generate Fuel Consumption Report" };
    }
}
