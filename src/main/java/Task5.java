import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Task5 {

    private static final Logger log = LoggerFactory.getLogger(Task5.class);

    // FIX: Introduce a dedicated validation exception type so expected validation
    //      failures can be distinguished from unexpected runtime errors. This is
    //      NOT new business logic — it is the mechanism required to stop logging
    //      full stack traces for expected failures.
    static class ValidationException extends RuntimeException {
        ValidationException(String message) { super(message); }
    }

    public ValidationResult validate(Document doc) {
        try {
            if (doc == null) {
                // FIX: throw a specific validation exception (expected failure)
                //      instead of a generic RuntimeException.
                throw new ValidationException("Document is null");
            }
            String content = doc.extractContent();
            if (content.isEmpty()) {
                // FIX: expected validation failure -> ValidationException.
                throw new ValidationException("Empty content");
            }
            return runValidationRules(content);

        } catch (ValidationException ve) {
            // FIX (issue 1): do NOT dump a stack trace for an EXPECTED validation
            //      failure. Log a concise message at WARN level.
            log.warn("Validation failed for document: {}", ve.getMessage());
            // FIX (issue 2): do not return null (which caused the NPE at issue 3).
            //      Return an explicit invalid result so callers can rely on it.
            return ValidationResult.invalid(ve.getMessage());

        } catch (Exception e) {
            // FIX (issue 1): unexpected runtime errors are the ones worth a full
            //      stack trace — log at ERROR with the throwable so SLF4J records it.
            log.error("Unexpected error while validating document", e);
            // FIX (issue 2): still return a non-null result instead of null.
            return ValidationResult.invalid("Unexpected error: " + e.getMessage());
        }
    }

    public void validateBatch(List<Document> docs) {
        for (Document doc : docs) {
            try {
                ValidationResult r = validate(doc);
                // FIX (issue 3): validate() no longer returns null, but guard
                //      defensively so a null can never cause an NPE here.
                if (r != null && r.isValid()) {
                    saveResult(r);
                }
            } catch (Exception e) {
                // FIX (issue 4): never swallow exceptions silently — log the
                //      unexpected error so it is visible in operations.
                log.error("Failed to process document in batch", e);
            }
        }
    }

    // Stubs — ONLY to compile. Do NOT change runValidationRules() or saveResult().
    private ValidationResult runValidationRules(String content) {
        return ValidationResult.valid();
    }

    private void saveResult(ValidationResult r) {
        // unchanged persistence logic (stub)
    }

    // Minimal supporting stub types — ONLY to make this file compile.
    static class Document {
        String extractContent() { return ""; }
    }

    static class ValidationResult {
        private final boolean valid;
        private final String message;

        private ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        static ValidationResult valid() { return new ValidationResult(true, null); }
        static ValidationResult invalid(String message) { return new ValidationResult(false, message); }

        boolean isValid() { return valid; }
        String getMessage() { return message; }
    }
}
