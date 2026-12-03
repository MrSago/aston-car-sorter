package com.aston.carsorter.counting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.collection.CustomList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class ParallelCounterTest {
    @Test
    void countsElementsIncludingNull() {
        ParallelCounter counter = new ParallelCounter(3);
        assertEquals(3, counter.count(List.of("a", "b", "a", "c", "a"), "a"));
        assertEquals(0, counter.count(List.of("a", "b"), "c"));
        assertEquals(2, counter.count(Arrays.asList("a", null, "b", null), null));
    }

    @Test
    void emptyListReturnsZeroWithoutCallingMatcher() {
        ParallelCounter counter = new ParallelCounter(4);
        assertEquals(0, counter.count(List.<Integer>of(), 1));
        assertEquals(0, counter.countMatching(List.<Integer>of(), item -> {
            throw new AssertionError("предикат не должен вызываться");
        }));
    }

    @Test
    void countsMatchingItems() {
        assertEquals(2, new ParallelCounter(3).countMatching(List.of(1, 2, 3, 4, 5), value -> value % 2 == 0));
    }

    @Test
    void coversAllRangesForDifferentSizesAndThreadCounts() {
        Random random = new Random(151);
        for (int size = 0; size <= 40; size++) {
            CustomList<Integer> items = new CustomList<>();
            for (int index = 0; index < size; index++) {
                items.add(random.nextInt(5));
            }
            int expectedEqual = (int) items.stream().filter(value -> value == 2).count();
            int expectedEven =
                    (int) items.stream().filter(value -> value % 2 == 0).count();
            for (int threads : List.of(1, 2, 3, 4, 7, 16)) {
                ParallelCounter counter = new ParallelCounter(threads);
                assertEquals(expectedEqual, counter.count(items, 2), "size=" + size + ", threads=" + threads);
                assertEquals(
                        expectedEven,
                        counter.countMatching(items, value -> value % 2 == 0),
                        "size=" + size + ", threads=" + threads);
            }
        }
    }

    @Test
    void executesOnFourDistinctDaemonWorkers() {
        ParallelCounter counter = new ParallelCounter(7);
        CyclicBarrier barrier = new CyclicBarrier(4);
        Set<Thread> workers = ConcurrentHashMap.newKeySet();
        Thread caller = Thread.currentThread();

        assertEquals(4, counter.countMatching(List.of(1, 2, 3, 4), item -> {
            workers.add(Thread.currentThread());
            try {
                barrier.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException | BrokenBarrierException | TimeoutException exception) {
                throw new AssertionError(exception);
            }
            return true;
        }));

        assertEquals(4, workers.size());
        assertFalse(workers.contains(caller));
        assertTrue(workers.stream().allMatch(Thread::isDaemon));
    }

    @Test
    void propagatesOriginalRuntimeException() {
        IllegalStateException original = new IllegalStateException("ошибка предиката");
        IllegalStateException actual = assertThrows(
                IllegalStateException.class,
                () -> new ParallelCounter(2).countMatching(List.of(1), item -> {
                    throw original;
                }));
        assertSame(original, actual);
    }

    @Test
    void propagatesOriginalError() {
        AssertionError original = new AssertionError("ошибка предиката");
        AssertionError actual = assertThrows(
                AssertionError.class,
                () -> new ParallelCounter(2).countMatching(List.of(1), item -> {
                    throw original;
                }));
        assertSame(original, actual);
    }

    @Test
    void interruptionCancelsWorkAndRestoresFlag() throws InterruptedException {
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicReference<Throwable> thrown = new AtomicReference<>();
        AtomicReference<Boolean> interrupted = new AtomicReference<>();
        Thread caller = Thread.ofPlatform().daemon().start(() -> {
            try {
                new ParallelCounter(2).countMatching(List.of(1), item -> {
                    entered.countDown();
                    try {
                        release.await();
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                    }
                    return true;
                });
            } catch (Throwable exception) {
                thrown.set(exception);
            } finally {
                interrupted.set(Thread.currentThread().isInterrupted());
            }
        });

        try {
            assertTrue(entered.await(5, TimeUnit.SECONDS));
            caller.interrupt();
            caller.join(5_000);
            assertFalse(caller.isAlive());
            assertInstanceOf(java.util.concurrent.CancellationException.class, thrown.get());
            assertEquals("подсчёт прерван", thrown.get().getMessage());
            assertEquals(Boolean.TRUE, interrupted.get());
        } finally {
            release.countDown();
        }
    }

    @Test
    void rejectsInvalidThreadCounts() {
        assertEquals(
                "число потоков должно быть больше 0: 0",
                assertThrows(IllegalArgumentException.class, () -> new ParallelCounter(0))
                        .getMessage());
        assertEquals(
                "число потоков должно быть больше 0: -1",
                assertThrows(IllegalArgumentException.class, () -> new ParallelCounter(-1))
                        .getMessage());
    }

    @Test
    void rejectsNullArguments() {
        ParallelCounter counter = new ParallelCounter(1);
        assertEquals(
                "items",
                assertThrows(NullPointerException.class, () -> counter.count(null, 1))
                        .getMessage());
        assertEquals(
                "items",
                assertThrows(NullPointerException.class, () -> counter.countMatching(null, item -> true))
                        .getMessage());
        assertEquals(
                "matcher",
                assertThrows(NullPointerException.class, () -> counter.countMatching(List.<Integer>of(), null))
                        .getMessage());
    }

    @Test
    void concurrentCallsOnOneInstanceAreIndependent() throws InterruptedException {
        ParallelCounter counter = new ParallelCounter(1);
        CyclicBarrier barrier = new CyclicBarrier(2);
        List<Integer> results = new ArrayList<>(Arrays.asList(null, null));
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread first = concurrentCaller(counter, barrier, results, failure, 0, List.of(1));
        Thread second = concurrentCaller(counter, barrier, results, failure, 1, List.of(2));

        first.start();
        second.start();
        first.join(5_000);
        second.join(5_000);

        assertFalse(first.isAlive());
        assertFalse(second.isAlive());
        assertNull(failure.get());
        assertEquals(List.of(1, 0), results);
    }

    private static Thread concurrentCaller(
            ParallelCounter counter,
            CyclicBarrier barrier,
            List<Integer> results,
            AtomicReference<Throwable> failure,
            int position,
            List<Integer> items) {
        return Thread.ofPlatform().daemon().unstarted(() -> {
            try {
                int count = counter.countMatching(items, item -> {
                    try {
                        barrier.await(5, TimeUnit.SECONDS);
                    } catch (InterruptedException | BrokenBarrierException | TimeoutException exception) {
                        throw new AssertionError(exception);
                    }
                    return item == 1;
                });
                results.set(position, count);
            } catch (Throwable exception) {
                failure.set(exception);
            }
        });
    }
}
