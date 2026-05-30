package com.pradita.view;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Strategy: Update animation.
 * Traverses to the target index, highlights it, pulses (scale),
 * then the value text changes and the node flashes green.
 */
public class UpdateAnimationStrategy implements IAnimationStrategy {

    private static final String DEFAULT_STYLE =
            "-fx-fill: #2A2B2C; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #3498db; -fx-stroke-width: 2;";
    private static final String HIGHLIGHT_STYLE =
            "-fx-fill: #f39c12; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #e67e22; -fx-stroke-width: 2;";

    @Override
    public void animate(HBox displayArea, int targetIndex, Runnable onFinished) {
        int visualIndex = targetIndex * 2;

        if (visualIndex < 0 || visualIndex >= displayArea.getChildren().size()) {
            if (onFinished != null) onFinished.run();
            return;
        }

        int nodeCount = (displayArea.getChildren().size() + 1) / 2;
        SequentialTransition sequence = new SequentialTransition();

        // Traverse to target (highlight each node along the way)
        for (int i = 0; i <= targetIndex && i < nodeCount; i++) {
            Node nodeView = displayArea.getChildren().get(i * 2);
            final int idx = i;

            PauseTransition highlight = new PauseTransition(Duration.millis(300));
            highlight.setOnFinished(e -> setNodeStyle(nodeView, HIGHLIGHT_STYLE));
            sequence.getChildren().add(highlight);

            if (i < targetIndex) {
                PauseTransition revert = new PauseTransition(Duration.millis(150));
                revert.setOnFinished(e -> setNodeStyle(nodeView, DEFAULT_STYLE));
                sequence.getChildren().add(revert);
            }
        }

        Node targetNode = displayArea.getChildren().get(visualIndex);

        // Pulse (scale up and down)
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(200), targetNode);
        scaleUp.setToX(1.3);
        scaleUp.setToY(1.3);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(200), targetNode);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        // Just pulse, no green flash
        sequence.getChildren().addAll(scaleUp, scaleDown);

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
