package com.pradita.view;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Strategy: Search animation.
 * Traverses nodes sequentially — each node highlights yellow one by one,
 * and the found target turns green. If not found, all nodes flash red briefly.
 */
public class SearchAnimationStrategy implements IAnimationStrategy {

    private static final String DEFAULT_STYLE =
            "-fx-fill: #2A2B2C; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #3498db; -fx-stroke-width: 2;";
    private static final String HIGHLIGHT_STYLE =
            "-fx-fill: #f39c12; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #e67e22; -fx-stroke-width: 2;";
    private static final String FOUND_STYLE =
            "-fx-fill: #27ae60; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #2ecc71; -fx-stroke-width: 2;";
    private static final String NOT_FOUND_STYLE =
            "-fx-fill: #e74c3c; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #c0392b; -fx-stroke-width: 2;";

    @Override
    public void animate(HBox displayArea, int targetIndex, Runnable onFinished) {
        int nodeCount = (displayArea.getChildren().size() + 1) / 2; // number of actual nodes

        if (nodeCount == 0) {
            if (onFinished != null) onFinished.run();
            return;
        }

        SequentialTransition sequence = new SequentialTransition();

        // Traverse each node sequentially
        for (int i = 0; i < nodeCount; i++) {
            int visualIndex = i * 2;
            Node nodeView = displayArea.getChildren().get(visualIndex);
            final int currentIdx = i;

            // Highlight this node yellow
            PauseTransition highlight = new PauseTransition(Duration.millis(400));
            highlight.setOnFinished(e -> setNodeStyle(nodeView, HIGHLIGHT_STYLE));

            sequence.getChildren().add(highlight);

            if (i == targetIndex) {
                // Found! Turn green and stop
                PauseTransition found = new PauseTransition(Duration.millis(300));
                found.setOnFinished(e -> setNodeStyle(nodeView, FOUND_STYLE));
                sequence.getChildren().add(found);
                break;
            } else {
                // Not this one — revert after brief highlight
                PauseTransition revert = new PauseTransition(Duration.millis(200));
                revert.setOnFinished(e -> setNodeStyle(nodeView, DEFAULT_STYLE));
                sequence.getChildren().add(revert);
            }
        }

        // If not found (targetIndex == -1), flash all red briefly then revert
        if (targetIndex == -1) {
            PauseTransition flashRed = new PauseTransition(Duration.millis(300));
            flashRed.setOnFinished(e -> {
                for (int i = 0; i < nodeCount; i++) {
                    setNodeStyle(displayArea.getChildren().get(i * 2), NOT_FOUND_STYLE);
                }
            });
            sequence.getChildren().add(flashRed);

            PauseTransition revertAll = new PauseTransition(Duration.millis(600));
            revertAll.setOnFinished(e -> {
                for (int i = 0; i < nodeCount; i++) {
                    setNodeStyle(displayArea.getChildren().get(i * 2), DEFAULT_STYLE);
                }
            });
            sequence.getChildren().add(revertAll);
        } else {
            // Revert found node back to default after 1.5 seconds
            PauseTransition revertFound = new PauseTransition(Duration.millis(1500));
            revertFound.setOnFinished(e -> {
                for (int i = 0; i < nodeCount; i++) {
                    setNodeStyle(displayArea.getChildren().get(i * 2), DEFAULT_STYLE);
                }
            });
            sequence.getChildren().add(revertFound);
        }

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
