package service;

import model.FuelRequest;

/** Verification check: Vehicle must be Active (implements VerificationRule). */
public class VehicleActiveRule implements VerificationRule {
    private String ruleCode;
    private String ruleName;
    private String failureMessage;

    public VehicleActiveRule() {
        ruleCode = "R1";
        ruleName = "Vehicle must be Active";
        failureMessage = "Vehicle is Inactive";
    }

    @Override
    public boolean check(FuelRequest request) {
        return request.getVehicle().isActive();
    }

    @Override
    public String getFailureMessage() { return failureMessage; }
    @Override
    public String getRuleName() { return ruleName; }
    public String getRuleCode() { return ruleCode; }
}
