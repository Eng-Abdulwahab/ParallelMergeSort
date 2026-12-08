package com.mergesort.algorithms;

import com.mergesort.visualization.SortEvent;

import java.util.ArrayList;
import java.util.List;

public class SequentialMergeSort {

    public void sort(int[] array) {
        if (array == null || array.length <= 1) {
            return;
        }

        int[] temp = new int[array.length];
        MergeUtils.mergeSort(array, temp, 0, array.length - 1);
    }

    public List<SortEvent> createTrace(int[] input) {
        List<SortEvent> events = new ArrayList<>();

        if (input == null || input.length <= 1) {
            return events;
        }

        int[] array = input.clone();
        int[] temp = new int[array.length];

        traceSort(array, temp, 0, array.length - 1, events);

        return events;
    }

    private void traceSort(
            int[] array,
            int[] temp,
            int left,
            int right,
            List<SortEvent> events
    ) {
        if (left >= right) {
            return;
        }

        int middle = left + (right - left) / 2;

        events.add(new SortEvent(
                SortEvent.EventType.SPLIT,
                left,
                middle,
                right,
                array
        ));

        traceSort(array, temp, left, middle, events);
        traceSort(array, temp, middle + 1, right, events);

        MergeUtils.merge(array, temp, left, middle, right);

        events.add(new SortEvent(
                SortEvent.EventType.MERGE,
                left,
                middle,
                right,
                array
        ));
    }
}
