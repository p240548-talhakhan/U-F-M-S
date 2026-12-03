package model;

/**
 * Staff member who checks fuel records for the accounts section (Assignment 1 actor, Assignment 3 class).
 * OCP demonstration: a new User subclass; User and the GUI were not edited. The tabs of the GUI
 * are enabled by canPerform(), so this role gets the Fuel Records screen automatically.
 */
public class FinanceOfficer extends User {

    public FinanceOfficer(String employeeId, String fullName, String contactNumber) {
        super(employeeId, fullName, contactNumber);
    }

    public FinanceOfficer(String employeeId, String fullName) {
        super(employeeId, fullName);
    }

    @Override
    public String getRoleName() { return "Finance Officer"; }

    @Override
    public String[] getPermittedActions() {
        return new String[] { "View Fuel Records", "Generate Fuel Consumption Report" };
    }
}
