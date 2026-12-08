package com.freschesolutions.w1_quiz.arrays;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public abstract class AbstractArray<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    protected final List<T> elements = new ArrayList<>();

    /**
     * Guards every read and write below. The array is a @SessionScope bean. A single user
     * session can still issue concurrent requests against it (a double-clicked button, multiple
     * browser tabs, an in-flight Reload overlapping a new request). Without this lock, the plain
     * ArrayList backing {@code elements} is not safe under concurrent structural modification, and
     * check-then-act sequences (see {@link #addIfAbsent}) can race and silently lose updates.
     */
    private final Object lock = new Object();

    /**
     * Sort order matching the Synon array's declared key SEQUENCE, set once by the generated
     * subclass constructor via {@link #setSequencing}. Null means no declared key order, so reads
     * fall back to insertion order.
     */
    private Comparator<T> sequencing;

    /**
     * Establishes the sort order used by every read method below. Called once from the generated
     * subclass constructor with a comparator built from the array's key field(s) in ascending
     * SEQUENCE order.
     */
    protected void setSequencing(Comparator<T> sequencing) {
        this.sequencing = sequencing;
    }

    private List<T> ordered(List<T> source) {
        if (sequencing == null) {
            return source;
        }
        source.sort(sequencing);
        return source;
    }

    // ── Write ──────────────────────────────────────────────────────

    public void add(T element) {
        synchronized (lock) {
            elements.add(element);
        }
    }

    public void addAll(Collection<T> items) {
        synchronized (lock) {
            elements.addAll(items);
        }
    }

    /**
     * Atomically adds the element produced by {@code factory} only if no existing element matches
     * {@code matcher}. Use this instead of a separate findFirst()/add() pair for "create if absent"
     * logic — that pattern is a check-then-act race under concurrent access, since two threads can
     * both observe "not found" before either one adds.
     */
    public boolean addIfAbsent(Predicate<T> matcher, Supplier<T> factory) {
        synchronized (lock) {
            if (elements.stream().anyMatch(matcher)) {
                return false;
            }
            elements.add(factory.get());
            return true;
        }
    }

    public boolean update(Predicate<T> matcher, T updated) {
        synchronized (lock) {
            for (int i = 0; i < elements.size(); i++) {
                if (matcher.test(elements.get(i))) {
                    elements.set(i, updated);
                    return true;
                }
            }
            return false;
        }
    }

    public void removeIf(Predicate<T> predicate) {
        synchronized (lock) {
            elements.removeIf(predicate);
        }
    }

    public void clear() {
        synchronized (lock) {
            elements.clear();
        }
    }

    // ── Read ───────────────────────────────────────────────────────

    public List<T> getAll() {
        synchronized (lock) {
            // Snapshot copy, not a live view — the view would still race with concurrent writers
            // after the lock is released.
            return Collections.unmodifiableList(ordered(new ArrayList<>(elements)));
        }
    }

    public boolean isEmpty() {
        synchronized (lock) {
            return elements.isEmpty();
        }
    }

    public int size() {
        synchronized (lock) {
            return elements.size();
        }
    }

    public Optional<T> findFirst(Predicate<T> p) {
        synchronized (lock) {
            return ordered(elements.stream().filter(p).collect(Collectors.toList())).stream()
                    .findFirst();
        }
    }

    public List<T> findAll(Predicate<T> p) {
        synchronized (lock) {
            return ordered(elements.stream().filter(p).collect(Collectors.toList()));
        }
    }

    public <F> Optional<T> findFirstBy(Function<T, F> field, F value) {
        return findFirst(e -> keyEquals(field.apply(e), value));
    }

    public <F> List<T> findAllBy(Function<T, F> field, F value) {
        return findAll(e -> keyEquals(field.apply(e), value));
    }

    /**
     * Compares two key values for equality, trimming both sides when they are Strings. RPG/DB2
     * CHAR fields are fixed-width and space-padded. A key value read from the database and a
     * key value supplied by a caller (e.g., a web request) may differ only in trailing whitespace —
     * a plain Objects.equals() would wrongly report "not found" in that case.
     */
    protected static boolean keyEquals(Object a, Object b) {
        if (a instanceof String && b instanceof String) {
            return ((String) a).trim().equals(((String) b).trim());
        }
        return Objects.equals(a, b);
    }
}
