package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.FuelManager;
import model.FuelRequest;
import model.FuelTransaction;
import service.FuelIssueService;
import service.FuelRequestService;
import service.ValidationException;

/** Screen 4: Issue Fuel (UC-05) with Verify (UC-06), Reject (UC-07) and Record Transaction (UC-08). */
public class FuelIssuePanel extends JPanel implements Refreshable {
    private final FuelManager manager;
    private final FuelIssueService issueService;
    private final FuelRequestService requestService;

    private final DefaultTableModel tableModel = UiHelper.readOnlyModel(
            "Request No", "Driver", "Vehicle", "Fuel", "Requested (L)", "Odometer (km)", "Purpose");
    private final JTable table = new JTable(tableModel);
    private final JTextField numberField = new JTextField(14);
    private final JTextField quantityField = new JTextField(14);
    private final JTextField reasonField = new JTextField(14);
    private final JTextArea resultArea = new JTextArea(5, 40);

    public FuelIssuePanel(FuelManager manager, FuelIssueService issueService, FuelRequestService requestService) {
        this.manager = manager;
        this.issueService = issueService;
        this.requestService = requestService;
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(UiHelper.title("Fuel Issue and Verification"), BorderLayout.NORTH);

        UiHelper.styleTable(table);
        JPanel listBox = new JPanel(new BorderLayout());
        listBox.setBorder(BorderFactory.createTitledBorder("Pending requests (click a row to select it)"));
        listBox.add(new JScrollPane(table), BorderLayout.CENTER);
        add(listBox, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 6));
        form.add(new JLabel("Request number:"));
        form.add(numberField);
        form.add(new JLabel("Quantity issued (litres):"));
        form.add(quantityField);
        form.add(new JLabel("Rejection reason:"));
        form.add(reasonField);

        JPanel formLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));   // keeps the form compact
        formLeft.add(form);
        JButton verifyButton = new JButton("Verify Request");
        JButton issueButton = new JButton("Issue Fuel");
        JButton rejectButton = new JButton("Reject Request");
        JButton refreshButton = new JButton("Refresh");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(verifyButton);
        buttons.add(issueButton);
        buttons.add(rejectButton);
        buttons.add(refreshButton);

        resultArea.setEditable(false);
        JPanel resultBox = new JPanel(new BorderLayout());
        resultBox.setBorder(BorderFactory.createTitledBorder("Verification result and activity"));
        resultBox.add(new JScrollPane(resultArea), BorderLayout.CENTER);

        JPanel actionBox = new JPanel(new BorderLayout(0, 8));
        actionBox.setBorder(BorderFactory.createTitledBorder("Process the selected request"));
        actionBox.add(formLeft, BorderLayout.NORTH);
        actionBox.add(buttons, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.add(actionBox, BorderLayout.NORTH);
        south.add(resultBox, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        table.setName("issue.table");
        numberField.setName("issue.number");
        quantityField.setName("issue.quantity");
        reasonField.setName("issue.reason");
        resultArea.setName("issue.result");
        verifyButton.setName("issue.verify");
        issueButton.setName("issue.issue");
        rejectButton.setName("issue.reject");

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                numberField.setText((String) tableModel.getValueAt(row, 0));
            }
        });
        verifyButton.addActionListener(e -> verify());
        issueButton.addActionListener(e -> issue());
        rejectButton.addActionListener(e -> reject());
        refreshButton.addActionListener(e -> refresh());
    }

    private void verify() {
        try {
            String number = numberField.getText().trim();
            List<String> failures = issueService.verifyRequest(manager, number);
            if (failures.isEmpty()) {
                resultArea.append(number + ": verification PASSED.\n");
                UiHelper.showInfo(this, "Verification PASSED for " + number + ".\nYou can now enter the quantity and issue fuel.");
            } else {
                String text = String.join("\n- ", failures);
                resultArea.append(number + ": verification FAILED:\n- " + text + "\n");
                UiHelper.showWarning(this, "Verification FAILED for " + number + ":\n- " + text
                        + "\nYou can reject this request with a reason.");
            }
        } catch (ValidationException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private void issue() {
        try {
            double litres = UiHelper.parseDouble(quantityField.getText(), "Quantity issued");
            FuelTransaction t = issueService.issueFuel(manager, numberField.getText(), litres);
            resultArea.append(t.getRequest().getRequestNumber() + ": fuel issued. " + t.getDetails() + "\n");
            quantityField.setText("");
            numberField.setText("");
            refresh();
            UiHelper.showInfo(this, "Fuel issued.\nTransaction ID: " + t.getTransactionId()
                    + "\nQuantity: " + UiHelper.litres(t.getQuantityIssuedLitres()) + " L");
        } catch (ValidationException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private void reject() {
        try {
            FuelRequest r = issueService.rejectRequest(manager, numberField.getText(), reasonField.getText());
            resultArea.append(r.getRequestNumber() + ": REJECTED (" + r.getRejectionReason() + ").\n");
            reasonField.setText("");
            numberField.setText("");
            refresh();
            UiHelper.showInfo(this, "Request " + r.getRequestNumber() + " rejected. No fuel issued.");
        } catch (ValidationException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        for (FuelRequest r : requestService.getPendingRequests()) {
            tableModel.addRow(new Object[] { r.getRequestNumber(), r.getDriver().getFullName(),
                    r.getVehicle().getRegistrationNumber(), r.getVehicle().getFuelType(),
                    UiHelper.litres(r.getRequestedQuantityLitres()), r.getOdometerReading(), r.getPurpose() });
        }
    }
}
