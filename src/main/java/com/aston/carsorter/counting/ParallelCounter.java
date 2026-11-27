package com.aston.carsorter.counting;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Predicate;

import com.aston.carsorter.collection.CustomList;

public final class ParallelCounter {

    private final int threads;

    public ParallelCounter(int threads) {
        if (threads < 1) {
            throw new IllegalArgumentException("Число потоков должно быть больше 0: " + threads);
        }
        this.threads = threads;
    }

    public <T> int count(List<? extends T> items, T element) {
        return countMatching(items, item -> Objects.equals(item, element));
    }

    public <T> int countMatching(List<? extends T> items, Predicate<? super T> matcher) {
        Objects.requireNonNull(items, "items");
        Objects.requireNonNull(matcher, "matcher");
        int size = items.size();
        if (size == 0) {
            return 0;
        }

        int parts = Math.min(threads, size);
        List<Callable<Integer>> tasks = new CustomList<>();
        for (int part = 0; part < parts; part++) {
            int from = bound(size, parts, part);
            int to = bound(size, parts, part + 1);
            tasks.add(() -> countRange(items, matcher, from, to));
        }

        try (ExecutorService executor = Executors.newFixedThreadPool(
                parts, Thread.ofPlatform().name("counter-", 1).daemon().factory())) {
            try {
                List<Future<Integer>> futures = executor.invokeAll(tasks);
                int total = 0;
                for (Future<Integer> future : futures) {
                    total += future.get();
                }
                return total;
            } catch (InterruptedException exception) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
                throw new CancellationException("Подсчёт прерван");
            } catch (ExecutionException exception) {
                throw unwrap(exception);
            }
        }
    }

    private static int bound(int size, int parts, int part) {
        return (int) ((long) size * part / parts);
    }

    private static <T> int countRange(List<? extends T> items, Predicate<? super T> matcher, int from, int to) {
        int matches = 0;
        for (int index = from; index < to; index++) {
            if (matcher.test(items.get(index))) {
                matches++;
            }
        }
        return matches;
    }

    private static RuntimeException unwrap(ExecutionException e) {
        return switch (e.getCause()) {
            case RuntimeException runtime ->
                runtime;
            case Error error ->
                throw error;
            case null, default ->
                new IllegalStateException(e.getCause());
        };
    }
}
