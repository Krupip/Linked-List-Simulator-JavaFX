package com.pradita.view;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Strategy: Delete animation with traversal.
 *
 * For Delete First: the first node blinks red and fades out directly.
 * For Delete Last / Delete At: traverses nodes one by one (highlight yellow)
 * like the search animation until reaching the target node,
 * then the target node flashes red, blinks, and fades out.
 */
public class DeleteAnimationStrategy implements IAnimationStrategy {

    private static final String DEFAULT_STYLE =
            "-fx-fill: #2A2B2C; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #3498db; -fx-stroke-width: 2;";
    private static final String HIGHLIGHT_STYLE =
            "-fx-fill: #f39c12; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #e67e22; -fx-stroke-width: 2;";
    private static final String DELETE_STYLE =
            "-fx-fill: #e74c3c; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #c0392b; -fx-stroke-width: 2;";

    @Override
    public void animate(HBox displayArea, int targetIndex, Runnable onFinished) {
        int visualIndex = targetIndex * 2;

        if (visualIndex < 0 || visualIndex >= displayArea.getChildren().size()) {
            if (onFinished != null) onFinished.run();
            return;
        }

        SequentialTransition sequence = new SequentialTransition();

        // --- Phase 1: Traversal animation (like search) for non-first deletes ---
        if (targetIndex > 0) {
            for (int i = 0; i < targetIndex; i++) {
                int vi = i * 2;
                if (vi >= displayArea.getChildren().size()) break;

                Node nodeView = displayArea.getChildren().get(vi);
                final int idx = i;

                // Highlight this node yellow
                PauseTransition highlight = new PauseTransition(Duration.millis(400));
                highlight.setOnFinished(e -> setNodeStyle(nodeView, HIGHLIGHT_STYLE));
                sequence.getChildren().add(highlight);

                // Revert to default
                PauseTransition revert = new PauseTransition(Duration.millis(200));
                revert.setOnFinished(e -> setNodeStyle(nodeView, DEFAULT_STYLE));
                sequence.getChildren().add(revert);
            }
        }

        // --- Phase 2: Highlight the target node (found) ---
        Node targetNode = displayArea.getChildren().get(visualIndex);

        PauseTransition foundHighlight = new PauseTransition(Duration.millis(300));
        foundHighlight.setOnFinished(e -> setNodeStyle(targetNode, HIGHLIGHT_STYLE));
        sequence.getChildren().add(foundHighlight);

        // --- Phase 3: Flash the target node red ---
        PauseTransition flashRed = new PauseTransition(Duration.millis(300));
        flashRed.setOnFinished(e -> setNodeStyle(targetNode, DELETE_STYLE));
        sequence.getChildren().add(flashRed);

        // --- Phase 4: Blink effect ---
        FadeTransition blink = new FadeTransition(Duration.millis(150), targetNode);
        blink.setFromValue(1);
        blink.setToValue(0.3);
        blink.setCycleCount(4);
        blink.setAutoReverse(true);
        sequence.getChildren().add(blink);

        // --- Phase 5: Fade out and slide down ---
        FadeTransition fadeOut = new FadeTransition(Duration.millis(400), targetNode);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        TranslateTransition slideDown = new TranslateTransition(Duration.millis(400), targetNode);
        slideDown.setByY(40);

        ParallelTransition exitAnim = new ParallelTransition(fadeOut, slideDown);
        sequence.getChildren().add(exitAnim);

        sequence.setOnFinished(e -> {
            if (onFinished != null) onFinished.run();
        });
        sequence.play();
    }

    private void setNodeStyle(Node nodeView, String style) {
        if (nodeView instanceof StackPane mainPane && !mainPane.getChildren().isEmpty()) {
            Node layout = mainPane.getChildren().get(0);
            if (layout instanceof HBox hbox && !hbox.getChildren().isEmpty()) {
                Node valuePart = hbox.getChildren().get(0);
                if (valuePart instanceof StackPane valueStack) {
                    for (Node child : valueStack.getChildren()) {
                        if (child instanceof Rectangle rect) {
                            rect.setStyle(style);
                        }
                    }
                }
            }
        }
    }
}
