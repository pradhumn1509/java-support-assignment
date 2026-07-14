# Java Support-Role Technical Assignment

Bug-fixing / maintenance solutions for Tasks 1–5. All changes are minimal and surgical;
every fix is annotated inline with a `// FIX:` comment, and all original comments are preserved.

## Layout

```
src/main/java/Task1.java      Task 1 — getOverdueLoans (NPE + zero-balance + null-result fixes)
src/main/java/Task3.java      Task 3 — thread-safe processedCount (AtomicInteger)
src/main/java/Task4.java      Task 4 — resource leak fixed with try-with-resources
src/main/java/Task5.java      Task 5 — DocumentValidator (all four issues) with SLF4J
src/test/java/Task1Test.java  Bonus — JUnit 5 test reproducing the Task 1 bug
ANALYSIS.md                   Task 2 — written answers to the three questions
```

Task 2 is analysis-only and lives in `ANALYSIS.md`.

## Build & test

```bash
mvn clean test
```

Requires JDK 17+ and Maven. SLF4J and JUnit 5 are pulled in automatically via `pom.xml`.

## Fixes at a glance

| Task | Defect(s) fixed |
|------|-----------------|
| 1 | `result` initialized to `null` (NPE on `add`, returned null); `dueDate` null NPE for restructured accounts; zero-balance accounts correctly excluded; null input list guarded |
| 2 | Fail-fast `modCount` explanation; `list.remove()` inside for-each identified; fix via `Iterator.remove()` / `removeIf` |
| 3 | Non-atomic `processedCount++` → `AtomicInteger.incrementAndGet()` (threading, pool size, `processRecord()` unchanged) |
| 4 | Unclosed `Connection`/`PreparedStatement`/`ResultSet` → try-with-resources, closure order `ResultSet → PreparedStatement → Connection` |
| 5 | `printStackTrace()` → SLF4J warn/error; `return null` → explicit invalid result; NPE guard on batch result; silent catch now logged; expected vs unexpected failures distinguished |
