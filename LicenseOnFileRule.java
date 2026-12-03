package service;

import model.FuelRequest;

/**
 * OCP demonstration: a NEW verification check added as a NEW class.
 * The driver of the request must have a license number on file.
 * VerificationService, FuelIssueService and the three older rules were not edited; the rule is
 * only added to the rule list in the composition root (main.Main).
 */
public class LicenseOnFileRule implements VerificationRule {
    private final String ruleCode = "R4";
    private final String ruleName = "Driver license must be on file";
    private final String failureMessage = "Driver has no license number on file";

    @Override
    public boolean check(FuelRequest request) {
        String license = request.getDriver().getLicenseNumber();
        return license != null && !license.trim().isEmpty();
    }

    @Override
    public String getFailureMessage() { return failureMessage; }
    @Override
    public String getRuleName() { return ruleName; }
    public String getRuleCode() { return ruleCode; }
}
