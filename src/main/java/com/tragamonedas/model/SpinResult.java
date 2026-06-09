package com.tragamonedas.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa el resultado de un giro de la tragamonedas.
 * Contiene la matriz visible, movimientos de carriles y premios.
 */
public class SpinResult {
    private final Symbol[][] visibleMatrix;
    private final int[] reelMovements;
    private final List<Prize> prizes;
    private final boolean bonusTriggered;
    private final int wildCount;

    public SpinResult(Symbol[][] visibleMatrix, int[] reelMovements,
                      List<Prize> prizes, boolean bonusTriggered, int wildCount) {
        this.visibleMatrix = cloneMatrix(visibleMatrix);
        this.reelMovements = reelMovements.clone();
        this.prizes = new ArrayList<>(prizes);
        this.bonusTriggered = bonusTriggered;
        this.wildCount = wildCount;
    }

    public Symbol[][] getVisibleMatrix() {
        return cloneMatrix(visibleMatrix);
    }

    public int[] getReelMovements() {
        return reelMovements.clone();
    }

    public List<Prize> getPrizes() {
        return Collections.unmodifiableList(prizes);
    }

    public boolean isBonusTriggered() {
        return bonusTriggered;
    }

    public int getWildCount() {
        return wildCount;
    }

    public long getTotalPrize() {
        return prizes.stream().mapToLong(Prize::getAmount).sum();
    }

    public boolean hasPrizes() {
        return !prizes.isEmpty();
    }

    public Symbol getSymbolAt(int row, int col) {
        return visibleMatrix[row][col];
    }

    private static Symbol[][] cloneMatrix(Symbol[][] matrix) {
        Symbol[][] clone = new Symbol[matrix.length][];
        for (int i = 0; i < matrix.length; i++) {
            clone[i] = matrix[i].clone();
        }
        return clone;
    }

    /**
     * Representa un premio individual ganado en un giro.
     */
    public static class Prize {
        private final Symbol symbol;
        private final int count;
        private final long multiplier;
        private final long amount;
        private final String lineName; // null para scatter
        private final int[] winningPositions; // columnas que formaron la combinación
        private final int[] winningRows; // fila de donde viene el símbolo ganador

        /**
         * Constructor CON winningRows (7 parámetros).
         */
        public Prize(Symbol symbol, int count, long multiplier, long amount,
                     String lineName, int[] winningPositions, int[] winningRows) {
            this.symbol = symbol;
            this.count = count;
            this.multiplier = multiplier;
            this.amount = amount;
            this.lineName = lineName;
            this.winningPositions = winningPositions != null ? winningPositions.clone() : new int[0];
            this.winningRows = winningRows != null ? winningRows.clone() : new int[0];
        }

        /**
         * Constructor CON winningPositions sin winningRows (6 parámetros, retrocompatible).
         */
        public Prize(Symbol symbol, int count, long multiplier, long amount, String lineName, int[] winningPositions) {
            this(symbol, count, multiplier, amount, lineName, winningPositions, null);
        }

        /**
         * Constructor SIN winningPositions (5 parámetros, retrocompatible para tests existentes).
         */
        public Prize(Symbol symbol, int count, long multiplier, long amount, String lineName) {
            this(symbol, count, multiplier, amount, lineName, null, null);
        }

        public Symbol getSymbol() {
            return symbol;
        }

        public int getCount() {
            return count;
        }

        public long getMultiplier() {
            return multiplier;
        }

        public long getAmount() {
            return amount;
        }

        public String getLineName() {
            return lineName;
        }

        public int[] getWinningPositions() {
            return winningPositions != null ? winningPositions.clone() : new int[0];
        }

        public int[] getWinningRows() {
            return winningRows != null ? winningRows.clone() : new int[0];
        }

        public boolean isLinePrize() {
            return lineName != null;
        }

        public boolean isScatterPrize() {
            return lineName == null;
        }

        /**
         * Returns the actual matrix cells (row, col) that this prize occupies.
         * Each entry is int[2] = {row, col}.
         * winningRows already contains actual matrix rows (translated from relative rows).
         */
        public int[][] getMatrixCells() {
            if (winningPositions == null || winningRows == null ||
                    winningPositions.length == 0 || winningRows.length == 0) {
                return new int[0][];
            }
            int length = Math.min(winningPositions.length, winningRows.length);
            int[][] cells = new int[length][2];
            for (int i = 0; i < length; i++) {
                cells[i][0] = winningRows[i];    // actual matrix row
                cells[i][1] = winningPositions[i]; // column
            }
            return cells;
        }
    }
}
