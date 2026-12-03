package service;

import java.util.ArrayList;
import java.util.List;
import model.FuelRequest;

/**
 * Runs all verification rules on a request (UC-06, FR-06).
 * DIP: the rules are handed in through the constructor (dependency injection); this class
 * depends only on the VerificationRule interface and never calls "new" on a concrete rule.
 * OCP: a new rule is a new class plus one line where the rule list is built, nothing here changes.
 */
public class VerificationService {
    private final List<VerificationRule> rules;
    private int verificationsPerformed;

    public VerificationService(List<VerificationRule> rules) {
        this.rules = new ArrayList<>(rules);
        this.verificationsPerformed = 0;
    }

    public void registerRule(VerificationRule rule) {
        rules.add(rule);
    }

    /** Returns one failure message per failed rule; an empty list means the request passed. */
    public List<String> verifyRequest(FuelRequest request) {
        List<String> failures = new ArrayList<>();
        for (VerificationRule rule : rules) {          // parent-type reference
            if (!rule.check(request)) {                // dynamic binding: each rule runs its own check()
                failures.add(rule.getFailureMessage());
            }
        }
        verificationsPerformed++;
        return failures;
    }

    public int getRuleCount() { return rules.size(); }
    public int getVerificationsPerformed() { return verificationsPerformed; }
    public List<VerificationRule> getRules() { return new ArrayList<>(rules); }
}
