package com.tragamonedas.service;

import com.tragamonedas.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests específicos para detectar bugs de:
 * 1. Premios duplicados (el mismo premio apareciendo múltiples veces)
 * 2. Secuencias truncadas (no contar casillas finales cuando la combinación empezó antes)
 */
class CombinedLineBugTest {

    private PrizeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PrizeCalculator();
    }

    /**
     * BUG 1: Premios duplicados.
     * Una línea combinada no debe retornar el mismo premio dos veces.
     */
    @Test
    void shouldNotReturnDuplicatePrizesOnSameLine() {
        // Combined 0+1: S7 aparece en TODAS las columnas alternando filas
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: S7, S12, S7, S12, S7
        matrix[0][0] = Symbol.SYMBOL_7;
        matrix[0][1] = Symbol.SYMBOL_12;
        matrix[0][2] = Symbol.SYMBOL_7;
        matrix[0][3] = Symbol.SYMBOL_12;
        matrix[0][4] = Symbol.SYMBOL_7;
        // Row 1: S12, S7, S12, S7, S12
        matrix[1][0] = Symbol.SYMBOL_12;
        matrix[1][1] = Symbol.SYMBOL_7;
        matrix[1][2] = Symbol.SYMBOL_12;
        matrix[1][3] = Symbol.SYMBOL_7;
        matrix[1][4] = Symbol.SYMBOL_12;
        // Row 2: filler
        for (int col = 0; col < 5; col++) {
            matrix[2][col] = Symbol.SYMBOL_1;
        }

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Combinada 1+2 debe tener exactamente 1 premio (S7 x5)
        List<SpinResult.Prize> combined12 = prizes.stream()
                .filter(p -> "Combinada 1+2".equals(p.getLineName()))
                .toList();
        assertEquals(1, combined12.size(),
                "Combined line should return exactly 1 prize, not " + combined12.size());
        assertEquals(Symbol.SYMBOL_7, combined12.get(0).getSymbol());
        assertEquals(5, combined12.get(0).getCount());
    }

    /**
     * BUG 1b: Premios duplicados entre símbolos diferentes en la misma línea.
     * Si S7 x5 y S12 x5 ambos existen, solo debe retornar el mejor.
     */
    @Test
    void shouldNotReturnTwoPrizesOnSameLine() {
        // Combined 0+1: ambas filas tienen el mismo símbolo en todas las columnas
        Symbol[][] matrix = new Symbol[3][5];
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = Symbol.SYMBOL_7;
            matrix[1][col] = Symbol.SYMBOL_7;
            matrix[2][col] = Symbol.SYMBOL_1;
        }

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Cada línea debe retornar exactamente 1 premio
        for (String lineName : new String[]{"Central", "Superior", "Inferior", "Combinada 1+2", "Combinada 2+3"}) {
            List<SpinResult.Prize> linePrizes = prizes.stream()
                    .filter(p -> lineName.equals(p.getLineName()))
                    .toList();
            assertTrue(linePrizes.size() <= 1,
                    lineName + " should have at most 1 prize, but has " + linePrizes.size());
        }
    }

    /**
     * BUG 2: Secuencia truncada - no contar casillas finales.
     * Combined 0+1 con S7 en cols 0-3 alternando filas, SYMBOL_2 en col 4.
     * Debe encontrar S7 x4 (no S7 x3).
     */
    @Test
    void shouldCountAllConsecutiveSymbolsOnCombinedLine() {
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: S7, S12, S7, S7, SYMBOL_2
        matrix[0][0] = Symbol.SYMBOL_7;
        matrix[0][1] = Symbol.SYMBOL_12;
        matrix[0][2] = Symbol.SYMBOL_7;
        matrix[0][3] = Symbol.SYMBOL_7;
        matrix[0][4] = Symbol.SYMBOL_2;
        // Row 1: S12, S7, S12, S12, SYMBOL_2
        matrix[1][0] = Symbol.SYMBOL_12;
        matrix[1][1] = Symbol.SYMBOL_7;
        matrix[1][2] = Symbol.SYMBOL_12;
        matrix[1][3] = Symbol.SYMBOL_12;
        matrix[1][4] = Symbol.SYMBOL_2;
        // Row 2: filler
        for (int col = 0; col < 5; col++) {
            matrix[2][col] = Symbol.SYMBOL_1;
        }

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        List<SpinResult.Prize> combined12 = prizes.stream()
                .filter(p -> "Combinada 1+2".equals(p.getLineName()))
                .toList();

        // S7 aparece en: col0(row0), col1(row1), col2(row0), col3(row0) = 4 consecutivos
        // col4 tiene SYMBOL_2 en ambas filas, rompe la secuencia
        boolean hasS7x4 = combined12.stream()
                .anyMatch(p -> p.getSymbol() == Symbol.SYMBOL_7 && p.getCount() >= 4);
        assertTrue(hasS7x4,
                "Should find S7 x4 on combined line 0+1 (cols 0-3). Prizes: " + combined12);
    }

    /**
     * BUG 2b: Secuencia larga que empieza temprano.
     * Combined 0+1 con S7 en cols 0-4 alternando filas.
     * Debe encontrar S7 x5.
     */
    @Test
    void shouldFindFullSequenceOnCombinedLine() {
        Symbol[][] matrix = new Symbol[3][5];
        // Alternating S7 across rows 0 and 1
        matrix[0][0] = Symbol.SYMBOL_7;
        matrix[0][1] = Symbol.SYMBOL_12;
        matrix[0][2] = Symbol.SYMBOL_7;
        matrix[0][3] = Symbol.SYMBOL_12;
        matrix[0][4] = Symbol.SYMBOL_7;
        matrix[1][0] = Symbol.SYMBOL_12;
        matrix[1][1] = Symbol.SYMBOL_7;
        matrix[1][2] = Symbol.SYMBOL_12;
        matrix[1][3] = Symbol.SYMBOL_7;
        matrix[1][4] = Symbol.SYMBOL_12;
        for (int col = 0; col < 5; col++) {
            matrix[2][col] = Symbol.SYMBOL_1;
        }

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        List<SpinResult.Prize> combined12 = prizes.stream()
                .filter(p -> "Combinada 1+2".equals(p.getLineName()))
                .toList();

        assertFalse(combined12.isEmpty(), "Should find a prize on combined line 0+1");
        assertEquals(5, combined12.get(0).getCount(),
                "Should find S7 x5 on combined line 0+1");
    }

    /**
     * BUG 2c: Standard line con S7 seguido de S12.
     * Standard Central: S7 x3 + S12 x2
     * Debe encontrar S7 x3 (el mejor).
     */
    @Test
    void shouldFindBestSequenceOnStandardLine() {
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: filler
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = Symbol.SYMBOL_1;
        }
        // Row 1 (Central): S7, S7, S7, S12, S12
        matrix[1][0] = Symbol.SYMBOL_7;
        matrix[1][1] = Symbol.SYMBOL_7;
        matrix[1][2] = Symbol.SYMBOL_7;
        matrix[1][3] = Symbol.SYMBOL_12;
        matrix[1][4] = Symbol.SYMBOL_12;
        // Row 2: filler
        for (int col = 0; col < 5; col++) {
            matrix[2][col] = Symbol.SYMBOL_1;
        }

        Bet oneLine = new Bet(10, 1);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, oneLine);

        List<SpinResult.Prize> centralPrizes = prizes.stream()
                .filter(p -> "Central".equals(p.getLineName()))
                .toList();

        assertEquals(1, centralPrizes.size(), "Central line should have exactly 1 prize");
        assertEquals(Symbol.SYMBOL_7, centralPrizes.get(0).getSymbol());
        assertEquals(3, centralPrizes.get(0).getCount());
    }

    /**
     * BUG 2d: Símbolo con WILD al final.
     * Standard Central: S7, S7, WILD, S7, S7 → debe encontrar S7 x5
     */
    @Test
    void shouldExtendSequenceWithWildAtEnd() {
        Symbol[][] matrix = new Symbol[3][5];
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = Symbol.SYMBOL_1;
        }
        matrix[1][0] = Symbol.SYMBOL_7;
        matrix[1][1] = Symbol.SYMBOL_7;
        matrix[1][2] = Symbol.WILD;
        matrix[1][3] = Symbol.SYMBOL_7;
        matrix[1][4] = Symbol.SYMBOL_7;
        for (int col = 0; col < 5; col++) {
            matrix[2][col] = Symbol.SYMBOL_1;
        }

        Bet oneLine = new Bet(10, 1);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, oneLine);

        List<SpinResult.Prize> centralPrizes = prizes.stream()
                .filter(p -> "Central".equals(p.getLineName()))
                .toList();

        assertFalse(centralPrizes.isEmpty(), "Should find a prize");
        assertEquals(5, centralPrizes.get(0).getCount(),
                "Should find S7 x5 with WILD in middle");
    }

    /**
     * BUG 2e: Combined line con S12 al final de ambas filas.
     * Debe encontrar la secuencia completa.
     * Con cell claiming, la línea combinada no se superpone con líneas estándar.
     */
    @Test
    void shouldFindSequenceEndingAtLastColumn() {
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: S12, S3, S12, S3, S12  (alternating, no standard line wins on row 0)
        matrix[0][0] = Symbol.SYMBOL_12;
        matrix[0][1] = Symbol.SYMBOL_3;
        matrix[0][2] = Symbol.SYMBOL_12;
        matrix[0][3] = Symbol.SYMBOL_3;
        matrix[0][4] = Symbol.SYMBOL_12;
        // Row 1: S3, S12, S3, S12, S3  (alternating, no standard line wins on row 1)
        matrix[1][0] = Symbol.SYMBOL_3;
        matrix[1][1] = Symbol.SYMBOL_12;
        matrix[1][2] = Symbol.SYMBOL_3;
        matrix[1][3] = Symbol.SYMBOL_12;
        matrix[1][4] = Symbol.SYMBOL_3;
        // Row 2: filler (no standard line wins on row 2)
        for (int col = 0; col < 5; col++) {
            matrix[2][col] = Symbol.SYMBOL_5;
        }

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Combinada 1+2: S12 alternates between rows 0 and 1
        // S12 is in at least one row at all 5 columns → S12 x5
        List<SpinResult.Prize> combined12 = prizes.stream()
                .filter(p -> "Combinada 1+2".equals(p.getLineName()))
                .toList();

        assertFalse(combined12.isEmpty(), "Should find S12 on combined line 0+1");
        assertEquals(Symbol.SYMBOL_12, combined12.get(0).getSymbol());
        assertEquals(5, combined12.get(0).getCount(),
                "S12 should have count=5 (present across rows at all columns)");
    }

    // === Cell Claiming Tests ===

    /**
     * Cell claiming: Standard Inferior has S7 x3, Combined 1+2 has S7 x3
     * using overlapping cells. Inferior is claimed first (stable sort) → Combined discarded.
     */
    @Test
    void shouldClaimCellsBetweenStandardAndCombined() {
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: S9 x5 (Superior: S9 x5 = 2000*10 = 20000)
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = Symbol.SYMBOL_9;
        }
        // Row 1: all different (no Central win)
        matrix[1][0] = Symbol.SYMBOL_3;
        matrix[1][1] = Symbol.SYMBOL_4;
        matrix[1][2] = Symbol.SYMBOL_5;
        matrix[1][3] = Symbol.SYMBOL_6;
        matrix[1][4] = Symbol.SYMBOL_8;
        // Row 2: S7, S7, S7, S12, S12  (Inferior: S7 x3 = 300)
        matrix[2][0] = Symbol.SYMBOL_7;
        matrix[2][1] = Symbol.SYMBOL_7;
        matrix[2][2] = Symbol.SYMBOL_7;
        matrix[2][3] = Symbol.SYMBOL_12;
        matrix[2][4] = Symbol.SYMBOL_12;

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Inferior (row 2): S7 x3 → amount = 30 * 10 = 300, cells (2,0),(2,1),(2,2)
        // Combined 1+2 (rows 1,2): S7 at cols 0-2 from row 2 → S7 x3 → amount = 300
        //   cells: (2,0),(2,1),(2,2) - same as Inferior!
        // Both have amount 300. Inferior comes first in stable sort → claims (2,0),(2,1),(2,2).
        // Combined 1+2 cells all claimed → DISCARDED.
        // Superior (row 0): S9 x5 → 20000, cells (0,0)-(0,4) → CLAIMED
        // Combined 0+1 (rows 0,1): S9 x5 from row 0 → 20000 → DISCARDED (overlaps Superior)

        List<SpinResult.Prize> inferiorPrizes = prizes.stream()
                .filter(p -> "Inferior".equals(p.getLineName()))
                .toList();
        List<SpinResult.Prize> combined12Prizes = prizes.stream()
                .filter(p -> "Combinada 2+3".equals(p.getLineName()))
                .toList();

        assertEquals(1, inferiorPrizes.size(), "Inferior should keep its prize (claimed first)");
        assertEquals(Symbol.SYMBOL_7, inferiorPrizes.get(0).getSymbol());
        assertEquals(3, inferiorPrizes.get(0).getCount());
        assertTrue(combined12Prizes.isEmpty(),
                "Combined 1+2 should be discarded (overlapping cells with Inferior)");
    }

    /**
     * Cell claiming: Two prizes overlap, higher payout wins.
     */
    @Test
    void shouldKeepHighestPayoutWhenOverlap() {
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: S10 x5 (Superior: S10 x5 = 10000*10 = 100000)
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = Symbol.SYMBOL_10;
        }
        // Row 1: S1 x5 (Central: S1 x5 = 100*10 = 1000)
        for (int col = 0; col < 5; col++) {
            matrix[1][col] = Symbol.SYMBOL_1;
        }
        // Row 2: no winning combination (all different)
        matrix[2][0] = Symbol.SYMBOL_3;
        matrix[2][1] = Symbol.SYMBOL_4;
        matrix[2][2] = Symbol.SYMBOL_5;
        matrix[2][3] = Symbol.SYMBOL_6;
        matrix[2][4] = Symbol.SYMBOL_8;

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Superior: S10 x5 → 100000, cells (0,0)-(0,4)
        // Central: S1 x5 → 1000, cells (1,0)-(1,4)
        // Combined 0+1 (rows 0,1): S10 x5 from row 0 → 100000, cells (0,0)-(0,4) → DISCARDED
        // Combined 1+2 (rows 1,2): S1 x5 from row 1 → 1000, cells (1,0)-(1,4) → DISCARDED
        // Inferior: no win (all different)

        long totalAmount = prizes.stream().mapToLong(SpinResult.Prize::getAmount).sum();
        assertEquals(101000L, totalAmount,
                "Only standard lines survive, combined lines overlap and are discarded");

        boolean hasCombined = prizes.stream()
                .anyMatch(p -> p.getLineName() != null && p.getLineName().startsWith("Combinada"));
        assertFalse(hasCombined, "No combined prizes should survive (all overlap with standard lines)");
    }

    /**
     * Cell claiming: Two prizes on different cells, both kept.
     * Uses different symbols on rows 0 and 1 so combined lines don't find
     * long sequences spanning both rows.
     */
    @Test
    void shouldKeepNonOverlappingPrizes() {
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: S7, S7, S7, S12, S12  (Superior: S7 x3 = 300)
        matrix[0][0] = Symbol.SYMBOL_7;
        matrix[0][1] = Symbol.SYMBOL_7;
        matrix[0][2] = Symbol.SYMBOL_7;
        matrix[0][3] = Symbol.SYMBOL_12;
        matrix[0][4] = Symbol.SYMBOL_12;
        // Row 1: S4, S4, S4, S3, S3  (Central: S4 x3 = 50)
        matrix[1][0] = Symbol.SYMBOL_4;
        matrix[1][1] = Symbol.SYMBOL_4;
        matrix[1][2] = Symbol.SYMBOL_4;
        matrix[1][3] = Symbol.SYMBOL_3;
        matrix[1][4] = Symbol.SYMBOL_3;
        // Row 2: S9 x5 (Inferior: S9 x5 = 20000)
        for (int col = 0; col < 5; col++) {
            matrix[2][col] = Symbol.SYMBOL_9;
        }

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Superior: S7 x3 → cells (0,0),(0,1),(0,2)
        // Central: S4 x3 → cells (1,0),(1,1),(1,2)
        // These are on different rows → no overlap → both kept
        boolean hasSuperior = prizes.stream().anyMatch(p -> "Superior".equals(p.getLineName()));
        boolean hasCentral = prizes.stream().anyMatch(p -> "Central".equals(p.getLineName()));
        boolean hasInferior = prizes.stream().anyMatch(p -> "Inferior".equals(p.getLineName()));
        assertTrue(hasSuperior, "Superior should keep its prize (non-overlapping)");
        assertTrue(hasCentral, "Central should keep its prize (non-overlapping)");
        assertTrue(hasInferior, "Inferior should keep its prize");

        // Combined lines overlap with standard lines and are discarded
        boolean hasCombined = prizes.stream()
                .anyMatch(p -> p.getLineName() != null && p.getLineName().startsWith("Combinada"));
        assertFalse(hasCombined, "Combined lines should be discarded (overlap with standard lines)");

        // S7 x3 = 30*10 = 300 + S4 x3 = 5*10 = 50 + S9 x5 = 2000*10 = 20000
        long totalAmount = prizes.stream().mapToLong(SpinResult.Prize::getAmount).sum();
        assertEquals(20350L, totalAmount, "All non-overlapping standard prizes should be kept");
    }

    /**
     * Cell claiming: Higher payout standard line claims cells,
     * combined line with overlapping cells is rejected.
     */
    @Test
    void shouldRejectLowerPayoutWhenOverlap() {
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: S10 x5 (Superior: S10 x5 = 10000*10 = 100000)
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = Symbol.SYMBOL_10;
        }
        // Row 1: all different, no consecutive matches
        matrix[1][0] = Symbol.SYMBOL_3;
        matrix[1][1] = Symbol.SYMBOL_4;
        matrix[1][2] = Symbol.SYMBOL_5;
        matrix[1][3] = Symbol.SYMBOL_6;
        matrix[1][4] = Symbol.SYMBOL_8;
        // Row 2: all different, no symbol from row 1 in adjacent columns
        matrix[2][0] = Symbol.SYMBOL_9;
        matrix[2][1] = Symbol.SYMBOL_11;
        matrix[2][2] = Symbol.SYMBOL_12;
        matrix[2][3] = Symbol.SYMBOL_1;
        matrix[2][4] = Symbol.SYMBOL_2;

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Superior: S10 x5 → 100000, cells (0,0)-(0,4) → CLAIMED
        // Combined 0+1 (rows 0,1): S10 x5 from row 0 → 100000, cells (0,0)-(0,4) → DISCARDED
        // Combined 1+2 (rows 1,2): no consecutive matches → no prize
        // Central: no prize (all different on row 1)
        // Inferior: no prize (all different on row 2)

        boolean hasCombined = prizes.stream()
                .anyMatch(p -> p.getLineName() != null && p.getLineName().startsWith("Combinada"));
        assertFalse(hasCombined, "Combined prizes should be rejected (overlap with standard lines)");

        long totalAmount = prizes.stream().mapToLong(SpinResult.Prize::getAmount).sum();
        assertEquals(100000L, totalAmount,
                "Only Superior survives, combined line is discarded due to overlap");
    }

    // === BUG FIX VERIFICATION: The 3 specific bug scenarios ===

    /**
     * Scenario A (BUG 1 & BUG 3): No overlap → both prizes survive.
     *
     * Combined 0+1 ARG x4 uses rows 0+1, alternating between rows.
     *   Cells: (0,0),(1,1),(0,2),(1,3) — from row 0 and row 1.
     * Inferior ES x4 uses row 2 cells (2,0)-(2,3).
     * No cell overlap (rows 0+1 vs row 2) → both should survive.
     *
     * Key property: Combined 0+1 and Inferior occupy completely
     * different row ranges, so their cells never overlap.
     *
     * Matrix:
     *   Row 0: ARG UK  ARG UK  S8   ← no Superior win (ARG not consecutive)
     *   Row 1: UK  ARG UK  ARG S8   ← no Central win (no consecutive match)
     *   Row 2: ES  ES  ES  ES  MEX  ← Inferior ES x4
     */
    @Test
    void scenarioA_noOverlap_bothSurvive() {
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: ARG at cols 0,2 and UK at cols 1,3 — no consecutive same symbol → no Superior win
        matrix[0][0] = Symbol.SYMBOL_1; // ARG
        matrix[0][1] = Symbol.SYMBOL_8; // UK
        matrix[0][2] = Symbol.SYMBOL_1; // ARG
        matrix[0][3] = Symbol.SYMBOL_8; // UK
        matrix[0][4] = Symbol.SYMBOL_9; // US (unique, breaks any sequence at col 4)
        // Row 1: ARG at cols 1,3 and UK at cols 0,2 — no consecutive same symbol → no Central win
        matrix[1][0] = Symbol.SYMBOL_8; // UK
        matrix[1][1] = Symbol.SYMBOL_1; // ARG
        matrix[1][2] = Symbol.SYMBOL_8; // UK
        matrix[1][3] = Symbol.SYMBOL_1; // ARG
        matrix[1][4] = Symbol.SYMBOL_9; // US (unique, breaks any sequence at col 4)
        // Row 2: ES x4 + MEX — Inferior ES x4 = 25 * 10 = 250
        matrix[2][0] = Symbol.SYMBOL_4; // ES
        matrix[2][1] = Symbol.SYMBOL_4; // ES
        matrix[2][2] = Symbol.SYMBOL_4; // ES
        matrix[2][3] = Symbol.SYMBOL_4; // ES
        matrix[2][4] = Symbol.SYMBOL_3; // MEX (breaks sequence)

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Combined 0+1 (rows 0+1): ARG at cols 0(row0),1(row1),2(row0),3(row1) → ARG x4
        //   Cells: (0,0),(1,1),(0,2),(1,3), amount = 25*10 = 250
        // Inferior (row 2): ES x4 → cells (2,0-3), amount = 25*10 = 250
        // No cell overlap → BOTH should survive

        boolean hasCombinedArg = prizes.stream()
                .anyMatch(p -> "Combinada 1+2".equals(p.getLineName())
                        && p.getSymbol() == Symbol.SYMBOL_1
                        && p.getCount() == 4);
        assertTrue(hasCombinedArg,
                "Combined 0+1 ARG x4 should survive (no overlap with Inferior on row 2)");

        boolean hasInferior = prizes.stream()
                .anyMatch(p -> "Inferior".equals(p.getLineName())
                        && p.getSymbol() == Symbol.SYMBOL_4
                        && p.getCount() == 4);
        assertTrue(hasInferior,
                "Inferior ES x4 should survive (no overlap with Combined 0+1 on rows 0+1)");

        // Both amounts: 250 + 250 = 500
        long totalAmount = prizes.stream().mapToLong(SpinResult.Prize::getAmount).sum();
        assertEquals(500L, totalAmount,
                "Both non-overlapping prizes should contribute: 250 + 250 = 500");
    }

    /**
     * Scenario B (BUG 1): Overlap with combined HIGHER payout → combined wins.
     *
     * Combined 1+2 BRA x5 uses rows 1+2, alternating between rows.
     *   BRA at col 0(row1), col 1(row1), col 2(row1), col 3(row2), col 4(row1)
     *   Cells: (1,0),(1,1),(1,2),(2,3),(1,4), amount = 100*10 = 1000
     *
     * Central BRA x3 uses row 1 cells (1,0)(1,1)(1,2), amount = 5*10 = 50
     *   Cells overlap with Combined 1+2 on (1,0)(1,1)(1,2).
     *   Combined has HIGHER payout → Combined survives, Central discarded.
     *
     * Matrix:
     *   Row 0: S3  S4  S5  S6  S8   ← no Superior win
     *   Row 1: BRA BRA BRA S3  BRA   ← Central BRA x3 (cols 0-2)
     *   Row 2: S3  BRA S3  BRA BRA   ← Combined 1+2 can extend BRA to x5
     */
    @Test
    void scenarioB_overlap_higherPayoutCombinedWins() {
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: all different — no Superior win
        matrix[0][0] = Symbol.SYMBOL_3; // MEX
        matrix[0][1] = Symbol.SYMBOL_4; // ES
        matrix[0][2] = Symbol.SYMBOL_5; // FR
        matrix[0][3] = Symbol.SYMBOL_6; // IT
        matrix[0][4] = Symbol.SYMBOL_8; // UK
        // Row 1: BRA at cols 0,1,2,4 — Central finds BRA x3 (cols 0-2)
        matrix[1][0] = Symbol.SYMBOL_2; // BRA
        matrix[1][1] = Symbol.SYMBOL_2; // BRA
        matrix[1][2] = Symbol.SYMBOL_2; // BRA
        matrix[1][3] = Symbol.SYMBOL_3; // MEX (breaks Central's sequence)
        matrix[1][4] = Symbol.SYMBOL_2; // BRA
        // Row 2: BRA at cols 1,3,4 — Combined 1+2 extends BRA to x5
        matrix[2][0] = Symbol.SYMBOL_3; // MEX
        matrix[2][1] = Symbol.SYMBOL_2; // BRA
        matrix[2][2] = Symbol.SYMBOL_3; // MEX
        matrix[2][3] = Symbol.SYMBOL_2; // BRA
        matrix[2][4] = Symbol.SYMBOL_2; // BRA

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Combined 1+2 (rows 1+2): BRA at col 0(row1),1(row1),2(row1),3(row2),4(row1) → BRA x5
        //   Cells: (1,0),(1,1),(1,2),(2,3),(1,4), amount = 100*10 = 1000
        // Central (row 1): BRA x3 at cols 0-2
        //   Cells: (1,0),(1,1),(1,2), amount = 5*10 = 50
        // Overlap on (1,0),(1,1),(1,2). Combined has higher payout → Combined survives.

        boolean hasCombined = prizes.stream()
                .anyMatch(p -> "Combinada 2+3".equals(p.getLineName())
                        && p.getSymbol() == Symbol.SYMBOL_2
                        && p.getCount() == 5);
        assertTrue(hasCombined,
                "Combined 1+2 BRA x5 should survive (higher payout wins overlap)");

        boolean hasCentral = prizes.stream()
                .anyMatch(p -> "Central".equals(p.getLineName()));
        assertFalse(hasCentral,
                "Central BRA x3 should be discarded (cells claimed by higher-payout combined)");

        long totalAmount = prizes.stream().mapToLong(SpinResult.Prize::getAmount).sum();
        assertEquals(1000L, totalAmount,
                "Only Combined 1+2 BRA x5 survives: 1000");
    }

    /**
     * Scenario C (BUG 2): Three overlapping prizes, only one survives.
     *
     * Central ARG x3 uses row 1 cells (1,0)(1,1)(1,2), amount = 50.
     * Combined 0+1 ARG x5 uses (1,0)(1,1)(1,2)(0,3)(0,4), amount = 1000.
     * Combined 1+2 ARG x5 uses (1,0)(1,1)(1,2)(2,3)(2,4), amount = 1000.
     *
     * All three overlap on cells (1,0)(1,1)(1,2).
     * After sort by amount desc: Combined 0+1 (1000) claims first → keeps cells.
     * Combined 1+2 (1000) → overlap on (1,0-2) → DISCARDED.
     * Central (50) → overlap on (1,0-2) → DISCARDED.
     * Result: only ONE ARG x5 survives (no duplicate).
     *
     * Matrix:
     *   Row 0: S3  S4  S5  ARG ARG    ← Combined 0+1 uses row 0 for cols 3,4
     *   Row 1: ARG ARG ARG UK  US     ← Central uses row 1 cols 0-2
     *   Row 2: IT  DE  UK  ARG ARG    ← Combined 1+2 uses row 2 for cols 3,4
     */
    @Test
    void scenarioC_threeOverlap_onlyOneSurvives() {
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: S3 S4 S5 ARG ARG → Combined 0+1 finds ARG at cols 3,4 from row 0
        matrix[0][0] = Symbol.SYMBOL_3; // MEX
        matrix[0][1] = Symbol.SYMBOL_4; // ES
        matrix[0][2] = Symbol.SYMBOL_5; // FR
        matrix[0][3] = Symbol.SYMBOL_1; // ARG
        matrix[0][4] = Symbol.SYMBOL_1; // ARG
        // Row 1: ARG ARG ARG UK US → Central finds ARG x3, Combined lines find ARG at cols 0-2
        matrix[1][0] = Symbol.SYMBOL_1; // ARG
        matrix[1][1] = Symbol.SYMBOL_1; // ARG
        matrix[1][2] = Symbol.SYMBOL_1; // ARG
        matrix[1][3] = Symbol.SYMBOL_8; // UK
        matrix[1][4] = Symbol.SYMBOL_9; // US
        // Row 2: IT DE UK ARG ARG → Combined 1+2 finds ARG at cols 3,4 from row 2
        matrix[2][0] = Symbol.SYMBOL_6; // IT
        matrix[2][1] = Symbol.SYMBOL_7; // DE
        matrix[2][2] = Symbol.SYMBOL_8; // UK
        matrix[2][3] = Symbol.SYMBOL_1; // ARG
        matrix[2][4] = Symbol.SYMBOL_1; // ARG

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Central ARG x3: 5*10 = 50, cells (1,0)(1,1)(1,2)
        // Combined 0+1 ARG x5: 100*10 = 1000, cells (1,0)(1,1)(1,2)(0,3)(0,4)
        // Combined 1+2 ARG x5: 100*10 = 1000, cells (1,0)(1,1)(1,2)(2,3)(2,4)
        // All three overlap on (1,0)(1,1)(1,2).
        // Combined 0+1 (1000) claims first → keeps cells.
        // Combined 1+2 (1000) → overlap → DISCARDED.
        // Central (50) → overlap → DISCARDED.

        List<SpinResult.Prize> argPrizes = prizes.stream()
                .filter(p -> p.getSymbol() == Symbol.SYMBOL_1)
                .toList();

        // Only ONE ARG prize should survive (the first combined line)
        assertEquals(1, argPrizes.size(),
                "Only one ARG prize should survive (no duplicates from overlapping lines)");

        SpinResult.Prize survivingPrize = argPrizes.get(0);
        assertEquals(5, survivingPrize.getCount(),
                "Surviving prize should be ARG x5 (highest count)");
        assertEquals(1000L, survivingPrize.getAmount(),
                "Surviving prize amount should be 1000 (100 * 10 bet)");

        // The surviving prize must be from a combined line, not Central
        assertTrue(survivingPrize.getLineName().startsWith("Combinada"),
                "Surviving prize should be from a combined line (higher payout), not Central");

        // Verify no duplicate ARG x5 prizes
        long totalAmount = prizes.stream().mapToLong(SpinResult.Prize::getAmount).sum();
        assertEquals(1000L, totalAmount,
                "Total should be exactly 1000 (one ARG x5, no duplicates)");
    }
}
