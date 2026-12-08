package com.mergesort.visualization;

public class SortEvent {

    public enum EventType {
        SPLIT,
        MERGE
    }

    private final EventType type;
    private final int left;
    private final int middle;
    private final int right;
    private final int[] arrayState;

    public SortEvent(
            EventType type,
            int left,
            int middle,
            int right,
            int[] arrayState) {
        this.type = type;
        this.left = left;
        this.middle = middle;
        this.right = right;
        this.arrayState = arrayState.clone();
    }

    public EventType getType() {
        return type;
    }

    public int getLeft() {
        return left;
    }

    public int getMiddle() {
        return middle;
    }

    public int getRight() {
        return right;
    }

    public int[] getArrayState() {
        return arrayState.clone();
    }
}
