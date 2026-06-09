package com.tragamonedas.model;

import java.util.Arrays;
import java.util.List;

/**
 * Representa una línea de juego predefinida.
 * Cada payline define la ruta de fila para cada columna (carril).
 * Soporta tanto líneas estándar (una fila por columna) como líneas combinadas (dos filas por columna).
 */
public class Payline {
    private final String name;
    private final int[] rowPositions;
    private final boolean isCombined;
    private final int combinedRow1;
    private final int combinedRow2;

    /**
     * Constructor para línea estándar.
     */
    public Payline(String name, int[] rowPositions) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Payline name cannot be null or blank");
        }
        if (rowPositions == null) {
            throw new IllegalArgumentException("Row positions cannot be null");
        }
        if (rowPositions.length != 5) {
            throw new IllegalArgumentException("Payline must have exactly 5 positions (one per reel)");
        }
        for (int i = 0; i < rowPositions.length; i++) {
            if (rowPositions[i] < 0 || rowPositions[i] > 2) {
                throw new IllegalArgumentException("Row position must be 0, 1, or 2 (row index)");
            }
        }
        this.name = name;
        this.rowPositions = rowPositions.clone();
        this.isCombined = false;
        this.combinedRow1 = -1;
        this.combinedRow2 = -1;
    }

    /**
     * Constructor completo (privado, usado por createCombined).
     */
    private Payline(String name, int[] rowPositions, boolean isCombined, int combinedRow1, int combinedRow2) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Payline name cannot be null or blank");
        }
        this.name = name;
        this.rowPositions = rowPositions != null ? rowPositions.clone() : null;
        this.isCombined = isCombined;
        this.combinedRow1 = combinedRow1;
        this.combinedRow2 = combinedRow2;
    }

    /**
     * Método estático para crear una línea combinada.
     * Una línea combinada usa dos filas por columna: si el símbolo aparece en CUALQUIERA
     * de las dos filas combinadas, se usa esa posición.
     */
    public static Payline createCombined(String name, int row1, int row2) {
        if (row1 < 0 || row1 > 2 || row2 < 0 || row2 > 2) {
            throw new IllegalArgumentException("Combined row indices must be 0, 1, or 2");
        }
        if (row1 == row2) {
            throw new IllegalArgumentException("Combined rows must be different");
        }
        return new Payline(name, null, true, row1, row2);
    }

    public boolean isCombined() {
        return isCombined;
    }

    public int getCombinedRow1() {
        return combinedRow1;
    }

    public int getCombinedRow2() {
        return combinedRow2;
    }

    /**
     * Convierte un índice de fila relativo (0 o 1) del array combinedSymbols[5][2]
     * al índice de fila real de la matriz visibleMatrix[3][5].
     *
     * Para líneas estándar: ambos índices relativos mapean a la misma fila real.
     * Para líneas combinadas: 0 → combinedRow1, 1 → combinedRow2.
     */
    public int getActualMatrixRow(int relativeRow) {
        if (isCombined) {
            return relativeRow == 0 ? combinedRow1 : combinedRow2;
        } else {
            // Para línea estándar, ambas filas del combined son la misma
            return rowPositions[0];
        }
    }

    /**
     * Extrae los símbolos de una línea estándar.
     */
    public Symbol[] extractSymbols(Symbol[][] visibleMatrix) {
        if (isCombined) {
            throw new IllegalStateException("Use extractCombinedSymbols for combined lines");
        }
        if (visibleMatrix == null) {
            throw new IllegalArgumentException("Visible matrix cannot be null");
        }
        if (visibleMatrix.length != 3 || visibleMatrix[0].length != 5) {
            throw new IllegalArgumentException("Visible matrix must be 3x5");
        }

        Symbol[] lineSymbols = new Symbol[5];
        for (int col = 0; col < 5; col++) {
            lineSymbols[col] = visibleMatrix[rowPositions[col]][col];
        }
        return lineSymbols;
    }

    /**
     * Extrae los símbolos de cualquier línea (estándar o combinada).
     * Retorna Symbol[5][2] donde [col][0] y [col][1] son las dos opciones por columna.
     * - Línea estándar: ambas filas tienen el mismo símbolo (la fila fija de la línea).
     * - Línea combinada: cada fila tiene su símbolo correspondiente.
     */
    public Symbol[][] extractCombinedSymbols(Symbol[][] visibleMatrix) {
        if (visibleMatrix == null || visibleMatrix.length != 3 || visibleMatrix[0].length != 5) {
            throw new IllegalArgumentException("Visible matrix must be 3x5");
        }
        Symbol[][] result = new Symbol[5][2];
        if (isCombined) {
            for (int col = 0; col < 5; col++) {
                result[col][0] = visibleMatrix[combinedRow1][col];
                result[col][1] = visibleMatrix[combinedRow2][col];
            }
        } else {
            for (int col = 0; col < 5; col++) {
                Symbol sym = visibleMatrix[rowPositions[col]][col];
                result[col][0] = sym;
                result[col][1] = sym;
            }
        }
        return result;
    }

    public String getName() {
        return name;
    }

    public int[] getRowPositions() {
        return rowPositions.clone();
    }

    // === Líneas predefinidas (estándar) ===
    public static final Payline CENTRAL = new Payline("Central", new int[]{1, 1, 1, 1, 1});
    public static final Payline SUPERIOR = new Payline("Superior", new int[]{0, 0, 0, 0, 0});
    public static final Payline INFERIOR = new Payline("Inferior", new int[]{2, 2, 2, 2, 2});

    // === Líneas combinadas ===
    public static final Payline COMBINED_01 = Payline.createCombined("Combinada 1+2", 0, 1);
    public static final Payline COMBINED_12 = Payline.createCombined("Combinada 2+3", 1, 2);

    /**
     * Retorna todas las paylines disponibles en orden:
     * 1=Central, 2=Superior, 3=Inferior, 4=Combinada 0+1, 5=Combinada 1+2
     */
    public static List<Payline> getAllPaylines() {
        return Arrays.asList(CENTRAL, SUPERIOR, INFERIOR, COMBINED_01, COMBINED_12);
    }
}
