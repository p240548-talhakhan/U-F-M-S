package repository;

import model.FuelTransaction;

/** Write side of the fuel transactions (ISP). Only the issuing code needs it. No delete method (FR-09). */
public interface TransactionWriter {
    boolean saveIssuedTransaction(FuelTransaction transaction);
    String nextTransactionId();                    // the ID the next saved transaction will get
}
