package service;

import java.util.List;
import model.FuelManager;
import model.FuelRequest;
import model.FuelTransaction;
import repository.RequestRepository;
import repository.TransactionWriter;

/**
 * Issue Fuel (UC-05) with Verify Fuel Request (UC-06), Reject Fuel Request (UC-07)
 * and Record Fuel Transaction (UC-08).
 * DIP: the repositories and the VerificationService are injected through the constructor.
 * ISP: only the write side of the transactions (TransactionWriter) is needed here.
 */
public class FuelIssueService {
    private final RequestRepository requestRepository;
    private final TransactionWriter transactionWriter;
    private final VerificationService verificationService;

    public FuelIssueService(RequestRepository requestRepository, TransactionWriter transactionWriter,
                            VerificationService verificationService) {
        this.requestRepository = requestRepository;
        this.transactionWriter = transactionWriter;
        this.verificationService = verificationService;
    }

    /** UC-06: returns the failure messages; an empty list means verification passed. */
    public List<String> verifyRequest(FuelManager manager, String requestNumber) throws ValidationException {
        requirePermission(manager, "Verify Fuel Request");
        return verificationService.verifyRequest(findPendingRequest(requestNumber));
    }

    /** UC-05 + UC-08: verifies again, checks the quantity, saves the transaction, marks the request Issued. */
    public FuelTransaction issueFuel(FuelManager manager, String requestNumber, double issuedLitres)
            throws ValidationException {
        requirePermission(manager, "Issue Fuel");
        FuelRequest request = findPendingRequest(requestNumber);
        List<String> failures = verificationService.verifyRequest(request);
        if (!failures.isEmpty()) {
            throw new ValidationException("Verification FAILED, fuel cannot be issued:\n- "
                    + String.join("\n- ", failures) + "\nUse Reject Request instead.");
        }
        if (!(issuedLitres > 0 && issuedLitres <= request.getRequestedQuantityLitres())) {   // FR-08
            throw new ValidationException("Quantity issued must be above zero and not more than the requested "
                    + request.getRequestedQuantityLitres() + " L.");
        }
        FuelTransaction transaction = new FuelTransaction(transactionWriter.nextTransactionId(),
                request, issuedLitres, manager);
        if (!transactionWriter.saveIssuedTransaction(transaction)) {
            throw new ValidationException("Transaction not saved. The request stays Pending.");   // flow 8a
        }
        request.markIssued();
        return transaction;
    }

    /** UC-07: only a request that failed verification can be rejected, and a reason is required (FR-07). */
    public FuelRequest rejectRequest(FuelManager manager, String requestNumber, String reason)
            throws ValidationException {
        requirePermission(manager, "Reject Fuel Request");
        FuelRequest request = findPendingRequest(requestNumber);
        if (verificationService.verifyRequest(request).isEmpty()) {
            throw new ValidationException("Only a request that failed verification can be rejected.");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new ValidationException("A rejection reason is required.");
        }
        request.markRejected(reason.trim());
        return request;
    }

    private FuelRequest findPendingRequest(String requestNumber) throws ValidationException {
        String number = requestNumber == null ? "" : requestNumber.trim();
        if (number.isEmpty()) throw new ValidationException("Request number is required.");
        FuelRequest request = requestRepository.findByNumber(number);
        if (request == null) throw new ValidationException("Request not found: " + number);
        if (!request.isPending()) {
            throw new ValidationException("Request " + request.getRequestNumber() + " is already "
                    + request.getStatus() + ", only Pending requests can be processed.");
        }
        return request;
    }

    private void requirePermission(FuelManager manager, String action) throws ValidationException {
        if (manager == null || !manager.canPerform(action)) {
            throw new ValidationException("Not allowed: \"" + action + "\" needs a Fuel Manager.");
        }
    }
}
