package model;

/**
 * Abstract parent of everyone who uses UFMS (Assignment 3: User).
 * Abstract method: getPermittedActions(). Concrete methods: everything else.
 */
public abstract class User {
    private String employeeId;
    private String fullName;
    private String contactNumber;
    private boolean active;

    // Constructor 1: all details given
    public User(String employeeId, String fullName, String contactNumber) {
        this.employeeId = employeeId;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.active = true;
    }

    // Constructor 2 (overloading): contact number not given
    public User(String employeeId, String fullName) {
        this(employeeId, fullName, "Not given");
    }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public boolean isActive() { return active; }
    public void deactivate() { active = false; }

    // Abstract: every role has a different list, so child classes must override it
    public abstract String[] getPermittedActions();

    // Abstract: every role has its own display name. The GUI calls this on a User reference,
    // so it never needs instanceof / if-else to find out which kind of user it holds.
    public abstract String getRoleName();

    // Concrete: written once, uses the abstract method (runtime polymorphism)
    public boolean canPerform(String action) {
        String[] actions = getPermittedActions();
        for (int i = 0; i < actions.length; i++) {
            if (actions[i].equals(action)) {
                return true;
            }
        }
        return false;
    }

    public String getDetails() {
        return employeeId + " - " + fullName + " (contact: " + contactNumber + ")";
    }
}
