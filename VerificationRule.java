package service;

import model.FuelRequest;

/** Interface: one verification check of FR-06. Implemented by three rule classes. */
public interface VerificationRule {
    boolean check(FuelRequest request);   // true = passed
    String getFailureMessage();
    String getRuleName();
}
