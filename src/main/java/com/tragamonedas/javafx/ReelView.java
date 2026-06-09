package com.tragamonedas.javafx;

import com.tragamonedas.model.Symbol;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Vista de los carriles de la tragamonedas - World Slots.
 * Renderiza banderas del mundo para cada símbolo.
 */
public class ReelView {

    private static final int CELL_WIDTH = 110;
    private static final int CELL_HEIGHT = 72;
    private static final int TOTAL_REELS = 5;
    private static final int VISIBLE_ROWS = 3;

    /**
     * Muestra el resultado final de un giro en la matriz de carriles.
     */
    public static void showResult(GridPane gridPane, Symbol[][] matrix) {
        // Solo limpia las celdas de símbolos (columnas 1-5, filas 1-3)
        gridPane.getChildren().removeIf(node -> {
            Integer col = GridPane.getColumnIndex(node);
            Integer row = GridPane.getRowIndex(node);
            return col != null && col >= 1 && col <= 5
                    && row != null && row >= 1 && row <= 3;
        });

        for (int row = 0; row < VISIBLE_ROWS; row++) {
            for (int col = 0; col < TOTAL_REELS; col++) {
                StackPane cell = createCell(matrix[row][col]);
                gridPane.add(cell, col + 1, row + 1);
            }
        }
    }

    /**
     * Resalta una línea ganadora específica.
     */
    public static void highlightLine(GridPane gridPane, String lineName) {
        int[][] positions = getLinePositions(lineName);
        if (positions == null) return;

        for (int[] pos : positions) {
            int row = pos[0];
            int col = pos[1];
            for (javafx.scene.Node node : gridPane.getChildren()) {
                Integer nodeRow = GridPane.getRowIndex(node);
                Integer nodeCol = GridPane.getColumnIndex(node);
                if (nodeRow != null && nodeCol != null
                        && nodeRow == row + 1 && nodeCol == col + 1) {
                    node.getStyleClass().add("symbol-cell-win");
                }
            }
        }
    }

    /**
     * Limpia los resaltados de las líneas ganadoras.
     */
    public static void clearHighlights(GridPane gridPane) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            node.getStyleClass().remove("symbol-cell-win");
        }
    }

    /**
     * Crea una celda de símbolo con bandera renderizada.
     */
    private static StackPane createCell(Symbol symbol) {
        StackPane cell = new StackPane();
        cell.setPrefSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setMinSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setMaxSize(CELL_WIDTH, CELL_HEIGHT);
        cell.setAlignment(Pos.CENTER);
        cell.getStyleClass().add("symbol-cell");

        // Renderizar bandera usando FlagRenderer
        StackPane flagNode = FlagRenderer.createFlagNode(symbol, CELL_WIDTH - 6, CELL_HEIGHT - 6);
        cell.getChildren().add(flagNode);

        // Estilo adicional para WILD
        if (symbol.isWild()) {
            cell.getStyleClass().add("symbol-cell-wild");
        }

        return cell;
    }

    /**
     * Obtiene las posiciones de fila/columna para una línea de pago.
     */
    private static int[][] getLinePositions(String lineName) {
        return switch (lineName) {
            case "Superior" -> new int[][]{{0, 0}, {0, 1}, {0, 2}, {0, 3}, {0, 4}};
            case "Central" -> new int[][]{{1, 0}, {1, 1}, {1, 2}, {1, 3}, {1, 4}};
            case "Inferior" -> new int[][]{{2, 0}, {2, 1}, {2, 2}, {2, 3}, {2, 4}};
            default -> null;
        };
    }

    public static int getTotalReels() {
        return TOTAL_REELS;
    }

    public static int getVisibleRows() {
        return VISIBLE_ROWS;
    }
}
