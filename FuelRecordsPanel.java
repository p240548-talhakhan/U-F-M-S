package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import model.FuelTransaction;
import model.User;
import service.FuelRecordService;
import service.ValidationException;

/** Screen 5: View Fuel Records (UC-09): search the saved fuel transactions. */
public class FuelRecordsPanel extends JPanel implements Refreshable, UserAware {
    private final FuelRecordService recordService;
    private User currentUser;

    private final JTextField vehicleField = new JTextField("ALL", 12);
    private final JComboBox<String> fuelCombo = new JComboBox<>(new String[] { "ANY", "PETROL", "DIESEL" });
    private final JLabel summaryLabel = new JLabel(" ");
    private final DefaultTableModel tableModel = UiHelper.readOnlyModel(
            "Transaction ID", "Vehicle", "Driver", "Fuel type", "Quantity (L)", "Odometer (km)", "Issued by");

    public FuelRecordsPanel(FuelRecordService recordService) {
        this.recordService = recordService;
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filter.add(new JLabel("Vehicle registration (or ALL):"));
        filter.add(vehicleField);
        filter.add(new JLabel("Fuel type:"));
        filter.add(fuelCombo);
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All Records");
        filter.add(searchButton);
        filter.add(showAllButton);

        JPanel filterBox = new JPanel(new BorderLayout());
        filterBox.setBorder(BorderFactory.createTitledBorder("Search fuel transactions (FR-10)"));
        filterBox.add(filter, BorderLayout.CENTER);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.add(UiHelper.title("Fuel Records"), BorderLayout.NORTH);
        north.add(filterBox, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        UiHelper.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        summaryLabel.setFont(UiHelper.BOLD_FONT);
        add(summaryLabel, BorderLayout.SOUTH);

        vehicleField.setName("records.vehicle");
        fuelCombo.setName("records.fuel");
        table.setName("records.table");
        summaryLabel.setName("records.summary");
        searchButton.setName("records.search");
        showAllButton.setName("records.showAll");

        searchButton.addActionListener(e -> search(true));
        showAllButton.addActionListener(e -> {
            vehicleField.setText("ALL");
            fuelCombo.setSelectedItem("ANY");
            search(true);
        });
    }

    /** Runs the search; a wrong input is reported with a dialog only when the user pressed a button. */
    private void search(boolean showErrors) {
        try {
            String fuel = (String) fuelCombo.getSelectedItem();
            List<FuelTransaction> result;
            if (fuel.equals("ANY")) {
                result = recordService.searchRecords(currentUser, vehicleField.getText());          // overloaded method
            } else {
                result = recordService.searchRecords(currentUser, vehicleField.getText(), fuel);    // overloaded method
            }
            showRows(result);
        } catch (ValidationException ex) {
            if (showErrors) UiHelper.showError(this, ex.getMessage());
        }
    }

    private void showRows(List<FuelTransaction> result) {
        tableModel.setRowCount(0);
        for (FuelTransaction t : result) {
            tableModel.addRow(new Object[] { t.getTransactionId(), t.getVehicle().getRegistrationNumber(),
                    t.getDriver().getFullName(), t.getFuelType(), UiHelper.litres(t.getQuantityIssuedLitres()),
                    t.getOdometerReading(), t.getIssuedBy().getFullName() });
        }
        summaryLabel.setText(result.size() + " record(s), total "
                + UiHelper.litres(recordService.totalLitres(result)) + " litres.");
    }

    @Override
    public void setCurrentUser(User user) { this.currentUser = user; }

    /** Reloads the list with the current search fields (silently; no dialog on a wrong input). */
    @Override
    public void refresh() {
        if (currentUser != null && currentUser.canPerform("View Fuel Records")) {
            search(false);
        }
    }
}
