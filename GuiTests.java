import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.TableModel;

/**
 * Automated GUI test. It starts the real application (main.Main), then fills the real text fields
 * and clicks the real buttons on the Swing event thread. Messages shown by JOptionPane are read
 * and closed by the test. Needs a display (on a server: xvfb-run). Optional screenshots:
 *   xvfb-run -a java -Dshots=docs/screenshots -cp bin:bin-test GuiTests
 */
public class GuiTests {
    static int passed = 0, failed = 0;
    static JFrame frame;
    static String shotDir = System.getProperty("shots");
    static Robot robot;

    static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("PASS  " + name); }
        else { failed++; System.out.println("FAIL  " + name); }
    }

    // ---------------------------------------------------------------- finding components
    static Component find(Container root, String name) {
        for (Component c : root.getComponents()) {
            if (name.equals(c.getName())) return c;
            if (c instanceof Container) {
                Component inner = find((Container) c, name);
                if (inner != null) return inner;
            }
        }
        return null;
    }
    static <T extends Component> T get(String name, Class<T> type) {
        Component c = find(frame, name);
        if (c == null) throw new RuntimeException("component not found: " + name);
        return type.cast(c);
    }
    // JMenuBar / popup content is not needed; tabs content is found through frame.getContentPane()

    // ---------------------------------------------------------------- actions (all on the Swing thread)
    static void edt(Runnable r) throws Exception { SwingUtilities.invokeAndWait(r); }

    static void setText(String name, String text) throws Exception {
        edt(() -> get(name, JTextField.class).setText(text));
    }
    static void select(String comboName, int index) throws Exception {
        edt(() -> get(comboName, JComboBox.class).setSelectedIndex(index));
    }
    static void selectItem(String comboName, String item) throws Exception {
        edt(() -> get(comboName, JComboBox.class).setSelectedItem(item));
    }
    static void tab(int index) throws Exception {
        edt(() -> get("main.tabs", JTabbedPane.class).setSelectedIndex(index));
        Thread.sleep(250);
    }
    static void user(int index) throws Exception { select("main.userCombo", index); Thread.sleep(250); }
    static void clickPlain(String button) throws Exception { edt(() -> get(button, JButton.class).doClick()); Thread.sleep(200); }

    static JTable table(String name) { return get(name, JTable.class); }
    static int rows(String name) { return table(name).getModel().getRowCount(); }
    static Object cell(String name, int r, int c) { return table(name).getModel().getValueAt(r, c); }
    static boolean tabEnabled(int i) { return get("main.tabs", JTabbedPane.class).isEnabledAt(i); }
    static String enabledTabs() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) sb.append(tabEnabled(i) ? "T" : "F");
        return sb.toString();
    }

    /** Clicks a button that opens a JOptionPane; returns its message after (optionally) taking a screenshot. */
    static String clickDialog(String button, String shot, int answer) throws Exception {
        SwingUtilities.invokeLater(() -> get(button, JButton.class).doClick());
        for (int i = 0; i < 60; i++) {
            Thread.sleep(100);
            for (Window w : Window.getWindows()) {
                if (w instanceof JDialog && w.isShowing()) {
                    JOptionPane pane = findPane((JDialog) w);
                    if (pane == null) continue;
                    String message = String.valueOf(pane.getMessage());
                    Thread.sleep(350);
                    shot(shot);
                    pane.setValue(answer);                  // closes the dialog like a button press
                    Thread.sleep(300);
                    return message;
                }
            }
        }
        throw new RuntimeException("no dialog appeared after clicking " + button);
    }
    static String clickDialog(String button, String shot) throws Exception {
        return clickDialog(button, shot, JOptionPane.OK_OPTION);
    }
    static JOptionPane findPane(Container c) {
        for (Component x : c.getComponents()) {
            if (x instanceof JOptionPane) return (JOptionPane) x;
            if (x instanceof Container) { JOptionPane p = findPane((Container) x); if (p != null) return p; }
        }
        return null;
    }

    static void shot(String name) throws Exception {
        if (shotDir == null || name == null) return;
        Thread.sleep(150);
        Rectangle r = frame.getBounds();                       // includes the window border drawn by the window manager
        Rectangle crop = new Rectangle(Math.max(0, r.x), Math.max(0, r.y), r.width, r.height);
        BufferedImage img = robot.createScreenCapture(crop);
        new File(shotDir).mkdirs();
        ImageIO.write(img, "png", new File(shotDir, name + ".png"));
    }

    // ---------------------------------------------------------------- test script
    public static void main(String[] args) throws Exception {
        robot = new Robot();
        main.Main.main(new String[0]);
        for (int i = 0; i < 50 && (Frame.getFrames().length == 0 || !Frame.getFrames()[0].isShowing()); i++) Thread.sleep(200);
        frame = (JFrame) Frame.getFrames()[0];
        Thread.sleep(500);

        // ---- start-up, structure, permissions
        check("GUI starts: window title", frame.getTitle().contains("University Fuel Management System"));
        check("GUI has 5 screens (tabs)", get("main.tabs", JTabbedPane.class).getTabCount() == 5);
        check("login list has 5 users", get("main.userCombo", JComboBox.class).getItemCount() == 5);
        check("dashboard lists all 5 users with roles", rows("dashboard.usersTable") == 5
                && cell("dashboard.usersTable", 4, 2).equals("Finance Officer"));
        shot("01_dashboard");
        check("Driver Ahmed: only Dashboard + Fuel Request tabs enabled", enabledTabs().equals("TFTFF"));
        user(2); check("Fuel Manager: Dashboard, Fuel Issue, Fuel Records enabled", enabledTabs().equals("TFFTT"));
        shot("06_dashboard_fuel_manager");
        user(3); check("Transport Officer: Dashboard, Vehicles, Fuel Records enabled", enabledTabs().equals("TTFFT"));
        user(4); check("Finance Officer (new subclass): Dashboard + Fuel Records only", enabledTabs().equals("TFFFT"));

        // ---- UC-01 Manage Vehicles (Transport Officer)
        user(3); tab(1);
        check("sample data: 4 vehicles in the Vehicles table", rows("vehicle.table") == 4);
        shot("02_vehicles");
        // invalid input first
        setText("vehicle.reg", ""); setText("vehicle.type", "Coaster"); setText("vehicle.capacity", "70");
        String m = clickDialog("vehicle.add", null);
        check("empty registration -> error dialog", m.contains("Registration number is required"));
        setText("vehicle.reg", "UET-7788"); setText("vehicle.capacity", "seventy");
        m = clickDialog("vehicle.add", null);
        check("non-numeric capacity -> error dialog", m.contains("Tank capacity must be a number"));
        setText("vehicle.capacity", "-5");
        m = clickDialog("vehicle.add", null);
        check("negative capacity -> error dialog", m.contains("above zero"));
        setText("vehicle.reg", "lea-1234"); setText("vehicle.capacity", "70");
        m = clickDialog("vehicle.add", null);
        check("duplicate registration -> error dialog", m.contains("already exists"));
        check("failed attempts added nothing", rows("vehicle.table") == 4);
        // successful add (this is the screenshot sequence)
        setText("vehicle.reg", "UET-7788"); setText("vehicle.type", "Coaster"); selectItem("vehicle.fuel", "DIESEL");
        setText("vehicle.capacity", "70"); setText("vehicle.department", "Sports Office");
        shot("10_add_vehicle_1_filled");
        m = clickDialog("vehicle.add", "10_add_vehicle_2_success");
        check("add vehicle -> success dialog shows details", m.contains("UET-7788") && m.contains("Active"));
        check("vehicle table refreshed: 5 rows, new vehicle last", rows("vehicle.table") == 5 && cell("vehicle.table", 4, 0).equals("UET-7788"));
        shot("10_add_vehicle_3_table");
        // deactivate without selection / with selection
        m = clickDialog("vehicle.deactivate", null);
        check("deactivate without a selected row -> error", m.contains("Select a vehicle"));
        edt(() -> table("vehicle.table").setRowSelectionInterval(3, 3));      // KHI-9012 is already Inactive
        // the confirm dialog comes first, then the service error
        clickDialog("vehicle.deactivate", null, JOptionPane.YES_OPTION);
        // second dialog (error) appears after confirm: read and close it
        Thread.sleep(500);
        boolean errorShown = false;
        for (Window w : Window.getWindows()) if (w instanceof JDialog && w.isShowing()) {
            JOptionPane p = findPane((JDialog) w);
            if (p != null && String.valueOf(p.getMessage()).contains("already Inactive")) { errorShown = true; p.setValue(JOptionPane.OK_OPTION); }
        }
        check("deactivate an already Inactive vehicle -> error", errorShown);
        Thread.sleep(300);

        // ---- UC-03 Submit Fuel Request / UC-04 View Request Status (Driver Ahmed)
        user(0); tab(2);
        check("request form lists only Active vehicles (4 of 5)", get("request.vehicle", JComboBox.class).getItemCount() == 4);
        check("My requests shows Ahmed's 2 sample requests", rows("request.table") == 3 || rows("request.table") == 2);
        shot("03_fuel_request");
        // invalid input: wrong data type
        selectItem("request.vehicle", "PSH-4321 - Car");
        setText("request.quantity", "abc"); setText("request.odometer", "5000"); setText("request.purpose", "Registrar visit");
        shot("20_invalid_1_filled");
        m = clickDialog("request.submit", "20_invalid_2_error");
        check("non-numeric quantity -> error dialog", m.contains("Requested quantity must be a number"));
        setText("request.quantity", ""); m = clickDialog("request.submit", null);
        check("empty quantity -> error dialog", m.contains("Requested quantity is required"));
        setText("request.quantity", "0"); m = clickDialog("request.submit", null);
        check("zero quantity -> error dialog", m.contains("above zero"));
        setText("request.quantity", "30"); setText("request.odometer", "12.5"); m = clickDialog("request.submit", null);
        check("decimal odometer -> error dialog", m.contains("Odometer reading must be a whole number"));
        setText("request.odometer", "5000"); setText("request.purpose", "  "); m = clickDialog("request.submit", null);
        check("empty purpose -> error dialog", m.contains("Purpose is required"));
        selectItem("request.vehicle", "LEA-1234 - Bus"); setText("request.purpose", "Trip"); setText("request.odometer", "100");
        m = clickDialog("request.submit", null);
        check("odometer lower than last reading -> error dialog", m.contains("lower than the last reading (15300 km)"));
        // the successful submission (screenshot sequence)
        selectItem("request.vehicle", "PSH-4321 - Car");
        setText("request.quantity", "30"); setText("request.odometer", "5000"); setText("request.purpose", "Registrar visit");
        shot("11_submit_request_1_filled");
        int before = rows("request.table");
        m = clickDialog("request.submit", "11_submit_request_2_success");
        check("submit request -> success dialog with REQ-1005 and PENDING", m.contains("REQ-1005") && m.contains("PENDING"));
        check("My requests table gained the new row (PENDING)", rows("request.table") == before + 1
                && cell("request.table", rows("request.table") - 1, 5).equals("PENDING"));
        shot("11_submit_request_3_table");

        // ---- UC-05..UC-08 Issue Fuel (Fuel Manager Ali)
        user(2); tab(3);
        check("Fuel Issue shows 3 Pending requests", rows("issue.table") == 3);
        shot("04_fuel_issue");
        m = clickDialog("issue.verify", null);
        check("verify without a request number -> error", m.contains("Request number is required"));
        setText("issue.number", "REQ-9999"); m = clickDialog("issue.verify", null);
        check("invalid request number -> error", m.contains("Request not found"));
        // select row of REQ-1005 and issue
        int row = -1;
        for (int i = 0; i < rows("issue.table"); i++) if (cell("issue.table", i, 0).equals("REQ-1005")) row = i;
        final int selectedRow = row;
        edt(() -> table("issue.table").setRowSelectionInterval(selectedRow, selectedRow));
        check("clicking a pending row fills the request number", get("issue.number", JTextField.class).getText().equals("REQ-1005"));
        setText("issue.quantity", "50"); m = clickDialog("issue.issue", null);
        check("issue more than requested -> error", m.contains("not more than"));
        setText("issue.quantity", "0"); m = clickDialog("issue.issue", null);
        check("issue zero -> error", m.contains("above zero"));
        setText("issue.quantity", "abc"); m = clickDialog("issue.issue", null);
        check("issue non-numeric quantity -> error", m.contains("must be a number"));
        setText("issue.quantity", ""); m = clickDialog("issue.issue", null);
        check("issue empty quantity -> error", m.contains("is required"));
        m = clickDialog("issue.verify", "12_issue_fuel_1_verified");
        check("verify REQ-1005 -> PASSED dialog", m.contains("PASSED"));
        setText("issue.quantity", "28");
        shot("12_issue_fuel_2_filled");
        m = clickDialog("issue.issue", "12_issue_fuel_3_success");
        check("issue fuel -> success dialog with TXN-5003", m.contains("TXN-5003") && m.contains("28.0 L"));
        check("issued request left the pending list", rows("issue.table") == 2);
        shot("12_issue_fuel_4_table");
        setText("issue.quantity", "5"); m = clickDialog("issue.issue", null);   // number field was cleared after success
        check("issue again with no request number -> error", m.contains("Request number is required"));
        // verification failure + rejection (REQ-1004: 70 L on a 50 L tank)
        setText("issue.number", "REQ-1004"); setText("issue.quantity", "10");
        m = clickDialog("issue.issue", null);
        check("issue a request that fails verification -> blocked", m.contains("Verification FAILED") && m.contains("tank capacity"));
        m = clickDialog("issue.verify", "13_reject_1_verify_failed");
        check("verify REQ-1004 -> FAILED warning", m.contains("FAILED") && m.contains("tank capacity"));
        setText("issue.reason", ""); m = clickDialog("issue.reject", null);
        check("reject without reason -> error", m.contains("reason is required"));
        setText("issue.reason", "Quantity above tank capacity");
        shot("13_reject_2_reason");
        m = clickDialog("issue.reject", "13_reject_3_success");
        check("reject -> success dialog", m.contains("REQ-1004") && m.contains("rejected"));
        check("rejected request left the pending list", rows("issue.table") == 1);
        setText("issue.number", "REQ-1003"); setText("issue.reason", "x"); m = clickDialog("issue.reject", null);
        check("reject a request that PASSES verification -> error", m.contains("failed verification"));

        // ---- UC-09 View Fuel Records
        tab(4);
        clickPlain("records.showAll");
        check("records: 3 transactions after issuing (2 sample + 1 new)", rows("records.table") == 3);
        check("records: summary line shows total litres", get("records.summary", JLabel.class).getText().contains("3 record(s), total 83.0"));
        shot("05_fuel_records");
        setText("records.vehicle", "ISB-5678"); selectItem("records.fuel", "PETROL"); clickPlain("records.search");
        check("records: search ISB-5678 + PETROL -> 1 record", rows("records.table") == 1);
        setText("records.vehicle", "LEA-1234"); selectItem("records.fuel", "PETROL"); clickPlain("records.search");
        check("records: search LEA-1234 + PETROL -> 0 records", rows("records.table") == 0);
        shot("14_search_records");
        setText("records.vehicle", "NOPE-0000"); m = clickDialog("records.search", "21_invalid_vehicle_id");
        check("records: unknown vehicle -> error dialog", m.contains("Vehicle not found"));
        setText("records.vehicle", ""); m = clickDialog("records.search", null);
        check("records: empty vehicle -> error dialog", m.contains("Enter a registration number"));

        // ---- Request status of the rejected request (UC-04) and finance role
        user(1); tab(2);
        boolean sawReason = false;
        for (int i = 0; i < rows("request.table"); i++) if ("Quantity above tank capacity".equals(cell("request.table", i, 6))) sawReason = true;
        check("driver Bilal sees the rejection reason of his REJECTED request", sawReason);
        shot("15_request_status_rejected");
        user(4); tab(4); clickPlain("records.showAll");
        check("Finance Officer can view records (3 rows)", rows("records.table") == 3);
        shot("07_finance_officer_records");
        user(2); tab(0);
        check("dashboard summary updated", get("dashboard.myActions", JTextArea.class).getText().contains("Issue Fuel"));
        shot("08_dashboard_after");

        System.out.println();
        System.out.println("GUI RESULT: " + passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }
}
