package com.pradita.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Pola Factory + Composite — membuat representasi visual node secara terpusat.
 *
 * Pola Creational: Factory Method — memusatkan pembuatan komponen visual node.
 * Pola Structural: Composite — menggabungkan beberapa elemen UI (Rectangle, Label)
 * menjadi satu struktur komposit StackPane.
 *
 * Setiap node ditampilkan dengan dua bagian:
 * ┌─────────┬──────┐
 * │  value  │ next │ → (panah ke node berikutnya)
 * └─────────┴──────┘
 */
public class NodeViewFactory {

    private static final double VALUE_WIDTH = 55;
    private static final double NEXT_WIDTH = 45;
    private static final double NODE_HEIGHT = 45;
    private static final double ARC_SIZE = 10;

    /**
     * Factory method: Membuat komponen visual node (StackPane)
     * yang berisi dua bagian — bagian value dan bagian next pointer.
     *
     * Bagian value menampilkan nilai integer, bagian next menunjukkan
     * bahwa node memiliki pointer ke node berikutnya.
     *
     * @param value nilai integer yang ditampilkan di dalam node
     * @return StackPane yang merepresentasikan visual node dua bagian
     */
    public static StackPane createNodeView(int value) {
        // === Bagian kiri: Value ===
        Rectangle valueRect = new Rectangle(VALUE_WIDTH, NODE_HEIGHT);
        valueRect.setArcWidth(ARC_SIZE);
        valueRect.setArcHeight(ARC_SIZE);
        valueRect.setFill(Color.web("#2A2B2C"));
        valueRect.setStroke(Color.web("#3498db"));
        valueRect.setStrokeWidth(2);
        valueRect.setStyle("-fx-fill: #2A2B2C; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #3498db; -fx-stroke-width: 2;");

        Label valueLabel = new Label(String.valueOf(value));
        valueLabel.setTextFill(Color.WHITE);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 16));

        StackPane valuePart = new StackPane(valueRect, valueLabel);
        valuePart.setAlignment(Pos.CENTER);

        // === Bagian kanan: Next pointer ===
        Rectangle nextRect = new Rectangle(NEXT_WIDTH, NODE_HEIGHT);
        nextRect.setArcWidth(ARC_SIZE);
        nextRect.setArcHeight(ARC_SIZE);
        nextRect.setFill(Color.web("#1E1F20"));
        nextRect.setStroke(Color.web("#3498db"));
        nextRect.setStrokeWidth(2);
        nextRect.setStyle("-fx-fill: #1E1F20; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #3498db; -fx-stroke-width: 2;");

        Label nextLabel = new Label("next");
        nextLabel.setTextFill(Color.web("#7f8c8d"));
        nextLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));

        StackPane nextPart = new StackPane(nextRect, nextLabel);
        nextPart.setAlignment(Pos.CENTER);

        // === Gabungkan bagian value dan next menjadi satu layout (Composite) ===
        HBox layout = new HBox(0, valuePart, nextPart);
        layout.setAlignment(Pos.CENTER);

        // Pembungkus luar (yang diidentifikasi oleh animasi sebagai node)
        StackPane nodeView = new StackPane(layout);
        nodeView.setAlignment(Pos.CENTER);
        nodeView.setPrefHeight(NODE_HEIGHT);

        return nodeView;
    }

    /**
     * Membuat label panah ("→") yang digunakan untuk menghubungkan dua node secara visual.
     *
     * @return Label berisi simbol panah
     */
    public static Label createArrow() {
        Label arrow = new Label(" → ");
        arrow.setTextFill(Color.web("#3498db"));
        arrow.setFont(Font.font("System", FontWeight.BOLD, 20));
        return arrow;
    }

    /**
     * Membuat label indikator "HEAD" untuk menandai node pertama.
     *
     * @return Label dengan teks "HEAD"
     */
    public static Label createHeadLabel() {
        Label headLabel = new Label("HEAD");
        headLabel.setTextFill(Color.web("#2ecc71"));
        headLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        return headLabel;
    }

    /**
     * Membuat label indikator "NULL" untuk menandai akhir dari linked list.
     *
     * @return Label dengan teks "NULL"
     */
    public static Label createNullLabel() {
        Label nullLabel = new Label("NULL");
        nullLabel.setTextFill(Color.web("#e74c3c"));
        nullLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        return nullLabel;
    }
}
