# University Fuel Management System (UFMS) - Java Console Version

**Course:** Software Design & Analysis (SDA) - Assignment 4
**Name:** Talha Khan
**Registration No:** 24P-0548
**Program:** BS Computer Science (9A), FAST-NUCES, Fall 2026

UFMS manages fuel for official university vehicles. This is the console implementation of the class design from Assignment 3 (Assignments 1 and 2 give the requirements and use cases).

## Classes

**Package `model`**

| Class | Type | Purpose |
|---|---|---|
| User | abstract class | Parent of all users; abstract `getPermittedActions()` |
| Driver | concrete, extends User | University driver (license number) |
| FuelManager | concrete, extends User | Verifies, rejects and issues fuel |
| TransportOfficer | concrete, extends User | Manages vehicles and drivers |
| Vehicle | concrete | One university vehicle |
| FuelRequest | concrete | A driver's request for fuel |
| FuelTransaction | concrete | Permanent record of issued fuel |
| VerificationRule | interface | One verification check (`check(request)`) |
| VehicleActiveRule | concrete, implements VerificationRule | Vehicle must be Active |
| DriverActiveRule | concrete, implements VerificationRule | Driver must be Active |
| TankCapacityRule | concrete, implements VerificationRule | Quantity must fit the tank |
| VerificationService | concrete | Owns the rules (composition) and runs them |
| FleetRepository | concrete | Array storage of vehicles and drivers |
| FuelRequestRepository | concrete | Array storage of fuel requests |
| FuelTransactionRepository | concrete | Array storage of fuel transactions |

**Package `main`**

| Class | Purpose |
|---|---|
| Main | Console menu (`public static void main`) |

## How to run (Eclipse)

1. File > Import > General > Existing Projects into Workspace > select this folder (or create a Java Project and copy the `src` folder into it).
2. Open `src/main/Main.java`.
3. Right-click > Run As > Java Application.
4. Use the menu in the Console view (type a number and press Enter).

## How to run (command line)

```
javac -d bin src/model/*.java src/main/Main.java
java -cp bin main.Main
```

Sample data: drivers `D-001`, `D-002`; vehicles `LEA-1234` (80 L), `ISB-5678` (50 L).
