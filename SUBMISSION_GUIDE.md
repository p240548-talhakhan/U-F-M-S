# Assignment 4 - Submission Guide (Talha Khan, 24P-0548)

## A. Eclipse setup
1. File > New > Java Project. Name: `UFMS`. Finish.
2. In `src`, create package `model`, then package `main` (right-click src > New > Package).
3. Copy the files from this folder's `src/model` into the `model` package and `src/main/Main.java` into `main` (or drag them into Eclipse). Eclipse compiles automatically.
4. Run `Main.java` > Run As > Java Application.

## B. GitHub (3+ meaningful commits)
Create an empty PUBLIC repository named `UFMS-Java` on github.com (no README), then in a terminal inside the project folder (the one that contains `src`):

```
git init
git branch -M main
git remote add origin https://github.com/<your-username>/UFMS-Java.git
```
Commit 1 - entities and inheritance:
```
git add src/model/User.java src/model/Driver.java src/model/FuelManager.java src/model/TransportOfficer.java src/model/Vehicle.java
git commit -m "Add User hierarchy (abstract User, Driver, FuelManager, TransportOfficer) and Vehicle"
```
Commit 2 - requests, transactions, rules, services:
```
git add src/model/FuelRequest.java src/model/FuelTransaction.java src/model/VerificationRule.java src/model/VehicleActiveRule.java src/model/DriverActiveRule.java src/model/TankCapacityRule.java src/model/VerificationService.java
git commit -m "Add FuelRequest, FuelTransaction, VerificationRule interface, three rules and VerificationService"
```
Commit 3 - repositories:
```
git add src/model/FleetRepository.java src/model/FuelRequestRepository.java src/model/FuelTransactionRepository.java
git commit -m "Add array-based repositories for fleet, requests and transactions"
```
Commit 4 - console menu + README:
```
git add src/main/Main.java README.md
git commit -m "Add console menu in Main and README"
git push -u origin main
```
(If you do not have git configured: `git config --global user.name "Talha Khan"` and `git config --global user.email "your@email"`. Use a Personal Access Token as password if GitHub asks.) Do NOT add the `bin` folder. Open the repo link in a private/incognito window to confirm it is public. Paste the link on page 1 of the PDF.

## C. Video script (2-4 minutes, target 3:15)
Record the screen with Eclipse (Win+G, OBS or Zoom). Speak while you do each step. Upload to YouTube (Unlisted) or Google Drive (Anyone with the link = Viewer) and test the link in incognito.

| Time | Do in Eclipse | Say |
|---|---|---|
| 0:00-0:20 | Show Package Explorer with packages `model` and `main`; open `Main.java`; click Run | "I am Talha Khan, 24P-0548. This is my University Fuel Management System in Java. The classes are in two packages, model and main. I am running Main, which shows a console menu." |
| 0:20-1:30 | **Use case 1: Submit Fuel Request (UC-03).** Type `2`, `D-001`, `LEA-1234`, `40`, `1000`, `City trip`. Then repeat `2`, `D-001`, `ISB-5678`, `70`, `500`, `Field visit` | "Use case one from Assignment 1 is Submit Fuel Request. The driver enters an employee ID, picks an Active vehicle, and gives quantity, odometer and purpose. The system saves a request with status PENDING and shows its number. I submit a second request for 70 litres on a 50 litre van, which I will use later for rejection." |
| 1:30-1:50 | Type `3`, `D-001` | "Next is View Request Status, UC-04. The driver sees both requests as PENDING." |
| 1:50-3:00 | **Use case 2: Issue Fuel (UC-05).** Type `4`, `REQ-1001`, `30`. Then `4`, `REQ-1002`, `Quantity above tank capacity` | "Use case two is Issue Fuel. The Fuel Manager selects REQ-1001. The system verifies it with three rules: vehicle Active, driver Active, quantity within tank capacity. It passes, I enter 30 litres, and a transaction is recorded and the request becomes ISSUED. For REQ-1002 verification fails because 70 litres is more than the 50 litre tank, so the Fuel Manager rejects it with a reason - that is Reject Fuel Request, UC-07." |
| 3:00-3:25 | Type `5`, `ALL`, `ANY`, then `6` | "View Fuel Records, UC-09, shows the saved transaction. Option 6 shows polymorphism: the same getPermittedActions() call gives a different list for a Driver, Fuel Manager and Transport Officer." |
| 3:25-3:40 | Type `0` | "This is the same code that is in my GitHub repository. Thank you." |

Optional (only if time): flash `User.java` (abstract method) and `VerificationService.java` (composition + rule loop) for 10 seconds each.

## D. Screenshots to take for the PDF (Eclipse, whole code visible)
1. Composition: `VerificationService.java` (constructor creating the rules)
2. Inheritance with super: `Driver.java` (constructor + getDetails)
3. Abstract class: `User.java`
4. Interface: `VerificationRule.java` and `VehicleActiveRule.java`
5. Polymorphism: `VerificationService.verifyRequest` and `Main.showPermissions`
6. Console output, use case 1 (Submit Fuel Request) and use case 2 (Issue Fuel) using the same inputs as the video.
Paste each into the Word report where marked, delete the grey "fallback" code box, fill title page links, export to PDF (File > Save As > PDF). Submit ONE PDF.
