package com.pradita.controller;

import com.pradita.command.*;
import com.pradita.model.HistoryEntry;
import com.pradita.repository.HistoryRepository;
import com.pradita.repository.IHistoryRepository;
import com.pradita.service.ILinkedListService;
import com.pradita.service.LinkedListService;
import com.pradita.view.*;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Controller utama — pusat yang mengorkestrasi semua komponen.
 *
 * SOLID: Single Responsibility — hanya menangani dispatch event UI dan koordinasi.
 * SOLID: Dependency Inversion — bergantung pada abstraksi (ILinkedListService, IHistoryRepository).
 * Behavioral: Observer — mendengarkan perubahan properti dari LinkedListService.
 */
public class MainController implements PropertyChangeListener {

    // ===== Komponen FXML — Tab Insertion =====
    @FXML private TextField inVal1;
    @FXML private TextField inVal2;
    @FXML private TextField inIndex1;

    // ===== Komponen FXML — Tab Update =====
    @FXML private TextField upIndex1;
    @FXML private TextField upVal1;

    // ===== Komponen FXML — Tab Search =====
    @FXML private TextField seVal1;

    // ===== Komponen FXML — Tab Deletion =====
    @FXML private TextField delIndex1;

    // ===== Komponen FXML — Area Display & History =====
    @FXML private HBox displayArea;
    @FXML private VBox vBoxHistory;

    // ===== Dependensi (DIP — bergantung pada abstraksi) =====
    private ILinkedListService linkedListService;
    private IHistoryRepository historyRepository;

    // ===== Strategi animasi (Pola Strategy) =====
    private final IAnimationStrategy insertAnimation = new InsertAnimationStrategy();
    private final IAnimationStrategy deleteAnimation = new DeleteAnimationStrategy();
    private final IAnimationStrategy searchAnimation = new SearchAnimationStrategy();
    private final IAnimationStrategy updateAnimation = new UpdateAnimationStrategy();

    // ===== Status animasi =====
    private boolean isAnimating = false;

    /**
     * Dipanggil oleh JavaFX setelah injeksi FXML selesai.
     * Menginisialisasi database, service, dan memuat history yang tersimpan.
     */
    @FXML
    public void initialize() {
        try {
            // Inisialisasi service
            linkedListService = new LinkedListService();
            historyRepository = new HistoryRepository();

            // Pola Observer: daftarkan controller ini sebagai listener
            linkedListService.addPropertyChangeListener(this);

            // Muat history yang tersimpan dari SQLite
            muatHistoryDariDatabase();

            // Atur style area display
            displayArea.setAlignment(Pos.CENTER_LEFT);
            displayArea.setSpacing(0);
            displayArea.setPadding(new Insets(0, 0, 0, 30));

        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert("Kesalahan Database", "Gagal menginisialisasi database: " + e.getMessage());
        }
    }

    // ==================== Callback Pola Observer ====================

    /**
     * Dipanggil ketika LinkedListService memicu event perubahan properti.
     * Menyimpan history ke database dan memperbarui log history di UI.
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        String tipeOperasi = evt.getPropertyName();
        String deskripsi = (String) evt.getNewValue();

        // Simpan ke database
        HistoryEntry entry = new HistoryEntry(tipeOperasi, deskripsi);
        historyRepository.save(entry);

        // Tambahkan ke log history di UI
        Platform.runLater(() -> {
            Label historyLabel = HistoryAdapter.toLabel(entry);
            vBoxHistory.getChildren().add(historyLabel);
        });
    }

    // ==================== Handler Insertion ====================

    /**
     * Menangani aksi tombol Insert First.
     * Mengambil value dari TextField, menyisipkan node di awal linked list.
     */
    @FXML
    private void handleInsertFirst() {
        if (isAnimating) return;

        String teks = inVal1.getText().trim();
        if (!validasiInputInteger(teks, "Value")) return;

        int value = Integer.parseInt(teks);
        LinkedListCommand command = new InsertFirstCommand(linkedListService, value);
        command.execute();

        // Perbarui tampilan lalu jalankan animasi
        perbaruiAreaDisplay();
        jalankanAnimasi(insertAnimation, 0);

        inVal1.clear();
    }

    /**
     * Menangani aksi tombol Insert Last.
     * Mengambil value dari TextField, menyisipkan node di akhir linked list.
     */
    @FXML
    private void handleInsertLast() {
        if (isAnimating) return;

        String teks = inVal1.getText().trim();
        if (!validasiInputInteger(teks, "Value")) return;

        int value = Integer.parseInt(teks);
        LinkedListCommand command = new InsertLastCommand(linkedListService, value);
        command.execute();

        perbaruiAreaDisplay();
        int targetIndex = linkedListService.size() - 1;
        jalankanAnimasi(insertAnimation, targetIndex);

        inVal1.clear();
    }

    /**
     * Menangani aksi tombol Insert At.
     * Mengambil value dan index dari TextField, menyisipkan node di posisi tertentu.
     */
    @FXML
    private void handleInsertAt() {
        if (isAnimating) return;

        String teksValue = inVal2.getText().trim();
        String teksIndex = inIndex1.getText().trim();
        if (!validasiInputInteger(teksValue, "Value")) return;
        if (!validasiInputInteger(teksIndex, "Index")) return;

        int value = Integer.parseInt(teksValue);
        int index = Integer.parseInt(teksIndex);

        if (index < 0 || index > linkedListService.size()) {
            tampilkanAlert("Index Tidak Valid", "Index harus antara 0 dan " + linkedListService.size());
            return;
        }

        LinkedListCommand command = new InsertAtCommand(linkedListService, value, index);
        command.execute();

        perbaruiAreaDisplay();
        jalankanAnimasi(insertAnimation, index);

        inVal2.clear();
        inIndex1.clear();
    }

    // ==================== Handler Deletion ====================

    /**
     * Menangani aksi tombol Delete First.
     * Menghapus node pertama dengan animasi langsung (tanpa traversal).
     */
    @FXML
    private void handleDeleteFirst() {
        if (isAnimating) return;

        if (linkedListService.size() == 0) {
            tampilkanAlert("List Kosong", "Tidak dapat menghapus dari list yang kosong.");
            return;
        }

        // Animasi SEBELUM menghapus (agar node terlihat saat dihapus)
        isAnimating = true;
        deleteAnimation.animate(displayArea, 0, () -> {
            LinkedListCommand command = new DeleteFirstCommand(linkedListService);
            command.execute();
            Platform.runLater(() -> {
                perbaruiAreaDisplay();
                isAnimating = false;
            });
        });
    }

    /**
     * Menangani aksi tombol Delete Last.
     * Menghapus node terakhir dengan animasi traversal dari head ke akhir.
     */
    @FXML
    private void handleDeleteLast() {
        if (isAnimating) return;

        if (linkedListService.size() == 0) {
            tampilkanAlert("List Kosong", "Tidak dapat menghapus dari list yang kosong.");
            return;
        }

        int lastIndex = linkedListService.size() - 1;
        isAnimating = true;
        deleteAnimation.animate(displayArea, lastIndex, () -> {
            LinkedListCommand command = new DeleteLastCommand(linkedListService);
            command.execute();
            Platform.runLater(() -> {
                perbaruiAreaDisplay();
                isAnimating = false;
            });
        });
    }

    /**
     * Menangani aksi tombol Delete At Index.
     * Menggunakan dialog popup untuk meminta index, lalu menghapus node di posisi tersebut.
     */
    @FXML
    private void handleDeleteAt() {
        if (isAnimating) return;

        if (linkedListService.size() == 0) {
            tampilkanAlert("List Kosong", "Tidak dapat menghapus dari list yang kosong.");
            return;
        }

        String teksIndex = delIndex1.getText().trim();
        if (!validasiInputInteger(teksIndex, "Index")) return;

        int index = Integer.parseInt(teksIndex);

        if (index < 0 || index >= linkedListService.size()) {
            tampilkanAlert("Index Tidak Valid", "Index harus antara 0 dan " + (linkedListService.size() - 1));
            return;
        }

        isAnimating = true;
        deleteAnimation.animate(displayArea, index, () -> {
            LinkedListCommand command = new DeleteAtCommand(linkedListService, index);
            command.execute();
            Platform.runLater(() -> {
                perbaruiAreaDisplay();
                isAnimating = false;
            });
        });

        delIndex1.clear();
    }

    /**
     * Menangani aksi tombol Delete All.
     * Menghapus semua node dari linked list sekaligus.
     */
    @FXML
    private void handleDeleteAll() {
        if (isAnimating) return;

        if (linkedListService.size() == 0) {
            tampilkanAlert("List Kosong", "List sudah kosong.");
            return;
        }

        LinkedListCommand command = new DeleteAllCommand(linkedListService);
        command.execute();
        perbaruiAreaDisplay();
    }

    // ==================== Handler Update ====================

    /**
     * Menangani aksi tombol Update.
     * Mengambil index dan value baru dari TextField, memperbarui nilai node.
     */
    @FXML
    private void handleUpdate() {
        if (isAnimating) return;

        if (linkedListService.size() == 0) {
            tampilkanAlert("List Kosong", "Tidak dapat memperbarui list yang kosong.");
            return;
        }

        String teksIndex = upIndex1.getText().trim();
        String teksValue = upVal1.getText().trim();
        if (!validasiInputInteger(teksIndex, "Index")) return;
        if (!validasiInputInteger(teksValue, "Value Baru")) return;

        int index = Integer.parseInt(teksIndex);
        int newValue = Integer.parseInt(teksValue);

        if (index < 0 || index >= linkedListService.size()) {
            tampilkanAlert("Index Tidak Valid", "Index harus antara 0 dan " + (linkedListService.size() - 1));
            return;
        }

        // Animasi traversal ke target, lalu update
        isAnimating = true;
        updateAnimation.animate(displayArea, index, () -> {
            LinkedListCommand command = new UpdateCommand(linkedListService, index, newValue);
            command.execute();
            Platform.runLater(() -> {
                perbaruiAreaDisplay();
                isAnimating = false;
            });
        });

        upIndex1.clear();
        upVal1.clear();
    }

    // ==================== Handler Search ====================

    /**
     * Menangani aksi tombol Search.
     * Mengambil value dari TextField, mencari node dalam linked list dengan animasi traversal.
     */
    @FXML
    private void handleSearch() {
        if (isAnimating) return;

        if (linkedListService.size() == 0) {
            tampilkanAlert("List Kosong", "Tidak dapat mencari di list yang kosong.");
            return;
        }

        String teks = seVal1.getText().trim();
        if (!validasiInputInteger(teks, "Value")) return;

        int value = Integer.parseInt(teks);

        // Eksekusi command search untuk mendapatkan index
        SearchCommand command = new SearchCommand(linkedListService, value);
        command.execute();
        int foundIndex = command.getResultIndex();

        // Jalankan animasi traversal pencarian
        isAnimating = true;
        searchAnimation.animate(displayArea, foundIndex, () -> {
            Platform.runLater(() -> {
                if (foundIndex == -1) {
                    tampilkanAlert("Tidak Ditemukan", "Value " + value + " tidak ditemukan di dalam list.");
                }
                isAnimating = false;
            });
        });

        seVal1.clear();
    }

    // ==================== Perbarui Area Display ====================

    /**
     * Membangun ulang rantai visual node di area display dari state linked list saat ini.
     * Menggunakan NodeViewFactory (pola Factory + Composite) untuk membuat setiap visual node.
     * Setiap node menampilkan dua bagian: [value | next]
     */
    private void perbaruiAreaDisplay() {
        displayArea.getChildren().clear();

        List<Integer> values = linkedListService.toList();
        if (values.isEmpty()) {
            Label labelKosong = new Label("List Kosong — masukkan node untuk memulai");
            labelKosong.setStyle("-fx-text-fill: #666; -fx-font-size: 16px; -fx-font-style: italic;");
            displayArea.getChildren().add(labelKosong);
            return;
        }

        for (int i = 0; i < values.size(); i++) {
            // Buat visual node menggunakan pola Factory
            StackPane nodeView = NodeViewFactory.createNodeView(values.get(i));
            displayArea.getChildren().add(nodeView);

            // Tambahkan panah antar node (struktur Composite)
            if (i < values.size() - 1) {
                Label panah = NodeViewFactory.createArrow();
                displayArea.getChildren().add(panah);
            }
        }

        // Tambahkan terminator NULL
        Label panah = NodeViewFactory.createArrow();
        displayArea.getChildren().add(panah);
        Label labelNull = NodeViewFactory.createNullLabel();
        displayArea.getChildren().add(labelNull);
    }

    // ==================== History ====================

    /**
     * Memuat semua entri history yang tersimpan dari database dan menampilkannya.
     * Menggunakan HistoryAdapter (pola Adapter) untuk mengkonversi entity ke Label.
     */
    private void muatHistoryDariDatabase() {
        List<HistoryEntry> entries = historyRepository.findAll();
        for (HistoryEntry entry : entries) {
            Label label = HistoryAdapter.toLabel(entry);
            vBoxHistory.getChildren().add(label);
        }
    }

    // ==================== Dialog Input (untuk tab Deletion) ====================

    /**
     * Menampilkan TextInputDialog untuk meminta input integer dari pengguna.
     * Digunakan khusus untuk tab Deletion yang tidak memiliki TextField.
     *
     * @param judul  judul dialog
     * @param header teks header dialog
     * @param prompt teks prompt untuk field input
     * @return integer yang diparse, atau null jika dibatalkan atau tidak valid
     */
    private Integer mintaInputInteger(String judul, String header, String prompt) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String teks = result.get().trim();
            if (teks.isEmpty()) {
                tampilkanAlert("Input Diperlukan", prompt + " tidak boleh kosong.");
                return null;
            }
            try {
                return Integer.parseInt(teks);
            } catch (NumberFormatException e) {
                tampilkanAlert("Input Tidak Valid", prompt + " harus berupa angka integer.");
                return null;
            }
        }
        return null; // dibatalkan
    }

    // ==================== Helper Animasi ====================

    /**
     * Menjalankan strategi animasi pada index target yang ditentukan.
     */
    private void jalankanAnimasi(IAnimationStrategy strategi, int targetIndex) {
        isAnimating = true;
        strategi.animate(displayArea, targetIndex, () -> {
            Platform.runLater(() -> isAnimating = false);
        });
    }

    // ==================== Validasi ====================

    /**
     * Memvalidasi bahwa teks input adalah integer yang valid.
     *
     * @param teks      teks input yang akan divalidasi
     * @param namaField nama field untuk pesan error
     * @return true jika valid, false jika tidak
     */
    private boolean validasiInputInteger(String teks, String namaField) {
        if (teks == null || teks.isEmpty()) {
            tampilkanAlert("Input Diperlukan", namaField + " tidak boleh kosong.");
            return false;
        }
        try {
            Integer.parseInt(teks);
            return true;
        } catch (NumberFormatException e) {
            tampilkanAlert("Input Tidak Valid", namaField + " harus berupa angka integer.");
            return false;
        }
    }

    /**
     * Menampilkan dialog alert peringatan kepada pengguna.
     *
     * @param judul judul alert
     * @param pesan isi pesan alert
     */
    private void tampilkanAlert(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}
