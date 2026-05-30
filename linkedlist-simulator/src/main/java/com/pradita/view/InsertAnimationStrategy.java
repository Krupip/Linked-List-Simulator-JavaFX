package com.pradita.view;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Strategy: Insert animation with traversal.
 *
 * For Insert First: the new node slides down from above and fades in.
 * For Insert Last / Insert At: traverses nodes one by one (highlight yellow)
 * like the search animation until reaching the target position,
 * then the new node slides in.
 */
public class InsertAnimationStrategy implements IAnimationStrategy {

    private static final String DEFAULT_STYLE =
            "-fx-fill: #2A2B2C; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #3498db; -fx-stroke-width: 2;";
    private static final String HIGHLIGHT_STYLE =
            "-fx-fill: #f39c12; -fx-arc-width: 10; -fx-arc-height: 10; -fx-stroke: #e67e22; -fx-stroke-width: 2;";

    @Override
    public void animate(HBox displayArea, int targetIndex, Runnable onFinished) {
        // Count actual node views (excluding arrows, NULL label, etc.)
        int nodeCount = countNodes(displayArea);

        if (nodeCount == 0) {
            if (onFinished != null) onFinished.run();
            return;
        }

        int visualIndex = targetIndex * 2;

        if (visualIndex < 0 || visualIndex >= displayArea.getChildren().size()) {
            if (onFinished != null) onFinished.run();
            return;
        }

        SequentialTransition sequence = new SequentialTransition();

        // --- Phase 1: Traversal animation (like search) for non-first inserts ---
        if (targetIndex > 0) {
            // Traverse from head to the node BEFORE the target (the nodes that existed before insert)
            // After insert, the new node is at targetIndex, so the old nodes before it are at 0..targetIndex-1
            // We highlight the nodes that the linked list would traverse to find the insertion point
            for (int i = 0; i < targetIndex && i < nodeCount; i++) {
                int vi = i * 2;
                if (vi >= displayArea.getChildren().size()) break;

                Node nodeView = displayArea.getChildren().get(vi);

                // Skip the newly inserted node itself (it will be animated separately)
                if (i == targetIndex) break;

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

        // --- Phase 2: Animate the new node appearing ---
        Node newNodeView = displayArea.getChildren().get(visualIndex);
        newNodeView.setOpacity(0);
        newNodeView.setTranslateY(-40);

        FadeTransition fade = new FadeTransition(Duration.millis(400), newNodeView);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(400), newNodeView);
        slide.setFromY(-40);
        slide.setToY(0);

        // Also animate the arrow after the new node (if exists)
        if (visualIndex + 1 < displayArea.getChildren().size()) {
            Node arrow = displayArea.getChildren().get(visualIndex + 1);
            arrow.setOpacity(0);
            FadeTransition arrowFade = new FadeTransition(Duration.millis(300), arrow);
            arrowFade.setFromValue(0);
            arrowFade.setToValue(1);
            arrowFade.setDelay(Duration.millis(200));
            arrowFade.play();
        }

        ParallelTransition insertAnim = new ParallelTransition(fade, slide);
        sequence.getChildren().add(insertAnim);

        // No green flash for insert, as requested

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

    private int countNodes(HBox displayArea) {
        int count = 0;
        for (Node child : displayArea.getChildren()) {
            if (child instanceof StackPane) count++;
        }
        return count;
    }
}
