package service;

import model.FuelRequest;

/** Verification check: Quantity within tank capacity (implements VerificationRule). */
public class TankCapacityRule implements VerificationRule {
    private String ruleCode;
    private String ruleName;
    private String failureMessage;

    public TankCapacityRule() {
        ruleCode = "R3";
        ruleName = "Quantity within tank capacity";
        failureMessage = "Requested quantity is more than the tank capacity";
    }

    @Override
    public boolean check(FuelRequest request) {
        return !request.getVehicle().exceedsTankCapacity(request.getRequestedQuantityLitres());
    }

    @Override
    public String getFailureMessage() { return failureMessage; }
    @Override
    public String getRuleName() { return ruleName; }
    public String getRuleCode() { return ruleCode; }
}
