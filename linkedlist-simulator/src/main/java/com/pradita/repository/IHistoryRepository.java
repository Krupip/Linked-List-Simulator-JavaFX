package com.pradita.repository;

import com.pradita.model.HistoryEntry;

import java.util.List;

/**
 * Interface untuk operasi penyimpanan history.
 * SOLID: Interface Segregation Principle (ISP) — klien hanya bergantung pada method yang mereka gunakan.
 * SOLID: Dependency Inversion Principle (DIP) — modul tingkat tinggi bergantung pada abstraksi ini.
 */
public interface IHistoryRepository {

    /**
     * Menyimpan entri history baru ke database.
     */
    void save(HistoryEntry entry);

    /**
     * Mengembalikan semua entri history diurutkan berdasarkan timestamp (ascending).
     */
    List<HistoryEntry> findAll();

    /**
     * Menghapus semua entri history dari database.
     */
    void deleteAll();
}
