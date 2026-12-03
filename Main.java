package main;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import model.Driver;
import model.FinanceOfficer;
import model.FuelManager;
import model.TransportOfficer;
import model.User;
import repository.InMemoryFleetRepository;
import repository.InMemoryRequestRepository;
import repository.InMemoryTransactionRepository;
import service.DriverActiveRule;
import service.FleetService;
import service.FuelIssueService;
import service.FuelRecordService;
import service.FuelRequestService;
import service.LicenseOnFileRule;
import service.TankCapacityRule;
import service.VehicleActiveRule;
import service.VerificationRule;
import service.VerificationService;
import ui.MainFrame;

/**
 * Composition root: the ONLY place that creates concrete repositories and rules and
 * hands them to the services (dependency injection). Then it starts the Swing GUI.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Concrete storage (the services only see the interfaces)
        InMemoryFleetRepository fleetRepository = new InMemoryFleetRepository();
        InMemoryRequestRepository requestRepository = new InMemoryRequestRepository();
        InMemoryTransactionRepository transactionRepository = new InMemoryTransactionRepository();

        // 2. Verification rules (FR-06) injected into the VerificationService
        List<VerificationRule> rules = new ArrayList<>();
        rules.add(new VehicleActiveRule());
        rules.add(new DriverActiveRule());
        rules.add(new TankCapacityRule());
        rules.add(new LicenseOnFileRule());     // added later for OCP: no existing service was edited
        VerificationService verificationService = new VerificationService(rules);

        // 3. Services (constructor injection)
        FleetService fleetService = new FleetService(fleetRepository, fleetRepository);
        FuelRequestService requestService = new FuelRequestService(fleetRepository, fleetRepository, requestRepository);
        FuelIssueService issueService = new FuelIssueService(requestRepository, transactionRepository, verificationService);
        FuelRecordService recordService = new FuelRecordService(transactionRepository, fleetRepository);

        // 4. Users and sample data
        FuelManager manager = new FuelManager("E-100", "Ali Raza", "0300-1111111");
        TransportOfficer officer = new TransportOfficer("E-200", "Sara Khan");
        FinanceOfficer finance = new FinanceOfficer("E-300", "Usman Tariq");   // added later for OCP
        try {
            SampleData.load(fleetRepository, fleetRepository, requestService, issueService, manager);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Could not load the sample data: " + e.getMessage(),
                    "Start-up error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Driver ahmed = fleetRepository.findDriver("D-001");
        Driver bilal = fleetRepository.findDriver("D-002");
        // Array of the parent type holding child objects (runtime polymorphism)
        User[] users = { ahmed, bilal, manager, officer, finance };

        // 5. Start the GUI on the Swing thread
        SwingUtilities.invokeLater(() -> {
            useNimbusLookAndFeel();
            new MainFrame(users, manager, fleetService, requestService, issueService, recordService)
                    .setVisible(true);
        });
    }

    private static void useNimbusLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception e) {
            // keep the default look and feel
        }
    }
}
