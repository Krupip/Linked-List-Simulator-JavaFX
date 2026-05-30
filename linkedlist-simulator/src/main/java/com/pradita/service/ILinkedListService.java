package com.pradita.service;

import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * Interface untuk operasi linked list.
 * SOLID: Interface Segregation Principle (ISP) — kontrak yang terfokus untuk logika linked list.
 * SOLID: Dependency Inversion Principle (DIP) — controller bergantung pada abstraksi ini.
 */
public interface ILinkedListService {

    // ===== Insertion =====
    void insertFirst(int value);
    void insertLast(int value);
    void insertAt(int value, int index);

    // ===== Deletion =====
    int deleteFirst();
    int deleteLast();
    int deleteAt(int index);
    void deleteAll();

    // ===== Update =====
    boolean update(int index, int newValue);

    // ===== Search =====
    int search(int value);

    // ===== Utility =====
    List<Integer> toList();
    int size();

    // ===== Observer Pattern =====
    void addPropertyChangeListener(PropertyChangeListener listener);
    void removePropertyChangeListener(PropertyChangeListener listener);
}
