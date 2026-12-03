package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import model.FuelManager;
import model.User;
import service.FleetService;
import service.FuelIssueService;
import service.FuelRecordService;
import service.FuelRequestService;

/**
 * The one main window of UFMS. It only builds the screens and wires them together;
 * all business logic is in the service classes that are handed in through the constructor (DIP).
 * COMPOSITION: the frame creates its five screens itself, and they exist only as part of the frame.
 */
public class MainFrame extends JFrame {
    // Tab titles and the permission each tab needs (null = every user). Same order as the tabs.
    private static final String[] TAB_TITLES = { "Dashboard", "Vehicles", "Fuel Request", "Fuel Issue", "Fuel Records" };
    private static final String[] REQUIRED_ACTION = { null, "Manage Vehicles", "Submit Fuel Request",
            "Issue Fuel", "View Fuel Records" };

    private final User[] users;                       // parent-type array holding child objects
    private final JTabbedPane tabs = new JTabbedPane();
    private final JComboBox<String> userCombo = new JComboBox<>();
    private final JLabel roleLabel = new JLabel();

    private final DashboardPanel dashboardPanel;
    private final VehiclePanel vehiclePanel;
    private final FuelRequestPanel requestPanel;
    private final FuelIssuePanel issuePanel;
    private final FuelRecordsPanel recordsPanel;

    public MainFrame(User[] users, FuelManager manager, FleetService fleetService,
                     FuelRequestService requestService, FuelIssueService issueService,
                     FuelRecordService recordService) {
        super("University Fuel Management System (UFMS)");
        this.users = users;
        dashboardPanel = new DashboardPanel(users, fleetService, requestService, recordService);
        vehiclePanel = new VehiclePanel(fleetService);
        requestPanel = new FuelRequestPanel(fleetService, requestService);
        issuePanel = new FuelIssuePanel(manager, issueService, requestService);
        recordsPanel = new FuelRecordsPanel(recordService);
        buildFrame();
        selectUser(0);
    }

    private void buildFrame() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Menu bar: File > Exit, Help > About
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "University Fuel Management System (UFMS)\nSoftware Design & Analysis - Assignment 5\n"
                        + "Talha Khan (24P-0548), FAST-NUCES Peshawar", "About UFMS", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        // Top bar: who is logged in
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        top.add(new JLabel("Logged in as:"));
        for (User u : users) {
            userCombo.addItem(u.getFullName() + " (" + u.getRoleName() + ")");   // runtime polymorphism
        }
        userCombo.setName("main.userCombo");
        userCombo.addActionListener(e -> selectUser(userCombo.getSelectedIndex()));
        top.add(userCombo);
        top.add(roleLabel);
        add(top, BorderLayout.NORTH);

        tabs.addTab(TAB_TITLES[0], dashboardPanel);
        tabs.addTab(TAB_TITLES[1], vehiclePanel);
        tabs.addTab(TAB_TITLES[2], requestPanel);
        tabs.addTab(TAB_TITLES[3], issuePanel);
        tabs.addTab(TAB_TITLES[4], recordsPanel);
        tabs.setName("main.tabs");
        // Reload the screen the user opens, so it always shows current data
        tabs.addChangeListener(e -> refreshSelectedTab());
        add(tabs, BorderLayout.CENTER);

        setPreferredSize(new Dimension(1100, 720));
        pack();
        setLocationRelativeTo(null);
    }

    /** Switches the logged-in user; a tab is enabled only if the user may perform its action. */
    private void selectUser(int index) {
        if (index < 0 || index >= users.length) return;
        User user = users[index];
        roleLabel.setText("Role: " + user.getRoleName());
        dashboardPanel.setCurrentUser(user);
        vehiclePanel.setCurrentUser(user);
        requestPanel.setCurrentUser(user);
        recordsPanel.setCurrentUser(user);
        for (int i = 0; i < TAB_TITLES.length; i++) {
            boolean allowed = REQUIRED_ACTION[i] == null || user.canPerform(REQUIRED_ACTION[i]);
            tabs.setEnabledAt(i, allowed);
            tabs.setToolTipTextAt(i, allowed ? null : "Not available for " + user.getRoleName());
        }
        if (!tabs.isEnabledAt(tabs.getSelectedIndex())) {
            tabs.setSelectedIndex(0);
        }
        refreshSelectedTab();
    }

    private void refreshSelectedTab() {
        Object screen = tabs.getSelectedComponent();
        if (screen instanceof Refreshable) {
            ((Refreshable) screen).refresh();
        }
    }
}
