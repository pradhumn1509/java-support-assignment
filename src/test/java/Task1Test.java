import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Bonus: reproduces the three Task 1 defects and asserts the fix passes.
 *   - null dueDate (restructured account) previously threw NullPointerException
 *   - null result list previously threw NPE on add() / returned null
 *   - zero-balance overdue accounts must be excluded
 */
public class Task1Test {

    private Task1.LoanAccount account(Date dueDate, double balance, String id) throws Exception {
        Task1.LoanAccount a = new Task1.LoanAccount();
        set(a, "dueDate", dueDate);
        set(a, "outstandingBalance", balance);
        set(a, "accountId", id);
        return a;
    }

    private void set(Object target, String field, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(field);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void includesOverdueWithBalanceAndSurvivesNullDueDateAndZeroBalance() throws Exception {
        Date past = new Date(System.currentTimeMillis() - 86_400_000L);   // yesterday
        Date future = new Date(System.currentTimeMillis() + 86_400_000L); // tomorrow

        Task1.LoanAccount overdue      = account(past, 500.0, "A1");   // should be included
        Task1.LoanAccount restructured = account(null, 900.0, "A2");   // null dueDate -> must NOT throw
        Task1.LoanAccount zeroBalance  = account(past, 0.0, "A3");     // overdue but paid -> excluded
        Task1.LoanAccount notYetDue    = account(future, 300.0, "A4"); // not overdue -> excluded

        List<Task1.LoanAccount> input = Arrays.asList(overdue, restructured, zeroBalance, notYetDue);

        List<Task1.LoanAccount> result = new Task1().getOverdueLoans(input);

        assertNotNull(result, "result must never be null");
        assertEquals(1, result.size(), "only the overdue, positive-balance account qualifies");
        assertTrue(result.contains(overdue));
    }

    @Test
    void nullInputListReturnsEmptyNotNpe() {
        List<Task1.LoanAccount> result = new Task1().getOverdueLoans(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
