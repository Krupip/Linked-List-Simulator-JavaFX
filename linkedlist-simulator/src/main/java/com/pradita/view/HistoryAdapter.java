package com.pradita.view;

import com.pradita.model.HistoryEntry;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.text.SimpleDateFormat;

/**
 * Adapter Pattern — adapts HistoryEntry ORM entities into JavaFX Label components
 * for display in the history log VBox.
 *
 * Structural Pattern: Adapter
 * Converts the data model (HistoryEntry) interface to the UI component (Label)
 * interface that the view expects.
 */
public class HistoryAdapter {

    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm:ss");

    /**
     * Adapts a HistoryEntry entity into a styled JavaFX Label.
     *
     * @param entry the history entry from the database
     * @return a Label ready to be added to the history log VBox
     */
    public static Label toLabel(HistoryEntry entry) {
        String time = TIME_FORMAT.format(entry.getTimestamp());
        String text = "[" + time + "] " + entry.getOperationType() + " — " + entry.getDescription();

        Label label = new Label(text);
        label.setTextFill(getColorForOperation(entry.getOperationType()));
        label.setFont(Font.font("Consolas", 12));
        label.setPadding(new Insets(3, 8, 3, 8));
        label.setWrapText(true);
        label.setMaxWidth(380);

        return label;
    }

    /**
     * Returns a color based on the operation type for visual differentiation.
     */
    private static Color getColorForOperation(String operationType) {
        if (operationType == null) return Color.WHITE;

        if (operationType.startsWith("INSERT")) {
            return Color.web("#2ecc71"); // green
        } else if (operationType.startsWith("DELETE")) {
            return Color.web("#e74c3c"); // red
        } else if (operationType.startsWith("UPDATE")) {
            return Color.web("#f39c12"); // orange
        } else if (operationType.startsWith("SEARCH")) {
            return Color.web("#3498db"); // blue
        }
        return Color.WHITE;
    }
}
