package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import model.User;
import service.FleetService;
import service.FuelRecordService;
import service.FuelRequestService;

/** Screen 1: summary numbers, the permissions of the logged-in user and of every user. */
public class DashboardPanel extends JPanel implements Refreshable, UserAware {
    private final User[] users;
    private final FleetService fleetService;
    private final FuelRequestService requestService;
    private final FuelRecordService recordService;
    private User currentUser;

    private final JLabel welcomeLabel = new JLabel();
    private final JLabel vehiclesLabel = new JLabel();
    private final JLabel pendingLabel = new JLabel();
    private final JLabel issuedLabel = new JLabel();
    private final JLabel rejectedLabel = new JLabel();
    private final JLabel transactionsLabel = new JLabel();
    private final JLabel litresLabel = new JLabel();
    private final JTextArea myActionsArea = new JTextArea(6, 28);
    private final DefaultTableModel usersModel = UiHelper.readOnlyModel("Employee ID", "Name", "Role", "Permitted actions");

    public DashboardPanel(User[] users, FleetService fleetService, FuelRequestService requestService,
                          FuelRecordService recordService) {
        this.users = users;
        this.fleetService = fleetService;
        this.requestService = requestService;
        this.recordService = recordService;
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.add(UiHelper.title("Dashboard"), BorderLayout.NORTH);
        welcomeLabel.setFont(UiHelper.BOLD_FONT);
        top.add(welcomeLabel, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        // Summary numbers (left) and the actions the current user may perform (right)
        JPanel stats = new JPanel(new GridLayout(6, 1, 4, 4));
        stats.setBorder(BorderFactory.createTitledBorder("System summary"));
        stats.add(vehiclesLabel);
        stats.add(pendingLabel);
        stats.add(issuedLabel);
        stats.add(rejectedLabel);
        stats.add(transactionsLabel);
        stats.add(litresLabel);

        myActionsArea.setEditable(false);
        myActionsArea.setName("dashboard.myActions");
        JPanel mine = new JPanel(new BorderLayout());
        mine.setBorder(BorderFactory.createTitledBorder("Your permitted actions"));
        mine.add(new JScrollPane(myActionsArea), BorderLayout.CENTER);

        JPanel upper = new JPanel(new GridLayout(1, 2, 10, 10));
        upper.add(stats);
        upper.add(mine);

        JTable usersTable = new JTable(usersModel);
        usersTable.setName("dashboard.usersTable");
        UiHelper.styleTable(usersTable);
        usersTable.getColumnModel().getColumn(3).setPreferredWidth(520);
        JPanel usersPanel = new JPanel(new BorderLayout());
        usersPanel.setBorder(BorderFactory.createTitledBorder("All users (each role answers getPermittedActions() differently)"));
        usersPanel.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(2, 1, 10, 10));
        center.add(upper);
        center.add(usersPanel);
        add(center, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setName("dashboard.refresh");
        refreshButton.addActionListener(e -> refresh());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(refreshButton);
        add(buttons, BorderLayout.SOUTH);
    }

    @Override
    public void setCurrentUser(User user) {
        this.currentUser = user;
        refresh();
    }

    @Override
    public void refresh() {
        if (currentUser != null) {
            welcomeLabel.setText("Logged in as " + currentUser.getFullName() + " (" + currentUser.getRoleName() + ")");
            StringBuilder actions = new StringBuilder();
            for (String action : currentUser.getPermittedActions()) {   // runtime polymorphism
                actions.append("- ").append(action).append("\n");
            }
            myActionsArea.setText(actions.toString());
        }
        vehiclesLabel.setText("Vehicles: " + fleetService.getAllVehicles().size()
                + " (" + fleetService.countActiveVehicles() + " Active)");
        pendingLabel.setText("Pending requests: " + requestService.countByStatus("PENDING"));
        issuedLabel.setText("Issued requests: " + requestService.countByStatus("ISSUED"));
        rejectedLabel.setText("Rejected requests: " + requestService.countByStatus("REJECTED"));
        transactionsLabel.setText("Fuel transactions: " + recordService.countTransactions());
        litresLabel.setText("Total fuel issued: " + UiHelper.litres(recordService.totalLitresIssued()) + " L");

        usersModel.setRowCount(0);
        for (User u : users) {
            usersModel.addRow(new Object[] { u.getEmployeeId(), u.getFullName(), u.getRoleName(),
                    String.join(", ", u.getPermittedActions()) });
        }
    }
}
