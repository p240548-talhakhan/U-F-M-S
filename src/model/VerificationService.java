package model;

/**
 * Runs all verification rules on a request (Assignment 3: VerificationService).
 * COMPOSITION: the service creates and owns its VerificationRule objects.
 */
public class VerificationService {
    private VerificationRule[] rules;
    private int ruleCount;
    private int verificationsPerformed;

    public VerificationService() {
        rules = new VerificationRule[10];
        ruleCount = 0;
        verificationsPerformed = 0;
        registerRule(new VehicleActiveRule());
        registerRule(new DriverActiveRule());
        registerRule(new TankCapacityRule());
    }

    public void registerRule(VerificationRule rule) {
        if (ruleCount < rules.length) {
            rules[ruleCount] = rule;
            ruleCount++;
        }
    }

    /** Returns the failure messages joined together; an empty String means the request passed. */
    public String verifyRequest(FuelRequest request) {
        String failures = "";
        for (int i = 0; i < ruleCount; i++) {
            VerificationRule rule = rules[i];          // parent-type reference
            if (!rule.check(request)) {                // dynamic binding: each rule runs its own check()
                failures = failures + "- " + rule.getFailureMessage() + "\n";
            }
        }
        verificationsPerformed++;
        return failures;
    }

    public int getRuleCount() { return ruleCount; }
    public int getVerificationsPerformed() { return verificationsPerformed; }
    public VerificationRule[] getRules() { return rules; }
}
