package com.tragamonedas.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PaylineTest {

    @Test
    void shouldCreatePayline() {
        Payline payline = new Payline("Test", new int[]{0, 1, 2, 0, 1});
        assertEquals("Test", payline.getName());
        assertArrayEquals(new int[]{0, 1, 2, 0, 1}, payline.getRowPositions());
    }

    @Test
    void shouldThrowForNullName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Payline(null, new int[]{0, 0, 0, 0, 0}));
    }

    @Test
    void shouldThrowForBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Payline("  ", new int[]{0, 0, 0, 0, 0}));
    }

    @Test
    void shouldThrowForWrongLength() {
        assertThrows(IllegalArgumentException.class,
                () -> new Payline("Test", new int[]{0, 0, 0}));
    }

    @Test
    void shouldThrowForInvalidRowPosition() {
        assertThrows(IllegalArgumentException.class,
                () -> new Payline("Test", new int[]{0, 0, 3, 0, 0}));
    }

    @Test
    void shouldExtractSymbolsFromMatrix() {
        Symbol[][] matrix = createTestMatrix();
        Payline superior = Payline.SUPERIOR; // Row 0 for all columns

        Symbol[] symbols = superior.extractSymbols(matrix);

        assertEquals(5, symbols.length);
        assertEquals(Symbol.SYMBOL_1, symbols[0]);
        assertEquals(Symbol.SYMBOL_2, symbols[1]);
        assertEquals(Symbol.SYMBOL_3, symbols[2]);
        assertEquals(Symbol.SYMBOL_4, symbols[3]);
        assertEquals(Symbol.SYMBOL_5, symbols[4]);
    }

    @Test
    void shouldExtractCentralLine() {
        Symbol[][] matrix = createTestMatrix();
        Payline central = Payline.CENTRAL; // Row 1 for all columns

        Symbol[] symbols = central.extractSymbols(matrix);

        assertEquals(Symbol.SYMBOL_6, symbols[0]);
        assertEquals(Symbol.SYMBOL_7, symbols[1]);
        assertEquals(Symbol.SYMBOL_8, symbols[2]);
        assertEquals(Symbol.SYMBOL_9, symbols[3]);
        assertEquals(Symbol.SYMBOL_10, symbols[4]);
    }

    @Test
    void shouldExtractInferiorLine() {
        Symbol[][] matrix = createTestMatrix();
        Payline inferior = Payline.INFERIOR; // Row 2 for all columns

        Symbol[] symbols = inferior.extractSymbols(matrix);

        assertEquals(Symbol.SYMBOL_11, symbols[0]);
        assertEquals(Symbol.SYMBOL_12, symbols[1]);
        assertEquals(Symbol.SYMBOL_1, symbols[2]);
        assertEquals(Symbol.SYMBOL_2, symbols[3]);
        assertEquals(Symbol.SYMBOL_3, symbols[4]);
    }

    @Test
    void shouldThrowForNullMatrix() {
        Payline payline = Payline.SUPERIOR;
        assertThrows(IllegalArgumentException.class, () -> payline.extractSymbols(null));
    }

    @Test
    void shouldThrowForWrongMatrixSize() {
        Symbol[][] wrongMatrix = new Symbol[2][5];
        Payline payline = Payline.SUPERIOR;
        assertThrows(IllegalArgumentException.class, () -> payline.extractSymbols(wrongMatrix));
    }

    @Test
    void shouldHaveFivePredefinedPaylines() {
        List<Payline> paylines = Payline.getAllPaylines();
        assertEquals(5, paylines.size());
    }

    @Test
    void shouldCreateCombinedPayline() {
        Payline combined = Payline.createCombined("Test Combined", 0, 1);
        assertEquals("Test Combined", combined.getName());
        assertTrue(combined.isCombined());
        assertEquals(0, combined.getCombinedRow1());
        assertEquals(1, combined.getCombinedRow2());
    }

    @Test
    void shouldThrowForSameCombinedRows() {
        assertThrows(IllegalArgumentException.class,
                () -> Payline.createCombined("Bad", 0, 0));
    }

    @Test
    void shouldThrowForInvalidCombinedRow() {
        assertThrows(IllegalArgumentException.class,
                () -> Payline.createCombined("Bad", 0, 3));
    }

    @Test
    void shouldThrowExtractSymbolsOnCombinedLine() {
        Payline combined = Payline.COMBINED_01;
        Symbol[][] matrix = createTestMatrix();
        assertThrows(IllegalStateException.class, () -> combined.extractSymbols(matrix));
    }

    @Test
    void shouldExtractCombinedSymbols() {
        Symbol[][] matrix = createTestMatrix();
        Payline combined = Payline.COMBINED_01; // rows 0 + 1

        Symbol[][] result = combined.extractCombinedSymbols(matrix);

        assertEquals(5, result.length);
        // Column 0: row 0 = SYMBOL_1, row 1 = SYMBOL_6
        assertEquals(Symbol.SYMBOL_1, result[0][0]);
        assertEquals(Symbol.SYMBOL_6, result[0][1]);
        // Column 4: row 0 = SYMBOL_5, row 1 = SYMBOL_10
        assertEquals(Symbol.SYMBOL_5, result[4][0]);
        assertEquals(Symbol.SYMBOL_10, result[4][1]);
    }

    @Test
    void shouldExtractCombinedSymbols12() {
        Symbol[][] matrix = createTestMatrix();
        Payline combined = Payline.COMBINED_12; // rows 1 + 2

        Symbol[][] result = combined.extractCombinedSymbols(matrix);

        // Column 0: row 1 = SYMBOL_6, row 2 = SYMBOL_11
        assertEquals(Symbol.SYMBOL_6, result[0][0]);
        assertEquals(Symbol.SYMBOL_11, result[0][1]);
    }

    @Test
    void shouldExtractCombinedSymbolsForStandardLine() {
        // extractCombinedSymbols ahora funciona para líneas estándar:
        // ambas filas del resultado tienen el mismo símbolo (la fila fija de la línea)
        Payline standard = Payline.CENTRAL;
        Symbol[][] matrix = createTestMatrix();
        Symbol[][] result = standard.extractCombinedSymbols(matrix);
        // Central = row 1, así que ambas filas deben tener matrix[1][col]
        for (int col = 0; col < 5; col++) {
            assertEquals(matrix[1][col], result[col][0], "Standard line row0 should match matrix");
            assertEquals(matrix[1][col], result[col][1], "Standard line row1 should match matrix");
        }
    }

    @Test
    void shouldThrowExtractCombinedForNullMatrix() {
        Payline combined = Payline.COMBINED_01;
        assertThrows(IllegalArgumentException.class, () -> combined.extractCombinedSymbols(null));
    }

    @Test
    void shouldHaveCombinedPaylines() {
        assertTrue(Payline.COMBINED_01.isCombined());
        assertTrue(Payline.COMBINED_12.isCombined());
        assertFalse(Payline.CENTRAL.isCombined());
        assertFalse(Payline.SUPERIOR.isCombined());
        assertFalse(Payline.INFERIOR.isCombined());
    }

    @Test
    void rowPositionsShouldBeCloned() {
        int[] positions = {0, 1, 2, 0, 1};
        Payline payline = new Payline("Test", positions);
        int[] returned = payline.getRowPositions();
        returned[0] = 99; // modify returned array
        assertArrayEquals(new int[]{0, 1, 2, 0, 1}, payline.getRowPositions());
    }

    private Symbol[][] createTestMatrix() {
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: SYMBOL_1 to SYMBOL_5
        matrix[0][0] = Symbol.SYMBOL_1;
        matrix[0][1] = Symbol.SYMBOL_2;
        matrix[0][2] = Symbol.SYMBOL_3;
        matrix[0][3] = Symbol.SYMBOL_4;
        matrix[0][4] = Symbol.SYMBOL_5;
        // Row 1: SYMBOL_6 to SYMBOL_10
        matrix[1][0] = Symbol.SYMBOL_6;
        matrix[1][1] = Symbol.SYMBOL_7;
        matrix[1][2] = Symbol.SYMBOL_8;
        matrix[1][3] = Symbol.SYMBOL_9;
        matrix[1][4] = Symbol.SYMBOL_10;
        // Row 2: SYMBOL_11, SYMBOL_12, SYMBOL_1, SYMBOL_2, SYMBOL_3
        matrix[2][0] = Symbol.SYMBOL_11;
        matrix[2][1] = Symbol.SYMBOL_12;
        matrix[2][2] = Symbol.SYMBOL_1;
        matrix[2][3] = Symbol.SYMBOL_2;
        matrix[2][4] = Symbol.SYMBOL_3;
        return matrix;
    }
}
