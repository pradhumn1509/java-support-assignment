# Task 2 — ConcurrentModificationException Analysis

## 1. What is the exact cause of `ConcurrentModificationException` in Java?

Java's collections (e.g. `ArrayList`) are **fail-fast**. Each collection keeps an internal
`modCount` that is incremented on every structural modification (add/remove that changes the
size). When you obtain an `Iterator` (which the enhanced `for-each` loop does under the hood),
the iterator snapshots that value into `expectedModCount`. On every `next()` call the iterator
runs `checkForComodification()`, which compares `modCount` to `expectedModCount`.

If the underlying list is **structurally modified while it is being iterated by any means other
than the iterator's own `remove()`/`add()`** (for example, calling `list.add(...)` or
`list.remove(...)` directly inside the loop), the two counters diverge and the next `next()`
throws `ConcurrentModificationException`. It is not strictly about multiple threads — a single
thread mutating a list during its own iteration triggers it too; concurrent access from another
thread just makes it more likely and intermittent under load, matching the peak-load symptom.

## 2. What code pattern at line 142 most likely triggered this error?

Removing (or adding) elements directly on the list while iterating it with a for-each loop —
a filter written like this:

```java
for (Transaction t : transactions) {          // line 142 — iterator.next()
    if (!isValid(t)) {
        transactions.remove(t);               // structural modification during iteration
    }
}
```

The stack trace confirms it: the exception is thrown from `ArrayList$Itr.next()` via
`checkForComodification()`, which is exactly the fail-fast check firing because
`transactions.remove(...)` (or an `add`) mutated the same list the loop is iterating.
Under concurrent peak load, a shared `transactions` list mutated by another request thread
produces the same intermittent failure.

## 3. Minimal code change (one or two lines) that resolves this safely

**Option A — use the iterator's own `remove()` (best when the list itself must be mutated):**

```java
Iterator<Transaction> it = transactions.iterator();
while (it.hasNext()) {
    if (!isValid(it.next())) {
        it.remove();          // safe: updates expectedModCount too
    }
}
```

**Option B — one-liner using `removeIf` (Java 8+, cleanest minimal change):**

```java
transactions.removeIf(t -> !isValid(t));
```

`removeIf` mutates through the iterator internally, so it never trips the fail-fast check.
If the list is shared across request threads, also guard with synchronization or use a
concurrent/copy-on-write collection so no other thread mutates it mid-iteration.
