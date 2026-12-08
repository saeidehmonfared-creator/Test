package com.freschesolutions.w1_quiz.arrays;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Job/request-scoped registry for non-interactive-program Synon arrays. Returns the same
 * instance for every call within the current execution (thread), creating it lazily on first
 * use — mirroring how a Synon array stays alive for the life of a job run regardless of how
 * many times the owning program is called within it. Cleared by the config package's
 * request-context cleanup filter at the end of each request.
 */
public final class ArrayExecutionContext {

    private static final ThreadLocal<Map<Class<?>, Object>> ARRAYS = ThreadLocal.withInitial(HashMap::new);

    private ArrayExecutionContext() {}

    @SuppressWarnings("unchecked")
    public static <T> T getOrCreate(Class<T> arrayType, Supplier<T> factory) {
        return (T) ARRAYS.get().computeIfAbsent(arrayType, ignored -> factory.get());
    }

    public static void clear() {
        ARRAYS.remove();
    }
}
