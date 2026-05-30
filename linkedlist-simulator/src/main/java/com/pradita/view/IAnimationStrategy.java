package com.pradita.view;

import javafx.scene.layout.HBox;

/**
 * Interface Pola Strategy untuk animasi operasi linked list.
 * Pola Behavioral: Strategy
 *
 * Setiap strategi konkret mendefinisikan gaya animasi yang berbeda
 * (insert, delete, search, update) yang dimainkan di area display.
 */
public interface IAnimationStrategy {

    /**
     * Memainkan animasi pada area display yang diberikan.
     *
     * @param displayArea HBox yang berisi visualisasi node
     * @param targetIndex indeks node yang akan dianimasikan (-1 jika tidak berlaku)
     * @param onFinished  callback yang dijalankan setelah animasi selesai
     */
    void animate(HBox displayArea, int targetIndex, Runnable onFinished);
}
