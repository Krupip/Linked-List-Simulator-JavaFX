package com.pradita.repository;

import com.j256.ormlite.jdbc.JdbcConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import com.pradita.model.HistoryEntry;

import java.sql.SQLException;

/**
 * Singleton — menyediakan satu koneksi database yang dibagikan untuk seluruh aplikasi.
 * Pola Creational: Singleton
 *
 * Mengelola koneksi SQLite melalui ConnectionSource dari ORMLite dan memastikan
 * tabel history_entries dibuat otomatis saat pertama kali digunakan.
 */
public class DatabaseConfig {

    private static final String DATABASE_URL = "jdbc:sqlite:linkedlist_sim.db";
    private static DatabaseConfig instance;
    private final ConnectionSource connectionSource;

    /**
     * Konstruktor privat — memaksakan pola Singleton.
     * Membuat koneksi JDBC dan menginisialisasi skema database.
     */
    private DatabaseConfig() throws SQLException {
        this.connectionSource = new JdbcConnectionSource(DATABASE_URL);
        TableUtils.createTableIfNotExists(connectionSource, HistoryEntry.class);
    }

    /**
     * Mengembalikan instance tunggal dari DatabaseConfig, membuatnya secara lazy jika diperlukan.
     *
     * @return instance singleton DatabaseConfig
     * @throws SQLException jika koneksi database tidak dapat dibuat
     */
    public static synchronized DatabaseConfig getInstance() throws SQLException {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    /**
     * Mengembalikan ConnectionSource ORMLite untuk pembuatan DAO.
     */
    public ConnectionSource getConnectionSource() {
        return connectionSource;
    }

    /**
     * Menutup koneksi database. Harus dipanggil saat aplikasi ditutup.
     */
    public void close() {
        if (connectionSource != null) {
            try {
                connectionSource.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
