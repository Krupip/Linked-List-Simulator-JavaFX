package com.pradita.model;

/**
 * Merepresentasikan satu node di dalam linked list.
 * Setiap node menyimpan nilai integer dan referensi ke node berikutnya.
 */
public class Node {
    private int value;
    private Node next;

    public Node(int value) {
        this.value = value;
        this.next = null;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public Node getNext() {
        return next;
    }

    public void setNext(Node next) {
        this.next = next;
    }
}
