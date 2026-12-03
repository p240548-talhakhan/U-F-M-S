package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.FuelRequest;
import model.User;
import model.Vehicle;
import service.FleetService;
import service.FuelRequestService;
import service.ValidationException;

/** Screen 3: Submit Fuel Request (UC-03) and View Request Status (UC-04) for the logged-in Driver. */
public class FuelRequestPanel extends JPanel implements Refreshable, UserAware {
    private final FleetService fleetService;
    private final FuelRequestService requestService;
    private User currentUser;
    private final List<Vehicle> activeVehicles = new ArrayList<>();   // same order as the combo box items

    private final JComboBox<String> vehicleCombo = new JComboBox<>();
    private final JLabel vehicleInfoLabel = new JLabel(" ");
    private final JTextField quantityField = new JTextField(22);
    private final JTextField odometerField = new JTextField(22);
    private final JTextField purposeField = new JTextField(22);
    private final DefaultTableModel tableModel = UiHelper.readOnlyModel(
            "Request No", "Vehicle", "Quantity (L)", "Odometer (km)", "Purpose", "Status", "Rejection reason");

    public FuelRequestPanel(FleetService fleetService, FuelRequestService requestService) {
        this.fleetService = fleetService;
        this.requestService = requestService;
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 6));
        form.add(new JLabel("Vehicle (Active only):"));
        form.add(vehicleCombo);
        form.add(new JLabel("Selected vehicle:"));
        form.add(vehicleInfoLabel);
        form.add(new JLabel("Requested quantity (litres):"));
        form.add(quantityField);
        form.add(new JLabel("Current odometer (km):"));
        form.add(odometerField);
        form.add(new JLabel("Purpose:"));
        form.add(purposeField);

        JPanel formLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));   // keeps the form compact
        formLeft.add(form);
        JButton submitButton = new JButton("Submit Request");
        JButton clearButton = new JButton("Clear Form");
        JButton refreshButton = new JButton("Refresh");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(submitButton);
        buttons.add(clearButton);
        buttons.add(refreshButton);

        JPanel formBox = new JPanel(new BorderLayout(0, 8));
        formBox.setBorder(BorderFactory.createTitledBorder("New fuel request (FR-04)"));
        formBox.add(formLeft, BorderLayout.CENTER);
        formBox.add(buttons, BorderLayout.SOUTH);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.add(UiHelper.title("Fuel Request"), BorderLayout.NORTH);
        north.add(formBox, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        UiHelper.styleTable(table);
        JPanel listBox = new JPanel(new BorderLayout());
        listBox.setBorder(BorderFactory.createTitledBorder("My requests and their status (FR-05)"));
        listBox.add(new JScrollPane(table), BorderLayout.CENTER);
        add(listBox, BorderLayout.CENTER);

        vehicleCombo.setName("request.vehicle");
        quantityField.setName("request.quantity");
        odometerField.setName("request.odometer");
        purposeField.setName("request.purpose");
        table.setName("request.table");
        submitButton.setName("request.submit");

        vehicleCombo.addActionListener(e -> showVehicleInfo());
        submitButton.addActionListener(e -> submit());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> refresh());
    }

    private void submit() {
        try {
            int index = vehicleCombo.getSelectedIndex();
            String reg = index < 0 ? "" : activeVehicles.get(index).getRegistrationNumber();
            double quantity = UiHelper.parseDouble(quantityField.getText(), "Requested quantity");
            int odometer = UiHelper.parseInt(odometerField.getText(), "Odometer reading");
            FuelRequest request = requestService.submitRequest(currentUser.getEmployeeId(), reg,
                    quantity, odometer, purposeField.getText());
            clearForm();
            refresh();
            UiHelper.showInfo(this, "Request saved.\nRequest number: " + request.getRequestNumber()
                    + "\nStatus: " + request.getStatus());
        } catch (ValidationException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private void showVehicleInfo() {
        int index = vehicleCombo.getSelectedIndex();
        if (index < 0 || index >= activeVehicles.size()) {
            vehicleInfoLabel.setText(" ");
            return;
        }
        Vehicle v = activeVehicles.get(index);
        vehicleInfoLabel.setText(v.getFuelType() + ", tank " + UiHelper.litres(v.getTankCapacityLitres())
                + " L, last odometer saved: " + requestService.getLastOdometer(v.getRegistrationNumber()) + " km");
    }

    private void clearForm() {
        quantityField.setText("");
        odometerField.setText("");
        purposeField.setText("");
    }

    @Override
    public void setCurrentUser(User user) {
        this.currentUser = user;
        refresh();
    }

    @Override
    public void refresh() {
        // Vehicle list: Active vehicles only (FR-02)
        Object selected = vehicleCombo.getSelectedItem();
        activeVehicles.clear();
        activeVehicles.addAll(fleetService.getActiveVehicles());
        vehicleCombo.removeAllItems();
        for (Vehicle v : activeVehicles) {
            vehicleCombo.addItem(v.getRegistrationNumber() + " - " + v.getVehicleType());
        }
        if (selected != null) vehicleCombo.setSelectedItem(selected);
        showVehicleInfo();

        // My requests
        tableModel.setRowCount(0);
        if (currentUser == null) return;
        try {
            for (FuelRequest r : requestService.getRequestsForDriver(currentUser.getEmployeeId())) {
                tableModel.addRow(new Object[] { r.getRequestNumber(), r.getVehicle().getRegistrationNumber(),
                        UiHelper.litres(r.getRequestedQuantityLitres()), r.getOdometerReading(),
                        r.getPurpose(), r.getStatus(), r.getRejectionReason() });
            }
        } catch (ValidationException ex) {
            // The logged-in user is not a Driver: this screen is disabled, so just show an empty list
        }
    }
}
