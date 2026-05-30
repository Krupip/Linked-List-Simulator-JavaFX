package com.pradita.repository;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.pradita.model.HistoryEntry;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi konkret dari IHistoryRepository menggunakan ORM ORMLite.
 * Melakukan operasi CRUD pada tabel history_entries di SQLite.
 *
 * SOLID: Single Responsibility — hanya menangani penyimpanan history.
 * SOLID: Liskov Substitution — dapat diganti dengan implementasi IHistoryRepository lainnya.
 */
public class HistoryRepository implements IHistoryRepository {

    private final Dao<HistoryEntry, Integer> historyDao;

    /**
     * Membuat repository dengan mendapatkan DAO dari Singleton DatabaseConfig.
     *
     * @throws SQLException jika pembuatan DAO gagal
     */
    public HistoryRepository() throws SQLException {
        this.historyDao = DaoManager.createDao(
                DatabaseConfig.getInstance().getConnectionSource(),
                HistoryEntry.class
        );
    }

    @Override
    public void save(HistoryEntry entry) {
        try {
            historyDao.create(entry);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<HistoryEntry> findAll() {
        try {
            return historyDao.queryBuilder()
                    .orderBy("timestamp", true)
                    .query();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    public void deleteAll() {
        try {
            historyDao.deleteBuilder().delete();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
