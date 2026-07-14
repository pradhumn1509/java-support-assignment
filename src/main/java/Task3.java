import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Task3 {

    public static class BankStatementBatchProcessor {

        // FIX: (Root cause) `processedCount++` on a plain int is not atomic
        //      (read-modify-write), so concurrent worker threads lost updates and
        //      the final count was lower than the number of records processed.
        //      Replace the plain int with AtomicInteger for a thread-safe counter.
        //      Threading logic, pool size and processRecord() are unchanged.
        private final AtomicInteger processedCount = new AtomicInteger(0); // FIX: was `private int processedCount = 0;`

        public void process(List<StatementRecord> records) {
            ExecutorService executor = Executors.newFixedThreadPool(10);

            for (StatementRecord record : records) {
                executor.submit(() -> {
                    processRecord(record);
                    processedCount.incrementAndGet();   // FIX: atomic increment, was `processedCount++;`
                });
            }
            executor.shutdown();
            try {
                // FIX: awaitTermination throws InterruptedException (checked) which
                //      was unhandled; wrap so the file compiles without altering the
                //      threading logic.
                executor.awaitTermination(5, TimeUnit.MINUTES);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // FIX: preserve interrupt status
            }
        }

        public int getProcessedCount() {
            return processedCount.get(); // FIX: read the atomic value
        }

        // Stub — ONLY to compile. Do NOT change processRecord() (kept as no-op stub).
        private void processRecord(StatementRecord record) {
            // unchanged business logic (stub)
        }
    }

    // Minimal supporting stub type — ONLY to make this file compile.
    static class StatementRecord {
    }
}
