# University Fuel Management System (UFMS) - Java Swing GUI

| | |
|---|---|
| **Course** | Software Design & Analysis (SDA) - Assignment 5 |
| **Student** | Talha Khan |
| **Registration No** | 24P-0548 |
| **Program** | BS Computer Science (BS CS 9A), FAST-NUCES Peshawar Campus, Fall 2026 |
| **Project** | University Fuel Management System (UFMS) |

UFMS manages the fuel used by official university vehicles: the Transport Officer keeps vehicle records, Drivers
submit fuel requests, the Fuel Manager verifies, rejects or issues fuel, and every issued quantity is saved as a
fuel transaction that can be searched. Requirements and use cases come from Assignment 1 (UC-01 ... UC-10), the
design from Assignment 3 and the first implementation from Assignment 4 (console version).
**Assignment 5** refactors that code with SOLID and replaces the console menu with a **Java Swing GUI**.

## How to compile and run

Needs only a JDK (Java 17 or newer; developed and tested with JDK 21). No libraries, no build tool.

```
# Linux / macOS (from the project folder that contains src/)
mkdir -p bin
javac -d bin $(find src -name "*.java")
java -cp bin main.Main
```
```
:: Windows (cmd)
mkdir bin
dir /s /b src\*.java > sources.txt
javac -d bin @sources.txt
java -cp bin main.Main
```
Eclipse: import `src` as a Java project and run `main.Main` (Run As > Java Application).
The GUI opens with sample data already loaded.

### Using the GUI
Pick the logged-in user in **Logged in as**. A tab is enabled only if that role may use it (checked with
`User.canPerform()`):

| User (sample) | Role | Enabled screens |
|---|---|---|
| Ahmed Khan (D-001), Bilal Shah (D-002) | Driver | Dashboard, Fuel Request |
| Ali Raza (E-100) | Fuel Manager | Dashboard, Fuel Issue, Fuel Records |
| Sara Khan (E-200) | Transport Officer | Dashboard, Vehicles, Fuel Records |
| Usman Tariq (E-300) | Finance Officer | Dashboard, Fuel Records |

Sample data: vehicles `LEA-1234` (Bus, 80 L), `ISB-5678` (Van, 50 L), `PSH-4321` (Car, 45 L), `KHI-9012` (Pickup, Inactive);
requests `REQ-1001`, `REQ-1002` (already issued), `REQ-1003` (Pending) and `REQ-1004` (Pending, asks 70 L for a 50 L tank,
so it fails verification and can be rejected).

## Package structure

```
src/
  model/        entities: User (abstract), Driver, FuelManager, TransportOfficer, FinanceOfficer,
                Vehicle, FuelRequest, FuelTransaction
  repository/   storage interfaces + in-memory implementations
  service/      business logic: Fleet/FuelRequest/FuelIssue/FuelRecord services, VerificationService,
                VerificationRule interface and its rules, ValidationException
  ui/           Swing: MainFrame, DashboardPanel, VehiclePanel, FuelRequestPanel, FuelIssuePanel,
                FuelRecordsPanel, UiHelper, Refreshable, UserAware
  main/         Main (composition root, starts the GUI), SampleData
test/           LogicTests, GuiTests (plain Java, no JUnit)
docs/           class diagrams, screenshots, test results
```

### Important classes
| Class | Responsibility |
|---|---|
| `model.User` (abstract) | login identity, `canPerform()`; abstract `getPermittedActions()` and `getRoleName()` |
| `model.Driver / FuelManager / TransportOfficer / FinanceOfficer` | the four Assignment 1 actors, each overrides the permission list |
| `model.Vehicle, FuelRequest, FuelTransaction` | entities; a transaction has no setters and no delete (FR-09) |
| `repository.VehicleRepository, DriverRepository, RequestRepository, TransactionReader, TransactionWriter` | small storage interfaces |
| `repository.InMemoryFleetRepository` (implements 2 interfaces), `InMemoryRequestRepository`, `InMemoryTransactionRepository` (implements 2 interfaces) | ArrayList storage |
| `service.VerificationRule` + `VehicleActiveRule`, `DriverActiveRule`, `TankCapacityRule`, `LicenseOnFileRule` | one verification check each (FR-06) |
| `service.VerificationService` | runs the injected rules, returns the failure messages |
| `service.FleetService` | UC-01 add / deactivate vehicle |
| `service.FuelRequestService` | UC-03 submit request, UC-04 view own requests |
| `service.FuelIssueService` | UC-05 issue fuel, UC-06 verify, UC-07 reject, UC-08 record transaction |
| `service.FuelRecordService` | UC-09 search fuel records (read-only) |
| `ui.MainFrame` | the one window: menu bar, user selector, `JTabbedPane` |
| `ui.*Panel` | the five screens; they only read input, call a service and show the result |
| `main.Main` | composition root: creates repositories, rules and services and injects them, then starts the GUI |

Class diagrams: [overview](docs/class_diagram_overview.png), [model](docs/class_diagram_model.png),
[repository](docs/class_diagram_repository.png), [service](docs/class_diagram_service.png),
[ui and main](docs/class_diagram_ui.png). They are generated from the source by `docs/make_class_diagram.py`.

## SOLID summary

| Principle | Applied | What was done |
|---|---|---|
| **SRP** | Yes | A4 `Main` read input, validated, applied business rules, stored data and printed (`submitFuelRequest()`, `issueFuel()`). Logic moved to four service classes; the GUI classes only collect input and show results. |
| **OCP** | Yes | A4 `VerificationService` created its three rules with `new` in its constructor, so every new check meant editing it. It now takes a `List<VerificationRule>`; the new `LicenseOnFileRule` and `FinanceOfficer` were added as new classes. The only existing file edited was the composition root `Main` (see commit "Prove OCP"). |
| **LSP** | No | `User` -> Driver / FuelManager / TransportOfficer / FinanceOfficer and `VerificationRule` -> rules are all fully substitutable; no violation existed (checked by tests), so no code was changed. |
| **ISP** | Yes | A4 had no storage interfaces; the new ones are small. `FleetRepository` became `VehicleRepository` + `DriverRepository`, `FuelTransactionRepository` became `TransactionReader` + `TransactionWriter`, so `FuelRecordService` (view only) cannot save a transaction. `InMemoryFleetRepository` and `InMemoryTransactionRepository` each implement two interfaces. |
| **DIP** | Yes | Services depend on repository interfaces and `VerificationRule`, received through constructors (`new FuelIssueService(requestRepository, transactionRepository, verificationService)`). Only `main.Main` creates concrete objects. |

## Screenshots (real application)

| | |
|---|---|
| ![Dashboard](docs/screenshots/01_dashboard.png) | ![Vehicles](docs/screenshots/02_vehicles.png) |
| Dashboard (logged in as a Driver) | Vehicle Management (Transport Officer) |
| ![Fuel Request](docs/screenshots/03_fuel_request.png) | ![Fuel Issue](docs/screenshots/04_fuel_issue.png) |
| Fuel Request (Driver) | Fuel Issue and Verification (Fuel Manager) |
| ![Fuel Records](docs/screenshots/05_fuel_records.png) | ![Validation error](docs/screenshots/20_invalid_2_error.png) |
| Fuel Records / search | Invalid input shown with JOptionPane |

## Testing
`test/LogicTests.java` (81 checks: services, validation, OOP concepts, SOLID evidence) and `test/GuiTests.java`
(55 checks that start the real GUI and click its real buttons, run under a virtual display). Results: `docs/test_results.txt`.
```
javac -cp bin -d bin-test test/*.java
java -cp bin:bin-test LogicTests
xvfb-run -a java -cp bin:bin-test GuiTests      # on a machine without a screen; on a desktop just run java ... GuiTests
```
