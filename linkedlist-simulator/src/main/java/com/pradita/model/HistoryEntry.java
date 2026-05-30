package com.pradita.model;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.util.Date;

/**
 * Entitas ORM — dipetakan ke tabel 'history_entries' di SQLite.
 * Menyimpan log setiap operasi linked list yang dilakukan.
 */
@DatabaseTable(tableName = "history_entries")
public class HistoryEntry {

    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(canBeNull = false)
    private String operationType;

    @DatabaseField(canBeNull = false)
    private String description;

    @DatabaseField(canBeNull = false)
    private Date timestamp;

    /**
     * Konstruktor tanpa argumen yang dibutuhkan oleh ORMLite.
     */
    public HistoryEntry() {
    }

    public HistoryEntry(String operationType, String description) {
        this.operationType = operationType;
        this.description = description;
        this.timestamp = new Date();
    }

    // ===== Getters & Setters =====

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
