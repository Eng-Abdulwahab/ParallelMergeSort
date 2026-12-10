package com.mergesort.benchmark;

import com.mergesort.algorithms.ParallelMergeSort;
import com.mergesort.algorithms.SequentialMergeSort;

import java.util.Arrays;
import java.util.function.Consumer;

public class BenchmarkRunner {

    private static final int WARMUP_RUNS = 1;
    private static final int MEASURED_RUNS = 3;
    private static final int THRESHOLD = ParallelMergeSort.DEFAULT_THRESHOLD;

    private final SequentialMergeSort sequentialSorter = new SequentialMergeSort();
    private final ParallelMergeSort parallelSorter = new ParallelMergeSort(THRESHOLD);

    private record Measurement(double medianMilliseconds, boolean correct) {}

    public String runBenchmark(int[] input) {
        int[] originalInput = input == null ? new int[0] : input.clone();

        int[] expected = originalInput.clone();
        Arrays.sort(expected);

        StringBuilder report = new StringBuilder();
        report.append("PERFORMANCE RESULTS\n");
        report.append("==============================\n\n");
        report.append("Array size: ").append(originalInput.length).append("\n");
        report.append("Warmup runs: ").append(WARMUP_RUNS).append("\n");
        report.append("Measured runs: ").append(MEASURED_RUNS).append("\n");
        report.append("Parallel threshold: ").append(THRESHOLD).append("\n\n");
        report.append("All algorithms use the SAME input array.\n");
        report.append("Times are median milliseconds.\n");
        report.append("Parallel sort uses ForkJoinPool.commonPool().\n\n");

        Measurement sequential = measure(originalInput, expected, sequentialSorter::sort);
        Measurement parallel = measure(originalInput, expected, parallelSorter::sort);
        Measurement javaSort = measure(originalInput, expected, Arrays::sort);
        Measurement javaParallel = measure(originalInput, expected, Arrays::parallelSort);

        appendResult(report, "Sequential Merge Sort", sequential);
        appendResult(report, "Parallel Merge Sort", parallel);
        appendResult(report, "Arrays.sort()", javaSort);
        appendResult(report, "Arrays.parallelSort()", javaParallel);

        double speedup = parallel.medianMilliseconds() == 0
                ? 0
                : sequential.medianMilliseconds() / parallel.medianMilliseconds();

        report.append("\nParallel speedup: ")
                .append(String.format("%.2fx", speedup))
                .append("\n");

        boolean allCorrect = sequential.correct()
                && parallel.correct()
                && javaSort.correct()
                && javaParallel.correct();

        report.append("\nCorrectness: ")
                .append(allCorrect ? "ALL TESTS PASSED" : "ERROR DETECTED");

        report.append("\n\nInput preview: ");
        report.append(formatPreview(originalInput));

        return report.toString();
    }

    private Measurement measure(
            int[] input,
            int[] expected,
            Consumer<int[]> operation
    ) {
        for (int i = 0; i < WARMUP_RUNS; i++) {
            int[] warmup = input.clone();
            operation.accept(warmup);
        }

        long[] times = new long[MEASURED_RUNS];
        boolean correct = true;

        for (int i = 0; i < MEASURED_RUNS; i++) {
            int[] workingArray = input.clone();

            long start = System.nanoTime();
            operation.accept(workingArray);
            long end = System.nanoTime();

            times[i] = end - start;

            if (!Arrays.equals(workingArray, expected)) {
                correct = false;
            }
        }

        Arrays.sort(times);
        double medianMilliseconds = times[times.length / 2] / 1_000_000.0;

        return new Measurement(medianMilliseconds, correct);
    }

    private void appendResult(
            StringBuilder report,
            String name,
            Measurement measurement
    ) {
        report.append(String.format(
                "%-25s %10.3f ms   %s%n",
                name,
                measurement.medianMilliseconds(),
                measurement.correct() ? "PASS" : "FAIL"
        ));
    }

    private String formatPreview(int[] array) {
        StringBuilder result = new StringBuilder("[");
        int count = Math.min(array.length, 12);

        for (int i = 0; i < count; i++) {
            result.append(array[i]);
            if (i < count - 1) {
                result.append(", ");
            }
        }

        if (array.length > count) {
            result.append(", ...");
        }

        result.append("]");
        return result.toString();
    }
}
