package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.User;
import model.Vehicle;
import service.FleetService;
import service.ValidationException;

/** Screen 2: Manage Vehicles (UC-01): add a vehicle, mark one Inactive, list all vehicles. */
public class VehiclePanel extends JPanel implements Refreshable, UserAware {
    private final FleetService fleetService;
    private User currentUser;

    private final JTextField regField = new JTextField(14);
    private final JTextField typeField = new JTextField(14);
    private final JComboBox<String> fuelCombo = new JComboBox<>(new String[] { "PETROL", "DIESEL" });
    private final JTextField capacityField = new JTextField(14);
    private final JTextField departmentField = new JTextField(14);
    private final DefaultTableModel tableModel = UiHelper.readOnlyModel(
            "Registration", "Type", "Fuel type", "Tank (L)", "Department", "Status");
    private final JTable table = new JTable(tableModel);

    public VehiclePanel(FleetService fleetService) {
        this.fleetService = fleetService;
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Labelled input form
        JPanel form = new JPanel(new GridLayout(5, 2, 8, 6));
        form.add(new JLabel("Registration number:"));
        form.add(regField);
        form.add(new JLabel("Vehicle type (e.g. Bus, Van):"));
        form.add(typeField);
        form.add(new JLabel("Fuel type:"));
        form.add(fuelCombo);
        form.add(new JLabel("Tank capacity (litres):"));
        form.add(capacityField);
        form.add(new JLabel("Department (optional):"));
        form.add(departmentField);

        JPanel formLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));   // keeps the form compact
        formLeft.add(form);
        JButton addButton = new JButton("Add Vehicle");
        JButton clearButton = new JButton("Clear Form");
        JButton deactivateButton = new JButton("Mark Selected Vehicle Inactive");
        JButton refreshButton = new JButton("Refresh");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(clearButton);
        buttons.add(deactivateButton);
        buttons.add(refreshButton);

        JPanel formBox = new JPanel(new BorderLayout(0, 8));
        formBox.setBorder(BorderFactory.createTitledBorder("New vehicle (FR-01)"));
        formBox.add(formLeft, BorderLayout.CENTER);
        formBox.add(buttons, BorderLayout.SOUTH);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.add(UiHelper.title("Vehicle Management"), BorderLayout.NORTH);
        north.add(formBox, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        UiHelper.styleTable(table);
        JPanel listBox = new JPanel(new BorderLayout());
        listBox.setBorder(BorderFactory.createTitledBorder("All vehicles"));
        listBox.add(new JScrollPane(table), BorderLayout.CENTER);
        add(listBox, BorderLayout.CENTER);

        // Names are used by the automated GUI test
        regField.setName("vehicle.reg");
        typeField.setName("vehicle.type");
        fuelCombo.setName("vehicle.fuel");
        capacityField.setName("vehicle.capacity");
        departmentField.setName("vehicle.department");
        table.setName("vehicle.table");
        addButton.setName("vehicle.add");
        deactivateButton.setName("vehicle.deactivate");

        addButton.addActionListener(e -> addVehicle());
        clearButton.addActionListener(e -> clearForm());
        deactivateButton.addActionListener(e -> deactivateSelected());
        refreshButton.addActionListener(e -> refresh());
    }

    private void addVehicle() {
        try {
            double capacity = UiHelper.parseDouble(capacityField.getText(), "Tank capacity");
            Vehicle vehicle = fleetService.addVehicle(currentUser, regField.getText(), typeField.getText(),
                    (String) fuelCombo.getSelectedItem(), capacity, departmentField.getText());
            refresh();
            clearForm();
            UiHelper.showInfo(this, "Vehicle added:\n" + vehicle.getDetails());
        } catch (ValidationException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private void deactivateSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiHelper.showError(this, "Select a vehicle in the table first.");
            return;
        }
        String reg = (String) tableModel.getValueAt(row, 0);
        int answer = JOptionPane.showConfirmDialog(this, "Mark " + reg + " as Inactive?\n"
                + "It will no longer appear in the fuel request form.", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            fleetService.deactivateVehicle(currentUser, reg);
            refresh();
            UiHelper.showInfo(this, reg + " is now Inactive.");
        } catch (ValidationException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private void clearForm() {
        regField.setText("");
        typeField.setText("");
        capacityField.setText("");
        departmentField.setText("");
        fuelCombo.setSelectedIndex(0);
    }

    @Override
    public void setCurrentUser(User user) { this.currentUser = user; }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        for (Vehicle v : fleetService.getAllVehicles()) {
            tableModel.addRow(new Object[] { v.getRegistrationNumber(), v.getVehicleType(), v.getFuelType(),
                    UiHelper.litres(v.getTankCapacityLitres()), v.getDepartment(),
                    v.isActive() ? "Active" : "Inactive" });
        }
    }
}
