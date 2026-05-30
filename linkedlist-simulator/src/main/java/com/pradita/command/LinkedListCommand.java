package com.pradita.command;

/**
 * Interface Pola Command — membungkus operasi linked list sebagai sebuah objek.
 * Pola Behavioral: Command
 *
 * Setiap command konkret membungkus operasi spesifik (insert, delete, dll.)
 * beserta parameternya, memungkinkan eksekusi yang seragam dan deskripsi untuk log history.
 */
public interface LinkedListCommand {

    /**
     * Mengeksekusi operasi yang dibungkus.
     */
    void execute();

    /**
     * Mengembalikan deskripsi operasi yang dapat dibaca untuk pencatatan history.
     */
    String getDescription();
}
