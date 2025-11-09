package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class ParallelMonteCarloPi {

    private static final long TOTAL_ITERATIONS = 1_000_000_000L;

    public static void main(String[] args) {
        int numThreads;
        try {
            numThreads = Integer.parseInt(args[0]);
            if (numThreads <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            System.err.println("Error: Number of threads must be a positive integer");
            System.exit(1);
            return;
        }

        long startTime = System.nanoTime();
        double pi = calculatePi(numThreads);
        long endTime = System.nanoTime();

        double timeMs = (endTime - startTime) / 1_000_000.0;

        System.out.printf("PI is %.5f\n", pi);
        System.out.printf("THREADS %d\n", numThreads);
        System.out.printf("ITERATIONS %,d\n", TOTAL_ITERATIONS);
        System.out.printf("TIME %.2fms\n", timeMs);
    }

    private static double calculatePi(int numThreads) {
        AtomicLong circleCount = new AtomicLong(0);

        long iterationsPerThread = TOTAL_ITERATIONS / numThreads;
        long remainingIterations = TOTAL_ITERATIONS % numThreads;

        try (ExecutorService executor = Executors.newFixedThreadPool(numThreads)) {
            List<Future<?>> futures = new ArrayList<>();

            for (int i = 0; i < numThreads; i++) {
                long iterations = iterationsPerThread;
                if (i == numThreads - 1) {
                    iterations += remainingIterations;
                }

                final long threadIterations = iterations;
                Future<?> future = executor.submit(() -> {
                    long localCount = computeCirclePoints(threadIterations);
                    circleCount.addAndGet(localCount);
                });

                futures.add(future);
            }

            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (InterruptedException | ExecutionException e) {
                    e.printStackTrace();
                }
            }

            executor.shutdown();
        }

        return 4.0 * circleCount.get() / TOTAL_ITERATIONS;
    }

    private static long computeCirclePoints(long iterations) {
        Random random = new Random();
        long count = 0;

        for (long i = 0; i < iterations; i++) {
            double x = random.nextDouble();
            double y = random.nextDouble();

            if (x * x + y * y <= 1.0) {
                count++;
            }
        }

        return count;
    }
}