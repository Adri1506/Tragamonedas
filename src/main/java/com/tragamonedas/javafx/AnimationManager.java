package com.tragamonedas.javafx;

import com.tragamonedas.model.Symbol;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.Random;

/**
 * Gestor de animaciones para la interfaz JavaFX - World Slots.
 * Centraliza todas las animaciones del juego: giros, premios, bonus.
 * Trabaja con el nuevo layout de GridPane que incluye números de línea.
 */
public class AnimationManager {

    // === Animation Constants ===
    private static final int SPIN_FRAME_DURATION_MS = 80;
    private static final int SPIN_SYMBOL_CHANGE_INTERVAL_MS = 80;
    private static final int REEL_STAGGER_DELAY_MS = 180;
    private static final int WIN_ANIMATION_DURATION_MS = 500;
    private static final int BONUS_FRAME_SPEED_MS = 100;

    // Cell dimensions matching the new layout
    private static final int CELL_WIDTH = 110;
    private static final int CELL_HEIGHT = 72;

    private final Random random = new Random();

    /**
     * Anima el giro de los carriles de la tragamonedas.
     * Nuevo layout: columnas 1-5 son celdas, columnas 0 y 6 son números de línea.
     *
     * @param gridPane GridPane donde se muestran los carriles
     * @param movements Movimientos de cada carril
     * @param finalMatrix Matriz final de símbolos
     * @param onComplete Callback cuando termina la animación
     */
    public void animateReels(GridPane gridPane, int[] movements,
                             Symbol[][] finalMatrix, Runnable onComplete) {

        int totalDuration = calculateTotalDuration(movements);

        // Animar cada carril (columnas 1-5 en el GridPane)
        for (int reel = 0; reel < 5; reel++) {
            int gridCol = reel + 1; // Columna del GridPane (1-5)
            animateReel(gridPane, gridCol, movements[reel], finalMatrix, totalDuration, reel * REEL_STAGGER_DELAY_MS);
        }

        // Programar callback de finalización DESPUÉS de que todos los carriles terminen
        // El último carril termina en totalDuration + 4 * REEL_STAGGER_DELAY_MS
        int completionDelay = totalDuration + 4 * REEL_STAGGER_DELAY_MS + 200;
        Timeline completionTimeline = new Timeline(new KeyFrame(
                Duration.millis(completionDelay),
                e -> onComplete.run()
        ));
        completionTimeline.play();
    }

    /**
     * Anima un carril individual con efecto de giro.
     *
     * @param gridPane GridPane donde se muestra el carril
     * @param gridCol Columna del GridPane (1-5)
     * @param movements Número de movimientos del carril
     * @param finalMatrix Matriz final de símbolos
     * @param totalDuration Duración total de la animación
     * @param delay Retraso inicial en ms
     */
    private void animateReel(GridPane gridPane, int gridCol, int movements,
                             Symbol[][] finalMatrix, int totalDuration, int delay) {

        Timeline timeline = new Timeline();
        int symbolChangeInterval = SPIN_SYMBOL_CHANGE_INTERVAL_MS;
        int numFrames = totalDuration / symbolChangeInterval;

        // Crear frames de animación
        for (int i = 0; i < numFrames; i++) {
            final int frameIndex = i;
            KeyFrame keyFrame = new KeyFrame(
                    Duration.millis(i * symbolChangeInterval + delay),
                    e -> {
                        if (frameIndex < numFrames - 3) {
                            showRandomSymbols(gridPane, gridCol);
                        }
                    }
            );
            timeline.getKeyFrames().add(keyFrame);
        }

        // Frame final: mostrar símbolo real
        KeyFrame finalFrame = new KeyFrame(
                Duration.millis(totalDuration + delay),
                e -> {
                    showFinalSymbols(gridPane, gridCol, finalMatrix);
                    applyBounceEffect(gridPane, gridCol);
                }
        );
        timeline.getKeyFrames().add(finalFrame);

        timeline.play();
    }

    /**
     * Muestra símbolos aleatorios en un carril durante la animación.
     *
     * @param gridPane GridPane donde se muestra el carril
     * @param gridCol Columna del GridPane (1-5)
     */
    private void showRandomSymbols(GridPane gridPane, int gridCol) {
        // Remover celdas actuales del carril (mantener números de línea)
        gridPane.getChildren().removeIf(node -> {
            Integer col = GridPane.getColumnIndex(node);
            Integer row = GridPane.getRowIndex(node);
            return col != null && col == gridCol && row != null && row >= 1 && row <= 3;
        });

        // Agregar símbolos aleatorios
        Symbol[] randomSymbols = {
                Symbol.values()[random.nextInt(Symbol.values().length)],
                Symbol.values()[random.nextInt(Symbol.values().length)],
                Symbol.values()[random.nextInt(Symbol.values().length)]
        };

        for (int row = 0; row < 3; row++) {
            StackPane cell = createAnimatedCell(randomSymbols[row]);
            gridPane.add(cell, gridCol, row + 1);
        }
    }

    /**
     * Muestra los símbolos finales en un carril.
     *
     * @param gridPane GridPane donde se muestra el carril
     * @param gridCol Columna del GridPane (1-5)
     * @param finalMatrix Matriz final de símbolos
     */
    private void showFinalSymbols(GridPane gridPane, int gridCol, Symbol[][] finalMatrix) {
        // Remover celdas actuales del carril
        gridPane.getChildren().removeIf(node -> {
            Integer col = GridPane.getColumnIndex(node);
            Integer row = GridPane.getRowIndex(node);
            return col != null && col == gridCol && row != null && row >= 1 && row <= 3;
        });

        // Agregar símbolos finales
        for (int row = 0; row < 3; row++) {
            Symbol symbol = finalMatrix[row][gridCol - 1];
            StackPane cell = createAnimatedCell(symbol);
            gridPane.add(cell, gridCol, row + 1);
        }
    }

    /**
     * Aplica efecto de rebote a un carril cuando termina de girar.
     *
     * @param gridPane GridPane donde se muestra el carril
     * @param gridCol Columna del GridPane (1-5)
     */
    private void applyBounceEffect(GridPane gridPane, int gridCol) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            Integer col = GridPane.getColumnIndex(node);
            Integer row = GridPane.getRowIndex(node);
            if (col != null && col == gridCol && row != null && row >= 1 && row <= 3) {
                javafx.animation.ScaleTransition scale = new javafx.animation.ScaleTransition(
                        Duration.millis(100), node
                );
                scale.setFromX(1.0);
                scale.setFromY(1.0);
                scale.setToX(1.05);
                scale.setToY(1.05);
                scale.setCycleCount(2);
                scale.setAutoReverse(true);
                scale.play();
            }
        }
    }

    /**
     * Crea una celda de símbolo para animación con renderizado de bandera.
     *
     * @param symbol Símbolo a mostrar
     * @return StackPane configurado con la bandera
     */
    private StackPane createAnimatedCell(Symbol symbol) {
        StackPane cell = new StackPane();
        cell.setPrefSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setMinSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setMaxSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setAlignment(Pos.CENTER);
        cell.getStyleClass().add("symbol-cell");

        // Renderizar bandera
        StackPane flagNode = FlagRenderer.createFlagNode(symbol, CELL_WIDTH - 6, CELL_HEIGHT - 6);
        cell.getChildren().add(flagNode);

        // Estilo adicional para WILD
        if (symbol.isWild()) {
            cell.getStyleClass().add("symbol-cell-wild");
        }

        return cell;
    }

    /**
     * Calcula la duración total de la animación de giro.
     */
    private int calculateTotalDuration(int[] movements) {
        int maxMovements = 0;
        for (int movement : movements) {
            if (movement > maxMovements) {
                maxMovements = movement;
            }
        }
        return Math.min(3000, Math.max(1500, maxMovements / 5));
    }

    /**
     * Crea una animación de premio (brillo pulsante).
     */
    public static void createWinAnimation(javafx.scene.Node node) {
        FadeTransition fade = new FadeTransition(
                Duration.millis(WIN_ANIMATION_DURATION_MS), node
        );
        fade.setFromValue(1.0);
        fade.setToValue(0.5);
        fade.setCycleCount(6);
        fade.setAutoReverse(true);
        fade.play();
    }

    /**
     * Crea una animación de marco luminoso para el bonus.
     */
    public static Timeline createFrameAnimation(GridPane gridPane,
                                                java.util.function.IntConsumer onPositionChange) {
        Timeline timeline = new Timeline(new KeyFrame(
                Duration.millis(BONUS_FRAME_SPEED_MS),
                e -> {
                    int position = new Random().nextInt(15);
                    onPositionChange.accept(position);
                }
        ));
        timeline.setCycleCount(Animation.INDEFINITE);
        return timeline;
    }

    /**
     * Crea una animación de activación de bonus.
     */
    public static Timeline createBonusTriggerAnimation(GridPane gridPane) {
        Timeline timeline = new Timeline();
        timeline.getKeyFrames().add(new KeyFrame(
                Duration.millis(200),
                e -> {
                    for (javafx.scene.Node node : gridPane.getChildren()) {
                        node.getStyleClass().add("bonus-trigger-flash");
                    }
                }
        ));
        timeline.getKeyFrames().add(new KeyFrame(
                Duration.millis(400),
                e -> {
                    for (javafx.scene.Node node : gridPane.getChildren()) {
                        node.getStyleClass().remove("bonus-trigger-flash");
                    }
                }
        ));
        timeline.setCycleCount(5);
        return timeline;
    }

    /**
     * Crea una animación de fade in para un nodo.
     */
    public static void fadeIn(javafx.scene.Node node, int duration) {
        FadeTransition fade = new FadeTransition(Duration.millis(duration), node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }

    /**
     * Crea una animación de fade out para un nodo.
     */
    public static void fadeOut(javafx.scene.Node node, int duration, Runnable onComplete) {
        FadeTransition fade = new FadeTransition(Duration.millis(duration), node);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> onComplete.run());
        fade.play();
    }
}
