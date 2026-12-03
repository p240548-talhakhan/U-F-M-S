package service;

import model.FuelRequest;

/** Verification check: Driver must be Active (implements VerificationRule). */
public class DriverActiveRule implements VerificationRule {
    private String ruleCode;
    private String ruleName;
    private String failureMessage;

    public DriverActiveRule() {
        ruleCode = "R2";
        ruleName = "Driver must be Active";
        failureMessage = "Driver is Inactive";
    }

    @Override
    public boolean check(FuelRequest request) {
        return request.getDriver().isActive();
    }

    @Override
    public String getFailureMessage() { return failureMessage; }
    @Override
    public String getRuleName() { return ruleName; }
    public String getRuleCode() { return ruleCode; }
}
