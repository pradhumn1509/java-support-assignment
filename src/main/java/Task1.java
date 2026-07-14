import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Task1 {

    // FIX: (Defect 1) The original method initialized the result list to null,
    //      causing a NullPointerException on result.add(...) and returning null.
    //      Initialize it to a new ArrayList so it is always a usable, non-null
    //      collection.
    public List<LoanAccount> getOverdueLoans(List<LoanAccount> accounts) {
        List<LoanAccount> result = new ArrayList<>(); // FIX: was `null` -> NPE on add()

        // FIX: (Defect 2) Guard against a null input list to avoid NPE in the
        //      for-each loop when callers pass null.
        if (accounts == null) { // FIX: null-safe on the incoming list
            return result;
        }

        for (LoanAccount account : accounts) {
            // FIX: (Defect 3) dueDate may be null for restructured accounts, so
            //      account.getDueDate().before(...) threw a NullPointerException
            //      in production. Skip accounts with no due date (they are not
            //      overdue). This is the real production NPE.
            Date dueDate = account.getDueDate();
            if (dueDate != null && dueDate.before(new Date())) {
                // FIX: (Zero-balance correctness) With the result list now non-null,
                //      only accounts with a positive outstanding balance are
                //      included, so fully-paid (zero balance) accounts are
                //      correctly excluded.
                if (account.getOutstandingBalance() > 0) {
                    result.add(account);
                }
            }
        }
        return result;
    }

    // Minimal supporting stub type — ONLY to make this file compile.
    static class LoanAccount {
        private Date dueDate;               // may be null for restructured accounts
        private double outstandingBalance;
        private String accountId;           // always non-null

        public Date getDueDate() { return dueDate; }
        public double getOutstandingBalance() { return outstandingBalance; }
        public String getAccountId() { return accountId; }
    }
}
