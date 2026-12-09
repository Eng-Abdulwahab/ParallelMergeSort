package com.mergesort.algorithms;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

public class ParallelMergeSort {

    public static final int DEFAULT_THRESHOLD = 1000;

    private final int threshold;

    public ParallelMergeSort() {
        this(DEFAULT_THRESHOLD);
    }

    public ParallelMergeSort(int threshold) {
        if (threshold < 1) {
            throw new IllegalArgumentException(
                    "Threshold must be greater than zero."
            );
        }

        this.threshold = threshold;
    }

    public void sort(int[] array) {
        if (array == null || array.length <= 1) {
            return;
        }

        int[] temp = new int[array.length];

        ForkJoinPool.commonPool().invoke(
                new MergeSortTask(array, temp, 0, array.length - 1, threshold)
        );
    }

    private static class MergeSortTask extends RecursiveAction {

        private final int[] array;
        private final int[] temp;
        private final int left;
        private final int right;
        private final int threshold;

        MergeSortTask(
                int[] array,
                int[] temp,
                int left,
                int right,
                int threshold
        ) {
            this.array = array;
            this.temp = temp;
            this.left = left;
            this.right = right;
            this.threshold = threshold;
        }

        @Override
        protected void compute() {
            if (right - left + 1 <= threshold) {
                MergeUtils.mergeSort(array, temp, left, right);
                return;
            }

            int middle = left + (right - left) / 2;

            invokeAll(
                    new MergeSortTask(array, temp, left, middle, threshold),
                    new MergeSortTask(array, temp, middle + 1, right, threshold)
            );

            MergeUtils.merge(array, temp, left, middle, right);
        }
    }
}
