package com.pradita.service;

import com.pradita.model.Node;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

/**
 * Logika inti linked list dengan notifikasi pola Observer.
 *
 * Pola Behavioral: Observer — memicu event perubahan properti kapanpun
 * linked list bermutasi sehingga controller dapat memperbarui UI dan mencatat history.
 *
 * SOLID: Single Responsibility — hanya mengelola operasi struktur data linked list.
 */
public class LinkedListService implements ILinkedListService {

    private Node head;
    private int size;
    private final PropertyChangeSupport support;

    public LinkedListService() {
        this.head = null;
        this.size = 0;
        this.support = new PropertyChangeSupport(this);
    }

    // ==================== Observer Pattern ====================

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }

    /**
     * Memicu event perubahan properti ke semua listener yang terdaftar.
     *
     * @param operation nama operasi (contoh: "INSERT_FIRST")
     * @param description deskripsi yang dapat dibaca manusia tentang apa yang terjadi
     */
    private void fireChange(String operation, String description) {
        support.firePropertyChange(operation, null, description);
    }

    // ==================== Insertion ====================

    @Override
    public void insertFirst(int value) {
        Node newNode = new Node(value);
        newNode.setNext(head);
        head = newNode;
        size++;
        fireChange("INSERT_FIRST", "Inserted value " + value + " at the beginning");
    }

    @Override
    public void insertLast(int value) {
        Node newNode = new Node(value);
        if (head == null) {
            head = newNode;
        } else {
            Node current = head;
            while (current.getNext() != null) {
                current = current.getNext();
            }
            current.setNext(newNode);
        }
        size++;
        fireChange("INSERT_LAST", "Inserted value " + value + " at the end");
    }

    @Override
    public void insertAt(int value, int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        if (index == 0) {
            insertFirst(value);
            return;
        }
        if (index == size) {
            insertLast(value);
            return;
        }
        Node newNode = new Node(value);
        Node current = head;
        for (int i = 0; i < index - 1; i++) {
            current = current.getNext();
        }
        newNode.setNext(current.getNext());
        current.setNext(newNode);
        size++;
        fireChange("INSERT_AT", "Inserted value " + value + " at index " + index);
    }

    // ==================== Deletion ====================

    @Override
    public int deleteFirst() {
        if (head == null) {
            throw new IllegalStateException("Cannot delete from an empty list");
        }
        int removed = head.getValue();
        head = head.getNext();
        size--;
        fireChange("DELETE_FIRST", "Deleted value " + removed + " from the beginning");
        return removed;
    }

    @Override
    public int deleteLast() {
        if (head == null) {
            throw new IllegalStateException("Cannot delete from an empty list");
        }
        int removed;
        if (head.getNext() == null) {
            removed = head.getValue();
            head = null;
        } else {
            Node current = head;
            while (current.getNext().getNext() != null) {
                current = current.getNext();
            }
            removed = current.getNext().getValue();
            current.setNext(null);
        }
        size--;
        fireChange("DELETE_LAST", "Deleted value " + removed + " from the end");
        return removed;
    }

    @Override
    public int deleteAt(int index) {
        if (head == null) {
            throw new IllegalStateException("Cannot delete from an empty list");
        }
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        if (index == 0) {
            return deleteFirst();
        }
        Node current = head;
        for (int i = 0; i < index - 1; i++) {
            current = current.getNext();
        }
        int removed = current.getNext().getValue();
        current.setNext(current.getNext().getNext());
        size--;
        fireChange("DELETE_AT", "Deleted value " + removed + " at index " + index);
        return removed;
    }

    @Override
    public void deleteAll() {
        head = null;
        size = 0;
        fireChange("DELETE_ALL", "Deleted all nodes from the list");
    }

    // ==================== Update ====================

    @Override
    public boolean update(int index, int newValue) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        Node current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }
        int oldValue = current.getValue();
        current.setValue(newValue);
        fireChange("UPDATE", "Updated index " + index + " from " + oldValue + " to " + newValue);
        return true;
    }

    // ==================== Search ====================

    @Override
    public int search(int value) {
        Node current = head;
        int index = 0;
        while (current != null) {
            if (current.getValue() == value) {
                fireChange("SEARCH", "Found value " + value + " at index " + index);
                return index;
            }
            current = current.getNext();
            index++;
        }
        fireChange("SEARCH", "Value " + value + " not found in the list");
        return -1;
    }

    // ==================== Utility ====================

    @Override
    public List<Integer> toList() {
        List<Integer> list = new ArrayList<>();
        Node current = head;
        while (current != null) {
            list.add(current.getValue());
            current = current.getNext();
        }
        return list;
    }

    @Override
    public int size() {
        return size;
    }
}
