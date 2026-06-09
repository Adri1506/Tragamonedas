package com.tragamonedas.service;

import com.tragamonedas.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PrizeCalculatorTest {

    private PrizeCalculator calculator;
    private Bet defaultBet;

    @BeforeEach
    void setUp() {
        calculator = new PrizeCalculator();
        defaultBet = new Bet(10, 3);
    }

    @Test
    void shouldCalculateFiveOfAKind() {
        Bet oneLine = new Bet(10, 1);
        // Line order is CENTRAL first, so put SYMBOL_1 on row 1 (Central)
        Symbol[][] matrix = createAllSameRow(Symbol.SYMBOL_9, Symbol.SYMBOL_1, Symbol.SYMBOL_10);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, oneLine);
        assertFalse(prizes.isEmpty());
        assertEquals(1000L, prizes.stream().mapToLong(SpinResult.Prize::getAmount).sum());
    }

    @Test
    void shouldCalculateFourOfAKind() {
        Symbol[][] matrix = createMatrixWithMatch(Symbol.SYMBOL_4, 4);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, defaultBet);
        boolean hasFour = prizes.stream().anyMatch(p -> p.getCount() == 4);
        assertTrue(hasFour);
    }

    @Test
    void shouldCalculateThreeOfAKind() {
        Symbol[][] matrix = createMatrixWithMatch(Symbol.SYMBOL_3, 3);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, defaultBet);
        boolean hasThree = prizes.stream().anyMatch(p -> p.getCount() == 3);
        assertTrue(hasThree);
    }

    @Test
    void shouldHandleWildAsJoker() {
        // First symbol is WILD, next 4 are SYMBOL_1
        Symbol[][] matrix = createMatrixWithWildPrefix(Symbol.SYMBOL_1, 4);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, defaultBet);
        boolean hasMatch = prizes.stream().anyMatch(p -> p.getSymbol() == Symbol.SYMBOL_1 && p.getCount() >= 4);
        assertTrue(hasMatch);
    }

    @Test
    void shouldNotPayForOnlyOneSymbol() {
        Bet threeLines = new Bet(10, 3);
        Symbol[][] matrix = createMatrixNoMatch();
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, threeLines);
        assertTrue(prizes.isEmpty());
    }

    @Test
    void shouldCalculateScatterPrize() {
        long prize = calculator.calculateScatterPrize(Symbol.SYMBOL_1, 3, 10);
        assertEquals(50L, prize); // SYMBOL_1: 3x = 5 multiplier * 10 bet
    }

    @Test
    void shouldReturnZeroForLessThanTwoScatter() {
        long prize = calculator.calculateScatterPrize(Symbol.SYMBOL_1, 1, 10);
        assertEquals(0, prize);
    }

    @Test
    void shouldReturnZeroForUnknownScatterSymbol() {
        long prize = calculator.calculateScatterPrize(Symbol.WILD, 5, 10);
        assertEquals(0, prize);
    }

    @Test
    void shouldGetPaytableForSymbol() {
        var paytable = PrizeCalculator.getPaytableForSymbol(Symbol.SYMBOL_1);
        assertNotNull(paytable);
        assertEquals(5L, paytable.get(3));
        assertEquals(25L, paytable.get(4));
        assertEquals(100L, paytable.get(5));
    }

    @Test
    void shouldHavePaytableForNormalSymbols() {
        for (Symbol symbol : Symbol.values()) {
            if (symbol.isNormalSymbol()) {
                assertTrue(PrizeCalculator.hasPaytable(symbol),
                        "Missing paytable for " + symbol);
            }
        }
    }

    @Test
    void shouldRespectActiveLines() {
        Bet oneLine = new Bet(10, 1);
        // Line order is CENTRAL first, so put SYMBOL_1 on row 1 (Central)
        Symbol[][] matrix = createAllSameRow(Symbol.SYMBOL_9, Symbol.SYMBOL_1, Symbol.SYMBOL_10);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, oneLine);
        // Only line 1 (Central, row 1) active
        long total = prizes.stream().mapToLong(SpinResult.Prize::getAmount).sum();
        assertEquals(1000L, total); // SYMBOL_1 5x at bet 10 = 100 * 10 = 1000
    }

    @Test
    void shouldMultiplyByBetPerLine() {
        Bet highBet = new Bet(80, 3);
        Symbol[][] matrix = createAllSameRow(Symbol.SYMBOL_1, Symbol.SYMBOL_9, Symbol.SYMBOL_10);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, highBet);
        // 5 of SYMBOL_1 = 100x multiplier * 80 bet = 8000 per line
        // 5 of SYMBOL_9 = 2000x * 80 = 160000 per line
        // 5 of SYMBOL_10 = 10000x * 80 = 800000 per line
        long total = prizes.stream().mapToLong(SpinResult.Prize::getAmount).sum();
        assertTrue(total > 0);
        // Verify per-line calculation: 8000 + 160000 + 800000
        assertEquals(968000L, total); // 3 lines
    }

    @Test
    void shouldCountMultipleWinningLines() {
        // 3 líneas activas, ganando en 2 líneas diferentes
        Symbol[][] matrix = new Symbol[3][5];
        // Línea Superior (row 0): 3 SYMBOL_1 seguidos
        matrix[0][0] = Symbol.SYMBOL_1;
        matrix[0][1] = Symbol.SYMBOL_1;
        matrix[0][2] = Symbol.SYMBOL_1;
        matrix[0][3] = Symbol.SYMBOL_12; // Different to stop match
        matrix[0][4] = Symbol.SYMBOL_12;
        // Línea Central (row 1): 3 SYMBOL_4 seguidos
        matrix[1][0] = Symbol.SYMBOL_4;
        matrix[1][1] = Symbol.SYMBOL_4;
        matrix[1][2] = Symbol.SYMBOL_4;
        matrix[1][3] = Symbol.SYMBOL_12;
        matrix[1][4] = Symbol.SYMBOL_12;
        // Línea Inferior (row 2): sin premio
        matrix[2][0] = Symbol.SYMBOL_1;
        matrix[2][1] = Symbol.SYMBOL_2;
        matrix[2][2] = Symbol.SYMBOL_3;
        matrix[2][3] = Symbol.SYMBOL_4;
        matrix[2][4] = Symbol.SYMBOL_5;

        Bet bet = new Bet(10, 3); // 10 per line, 3 lines
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, bet);

        // Debe haber 2 premios (Superior y Central)
        assertEquals(2, prizes.size(), "Should have 2 winning lines");

        // Verificar que ambos premios están presentes
        boolean hasSuperior = prizes.stream().anyMatch(p -> "Superior".equals(p.getLineName()));
        boolean hasCentral = prizes.stream().anyMatch(p -> "Central".equals(p.getLineName()));
        assertTrue(hasSuperior, "Should have prize on Superior line");
        assertTrue(hasCentral, "Should have prize on Central line");

        // Verificar el total: SYMBOL_1 3x=5 * 10 = 50 + SYMBOL_4 3x=5 * 10 = 50 = 100
        long total = prizes.stream().mapToLong(SpinResult.Prize::getAmount).sum();
        assertEquals(100L, total);
    }

    @Test
    void shouldNotPayForTwoSymbolsWithWild() {
        Bet threeLines = new Bet(10, 3);
        Symbol[][] matrix = new Symbol[3][5];
        // Línea Superior: WILD + SYMBOL_7 + otros todos diferentes entre sí
        matrix[0][0] = Symbol.WILD;
        matrix[0][1] = Symbol.SYMBOL_7;
        matrix[0][2] = Symbol.SYMBOL_1;
        matrix[0][3] = Symbol.SYMBOL_2;
        matrix[0][4] = Symbol.SYMBOL_3;
        // Línea Central e Inferior: sin premio
        matrix[1][0] = Symbol.SYMBOL_4;
        matrix[1][1] = Symbol.SYMBOL_5;
        matrix[1][2] = Symbol.SYMBOL_6;
        matrix[1][3] = Symbol.SYMBOL_7;
        matrix[1][4] = Symbol.SYMBOL_8;
        matrix[2][0] = Symbol.SYMBOL_9;
        matrix[2][1] = Symbol.SYMBOL_10;
        matrix[2][2] = Symbol.SYMBOL_11;
        matrix[2][3] = Symbol.SYMBOL_12;
        matrix[2][4] = Symbol.SYMBOL_1;

        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, threeLines);
        // WILD + SYMBOL_7 = 2 matching, but WILD doesn't count for 2
        assertTrue(prizes.isEmpty(), "Should not pay for 2 symbols with WILD");
    }

    @Test
    void shouldPayForThreeSymbolsWithWild() {
        Bet threeLines = new Bet(10, 3);
        Symbol[][] matrix = new Symbol[3][5];
        // Línea Superior: SYMBOL_7 + WILD + WILD + otros diferentes
        matrix[0][0] = Symbol.SYMBOL_7;
        matrix[0][1] = Symbol.WILD;
        matrix[0][2] = Symbol.WILD;
        matrix[0][3] = Symbol.SYMBOL_1;
        matrix[0][4] = Symbol.SYMBOL_2;
        // Línea Central e Inferior: sin premio
        matrix[1][0] = Symbol.SYMBOL_3;
        matrix[1][1] = Symbol.SYMBOL_4;
        matrix[1][2] = Symbol.SYMBOL_5;
        matrix[1][3] = Symbol.SYMBOL_6;
        matrix[1][4] = Symbol.SYMBOL_7;
        matrix[2][0] = Symbol.SYMBOL_8;
        matrix[2][1] = Symbol.SYMBOL_9;
        matrix[2][2] = Symbol.SYMBOL_10;
        matrix[2][3] = Symbol.SYMBOL_11;
        matrix[2][4] = Symbol.SYMBOL_12;

        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, threeLines);
        // SYMBOL_7 + WILD + WILD = 3 matching, should pay 3x for SYMBOL_7
        assertFalse(prizes.isEmpty(), "Should pay for 3 symbols with WILD");
        assertEquals(1, prizes.size());
        assertEquals(Symbol.SYMBOL_7, prizes.get(0).getSymbol());
        assertEquals(3, prizes.get(0).getCount());
        assertEquals(300L, prizes.get(0).getAmount()); // 30 multiplier * 10 bet
    }

    @Test
    void shouldFindWildsOnBothSides() {
        // Central: SYMBOL_3 + WILD + WILD + SYMBOL_5 + SYMBOL_6
        // SYMBOL_3 at pos 0: left=none, right=WILD(1)+WILD(2) => count=3
        Bet oneLine = new Bet(10, 1);
        Symbol[][] matrix = new Symbol[3][5];
        matrix[1][0] = Symbol.SYMBOL_3;
        matrix[1][1] = Symbol.WILD;
        matrix[1][2] = Symbol.WILD;
        matrix[1][3] = Symbol.SYMBOL_5;
        matrix[1][4] = Symbol.SYMBOL_6;
        // Fill other rows with distinct symbols
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = Symbol.SYMBOL_12;
            matrix[2][col] = Symbol.SYMBOL_12;
        }

        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, oneLine);
        assertFalse(prizes.isEmpty(), "Should find 3 SYMBOL_3 with WILDs on the right");
        assertEquals(Symbol.SYMBOL_3, prizes.get(0).getSymbol());
        assertEquals(3, prizes.get(0).getCount());
    }

    @Test
    void shouldMatchWildsSurroundingSymbol() {
        // Central: SYMBOL_6 + SYMBOL_5 + WILD + SYMBOL_6 + WILD
        // SYMBOL_6 at pos 0: right=SYMBOL_5(stop) => count=1
        // SYMBOL_5 at pos 1: left=SYMBOL_6(stop), right=WILD(1)+SYMBOL_6(stop) => count=2 (with WILD, no pay)
        // SYMBOL_6 at pos 3: left=WILD(1)+SYMBOL_5(stop)=2, right=WILD(1)=2 => count=3
        Bet oneLine = new Bet(10, 1);
        Symbol[][] matrix = new Symbol[3][5];
        matrix[1][0] = Symbol.SYMBOL_6;
        matrix[1][1] = Symbol.SYMBOL_5;
        matrix[1][2] = Symbol.WILD;
        matrix[1][3] = Symbol.SYMBOL_6;
        matrix[1][4] = Symbol.WILD;
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = Symbol.SYMBOL_12;
            matrix[2][col] = Symbol.SYMBOL_12;
        }

        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, oneLine);
        assertFalse(prizes.isEmpty(), "Should find 3 SYMBOL_6 with WILDs on both sides");
        assertEquals(Symbol.SYMBOL_6, prizes.get(0).getSymbol());
        assertEquals(3, prizes.get(0).getCount());
    }

    @Test
    void shouldMatchFourWithInterleavedWilds() {
        // Central: SYMBOL_4 + WILD + SYMBOL_4 + WILD + SYMBOL_6
        // SYMBOL_4 at pos 0: right=WILD(1)+SYMBOL_4(2)+WILD(3)=4 => count=4
        // SYMBOL_4 at pos 2: left=WILD(1)+SYMBOL_4(2)=3, right=WILD(1)+SYMBOL_6(stop)=4 => count=4
        Bet oneLine = new Bet(10, 1);
        Symbol[][] matrix = new Symbol[3][5];
        matrix[1][0] = Symbol.SYMBOL_4;
        matrix[1][1] = Symbol.WILD;
        matrix[1][2] = Symbol.SYMBOL_4;
        matrix[1][3] = Symbol.WILD;
        matrix[1][4] = Symbol.SYMBOL_6;
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = Symbol.SYMBOL_12;
            matrix[2][col] = Symbol.SYMBOL_12;
        }

        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, oneLine);
        assertFalse(prizes.isEmpty(), "Should find 4 SYMBOL_4 with interleaved WILDs");
        assertEquals(Symbol.SYMBOL_4, prizes.get(0).getSymbol());
        assertEquals(4, prizes.get(0).getCount());
    }

    private Symbol[][] createAllSameRow(Symbol s1, Symbol s2, Symbol s3) {
        Symbol[][] matrix = new Symbol[3][5];
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = s1;
            matrix[1][col] = s2;
            matrix[2][col] = s3;
        }
        return matrix;
    }

    private Symbol[][] createMatrixWithMatch(Symbol symbol, int count) {
        Symbol[][] matrix = new Symbol[3][5];
        for (int col = 0; col < 5; col++) {
            if (col < count) {
                matrix[0][col] = symbol;
            } else {
                matrix[0][col] = Symbol.SYMBOL_12; // Different symbol to stop matching
            }
            matrix[1][col] = Symbol.SYMBOL_9;
            matrix[2][col] = Symbol.SYMBOL_10;
        }
        return matrix;
    }

    private Symbol[][] createMatrixWithWildPrefix(Symbol symbol, int normalCount) {
        Symbol[][] matrix = new Symbol[3][5];
        // Row 0: WILD, WILD, then normal symbols
        int wildCount = 5 - normalCount;
        for (int col = 0; col < 5; col++) {
            if (col < wildCount) {
                matrix[0][col] = Symbol.WILD;
            } else {
                matrix[0][col] = symbol;
            }
            matrix[1][col] = Symbol.SYMBOL_9;
            matrix[2][col] = Symbol.SYMBOL_10;
        }
        return matrix;
    }

    private Symbol[][] createMatrixNoMatch() {
        Symbol[][] matrix = new Symbol[3][5];
        Symbol[] row0 = {Symbol.SYMBOL_1, Symbol.SYMBOL_2, Symbol.SYMBOL_3, Symbol.SYMBOL_4, Symbol.SYMBOL_5};
        Symbol[] row1 = {Symbol.SYMBOL_6, Symbol.SYMBOL_7, Symbol.SYMBOL_8, Symbol.SYMBOL_9, Symbol.SYMBOL_10};
        Symbol[] row2 = {Symbol.SYMBOL_11, Symbol.SYMBOL_12, Symbol.SYMBOL_1, Symbol.SYMBOL_2, Symbol.SYMBOL_3};
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = row0[col];
            matrix[1][col] = row1[col];
            matrix[2][col] = row2[col];
        }
        return matrix;
    }

    // === Tests para líneas combinadas ===

    @Test
    void shouldCalculateCombinedLinePrize01() {
        // Línea combinada 0+1: en cada columna, si SYMBOL_7 aparece en fila 0 O fila 1, cuenta
        // Usamos patrón alterno para que ninguna línea estándar gane primero
        // Fila 0: S7   S12  S7   S12  S7   → sin 2 consecutivos → no gana Superior
        // Fila 1: S12  S7   S12  S7   S12  → sin 2 consecutivos → no gana Central
        // Fila 2: S4   S4   S4   S4   S4   → gana Inferior, reclama fila 2
        // Combinada 1+2: S7 alterna entre filas 0 y 1 → 5 consecutivos
        Symbol[][] matrix = new Symbol[3][5];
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
            matrix[2][col] = Symbol.SYMBOL_4;
        }
        // 5 líneas activas para incluir la combinada 1+2
        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Debe haber un premio en "Combinada 1+2"
        boolean hasCombined = prizes.stream()
                .anyMatch(p -> "Combinada 1+2".equals(p.getLineName()) && p.getSymbol() == Symbol.SYMBOL_7 && p.getCount() == 5);
        assertTrue(hasCombined, "Should find 5 SYMBOL_7 on combined line 0+1");
    }

    @Test
    void shouldCalculateCombinedLinePrize12() {
        // Línea combinada 2+3: en cada columna, si SYMBOL_4 aparece en fila 1 O fila 2, cuenta
        // Fila 0: S1   S1   S1   S1   S1   → gana Superior, reclama fila 0
        // Fila 1: S4   S5   S4   S9   S8   → sin 2 consecutivos S4 → no gana Central
        // Fila 2: S5   S4   S5   S4   S6   → sin 2 consecutivos → no gana Inferior
        // Combinada 2+3: S4 alterna entre filas 1 y 2, cols 0-3 → 4 consecutivos
        Symbol[][] matrix = new Symbol[3][5];
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = Symbol.SYMBOL_1;
        }
        matrix[1][0] = Symbol.SYMBOL_4;
        matrix[1][1] = Symbol.SYMBOL_5;
        matrix[1][2] = Symbol.SYMBOL_4;
        matrix[1][3] = Symbol.SYMBOL_9;
        matrix[1][4] = Symbol.SYMBOL_8;
        matrix[2][0] = Symbol.SYMBOL_5;
        matrix[2][1] = Symbol.SYMBOL_4;
        matrix[2][2] = Symbol.SYMBOL_5;
        matrix[2][3] = Symbol.SYMBOL_4;
        matrix[2][4] = Symbol.SYMBOL_6;

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        boolean hasCombined = prizes.stream()
                .anyMatch(p -> "Combinada 2+3".equals(p.getLineName()) && p.getSymbol() == Symbol.SYMBOL_4 && p.getCount() == 4);
        assertTrue(hasCombined, "Should find 4 SYMBOL_4 on combined line 1+2");
    }

    @Test
    void shouldNotPayOnCombinedLineWithoutMatch() {
        // Combinada 1+2: sin símbolos repetidos en filas 0 y 1
        Symbol[][] matrix = new Symbol[3][5];
        Symbol[] row0 = {Symbol.SYMBOL_1, Symbol.SYMBOL_2, Symbol.SYMBOL_3, Symbol.SYMBOL_4, Symbol.SYMBOL_5};
        Symbol[] row1 = {Symbol.SYMBOL_6, Symbol.SYMBOL_7, Symbol.SYMBOL_8, Symbol.SYMBOL_9, Symbol.SYMBOL_10};
        Symbol[] row2 = {Symbol.SYMBOL_11, Symbol.SYMBOL_12, Symbol.SYMBOL_1, Symbol.SYMBOL_2, Symbol.SYMBOL_3};
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = row0[col];
            matrix[1][col] = row1[col];
            matrix[2][col] = row2[col];
        }

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // No debe haber premio en líneas combinadas
        boolean hasCombinedPrize = prizes.stream()
                .anyMatch(p -> p.getLineName() != null && p.getLineName().startsWith("Combinada"));
        assertFalse(hasCombinedPrize, "Should not pay on combined lines without consecutive match");
    }

    @Test
    void shouldHandleWildOnCombinedLine() {
        // Combinada 1+2 (rows 0,1): S1 alterna entre filas con WILD en fila 1
        // Fila 0: S1  S2  S1  S2  S1   → sin 2 consecutivos → no gana Superior
        // Fila 1: S2  S1  S2  WILD S1  → sin 2 consecutivos → no gana Central
        // Fila 2: S12 S12 S12 S12 S12   → gana Inferior, reclama fila 2
        // Combinada 1+2: S1 aparece en cada columna (alternando filas), WILD en col 3 fila 1
        Symbol[][] matrix = new Symbol[3][5];
        matrix[0][0] = Symbol.SYMBOL_1;
        matrix[0][1] = Symbol.SYMBOL_2;
        matrix[0][2] = Symbol.SYMBOL_1;
        matrix[0][3] = Symbol.SYMBOL_2;
        matrix[0][4] = Symbol.SYMBOL_1;
        matrix[1][0] = Symbol.SYMBOL_2;
        matrix[1][1] = Symbol.SYMBOL_1;
        matrix[1][2] = Symbol.SYMBOL_2;
        matrix[1][3] = Symbol.WILD;
        matrix[1][4] = Symbol.SYMBOL_1;
        for (int col = 0; col < 5; col++) {
            matrix[2][col] = Symbol.SYMBOL_12;
        }

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        boolean hasCombined = prizes.stream()
                .anyMatch(p -> "Combinada 1+2".equals(p.getLineName()) && p.getSymbol() == Symbol.SYMBOL_1 && p.getCount() == 5);
        assertTrue(hasCombined, "Should find 5 SYMBOL_1 with WILD on combined line 1+2");
    }

    @Test
    void shouldSelectBestSymbolOnCombinedLine() {
        // Combinada 1+2: mix de SYMBOL_3 y SYMBOL_7 donde SYMBOL_7 tiene mejor secuencia
        // Fila 0: S7  S12 S7  S3  S12  → sin 2 consecutivos → no gana Superior
        // Fila 1: S12 S7  S12 S5  S6   → sin 2 consecutivos → no gana Central
        // Fila 2: S11 S11 S11 S11 S11  → gana Inferior, reclama fila 2
        // Combinada 1+2:
        //   col0: S7(f0) → S7 found
        //   col1: S7(f1) → S7 found
        //   col2: S7(f0) → S7 found
        //   col3: S3(f0), S5(f1) → S7 not found → break
        //   → S7: 3 consecutivos (cols 0-2)
        Symbol[][] matrix = new Symbol[3][5];
        matrix[0][0] = Symbol.SYMBOL_7;
        matrix[0][1] = Symbol.SYMBOL_12;
        matrix[0][2] = Symbol.SYMBOL_7;
        matrix[0][3] = Symbol.SYMBOL_3;
        matrix[0][4] = Symbol.SYMBOL_12;
        matrix[1][0] = Symbol.SYMBOL_12;
        matrix[1][1] = Symbol.SYMBOL_7;
        matrix[1][2] = Symbol.SYMBOL_12;
        matrix[1][3] = Symbol.SYMBOL_5;
        matrix[1][4] = Symbol.SYMBOL_6;
        for (int col = 0; col < 5; col++) {
            matrix[2][col] = Symbol.SYMBOL_11;
        }

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        boolean hasCombined = prizes.stream()
                .anyMatch(p -> "Combinada 1+2".equals(p.getLineName()) && p.getSymbol() == Symbol.SYMBOL_7 && p.getCount() >= 3);
        assertTrue(hasCombined, "Should find best symbol (SYMBOL_7 x 3) on combined line");
    }

    // === Tests para múltiples premios en líneas combinadas ===

    @Test
    void shouldReturnMultiplePrizesOnCombinedLine() {
        // Combinada 1+2 (rows 0,1): dos símbolos con secuencias válidas
        // Fila 0: BRA, ARG, BRA, MEX, ARG  → sin 2 consecutivos → no gana Superior
        // Fila 1: BRA, BRA, ARG, ARG, UK   → BRA 2x sin wild, no paga; ARG 2x sin wild, no paga
        // Fila 2: Filler distinto → no gana Inferior
        // Combinada 1+2:
        //   ARG en cols 1(row0), 2(row1), 3(row1), 4(row0) → 4 consecutivos → ARG 4x = 25 * bet
        //   BRA en cols 0(ambas filas), 1(row1), 2(row0) → 3 consecutivos → BRA 3x = 5 * bet
        Symbol[][] matrix = new Symbol[3][5];
        // Fila 0: BRA, ARG, BRA, MEX, ARG
        matrix[0][0] = Symbol.SYMBOL_2; // BRA
        matrix[0][1] = Symbol.SYMBOL_1; // ARG
        matrix[0][2] = Symbol.SYMBOL_2; // BRA
        matrix[0][3] = Symbol.SYMBOL_3; // MEX
        matrix[0][4] = Symbol.SYMBOL_1; // ARG
        // Fila 1: BRA, BRA, ARG, ARG, UK
        matrix[1][0] = Symbol.SYMBOL_2; // BRA
        matrix[1][1] = Symbol.SYMBOL_2; // BRA
        matrix[1][2] = Symbol.SYMBOL_1; // ARG
        matrix[1][3] = Symbol.SYMBOL_1; // ARG
        matrix[1][4] = Symbol.SYMBOL_8; // UK
        // Fila 2: filler sin premio
        for (int col = 0; col < 5; col++) {
            matrix[2][col] = Symbol.SYMBOL_12;
        }

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Algoritmo unificado: cada línea retorna el MEJOR premio (1 por línea).
        // Combinada 1+2: ARG 4x gana sobre BRA 3x por mayor cantidad.
        List<SpinResult.Prize> combinedPrizes = prizes.stream()
                .filter(p -> "Combinada 1+2".equals(p.getLineName()))
                .toList();

        assertEquals(1, combinedPrizes.size(), "Should have 1 prize on combined line (best only)");

        // El mejor premio es ARG 4x (count 4 > count 3)
        assertEquals(Symbol.SYMBOL_1, combinedPrizes.get(0).getSymbol());
        assertEquals(4, combinedPrizes.get(0).getCount());
        assertEquals(250L, combinedPrizes.get(0).getAmount()); // 25 multiplier * 10 bet
    }

    @Test
    void shouldReturnSinglePrizeOnCombinedLineWhenOnlyOneSymbolWins() {
        // Combinada 1+2 (rows 0,1): solo SYMBOL_7 tiene secuencia consecutiva >= 2
        // Fila 0: S7, S3,  S7, S4, S5   → sin 2 consecutivos → no gana Superior
        // Fila 1: S6, S7,  S8, S9, S10  → sin 2 consecutivos → no gana Central
        // Fila 2: filler sin premio
        // Combinada 1+2: S7 en cols 0(row0), 1(row1), 2(row0) → 3 consecutivos
        // Otros símbolos aparecen solo 1 vez → no forman secuencia
        Symbol[][] matrix = new Symbol[3][5];
        matrix[0][0] = Symbol.SYMBOL_7;
        matrix[0][1] = Symbol.SYMBOL_3;
        matrix[0][2] = Symbol.SYMBOL_7;
        matrix[0][3] = Symbol.SYMBOL_4;
        matrix[0][4] = Symbol.SYMBOL_5;
        matrix[1][0] = Symbol.SYMBOL_6;
        matrix[1][1] = Symbol.SYMBOL_7;
        matrix[1][2] = Symbol.SYMBOL_8;
        matrix[1][3] = Symbol.SYMBOL_9;
        matrix[1][4] = Symbol.SYMBOL_10;
        for (int col = 0; col < 5; col++) {
            matrix[2][col] = Symbol.SYMBOL_11;
        }

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        List<SpinResult.Prize> combinedPrizes = prizes.stream()
                .filter(p -> "Combinada 1+2".equals(p.getLineName()))
                .toList();

        assertEquals(1, combinedPrizes.size(), "Should have exactly 1 prize on combined line");
        assertEquals(Symbol.SYMBOL_7, combinedPrizes.get(0).getSymbol());
        assertEquals(3, combinedPrizes.get(0).getCount());
    }

    @Test
    void shouldReturnEmptyListOnCombinedLineWithNoWins() {
        // Todas las filas tienen símbolos sin repetición en ningún par de filas
        Symbol[][] matrix = new Symbol[3][5];
        // Fila 0: todos distintos, sin repetir en fila 1
        matrix[0][0] = Symbol.SYMBOL_1;
        matrix[0][1] = Symbol.SYMBOL_2;
        matrix[0][2] = Symbol.SYMBOL_3;
        matrix[0][3] = Symbol.SYMBOL_4;
        matrix[0][4] = Symbol.SYMBOL_5;
        // Fila 1: todos distintos, sin repetir en filas 0 ni 2
        matrix[1][0] = Symbol.SYMBOL_6;
        matrix[1][1] = Symbol.SYMBOL_7;
        matrix[1][2] = Symbol.SYMBOL_8;
        matrix[1][3] = Symbol.SYMBOL_9;
        matrix[1][4] = Symbol.SYMBOL_10;
        // Fila 2: copia de fila 0 (igual contenido pero misma fila que 0 → no repite con fila 1)
        // Combinada 1+2 ve filas 1 y 2: [S6/S1, S7/S2, S8/S3, S9/S4, S10/S5] → todos distintos
        // Combinada 0+1 ve filas 0 y 1: [S1/S6, S2/S7, S3/S8, S4/S9, S5/S10] → todos distintos
        matrix[2][0] = Symbol.SYMBOL_1;
        matrix[2][1] = Symbol.SYMBOL_2;
        matrix[2][2] = Symbol.SYMBOL_3;
        matrix[2][3] = Symbol.SYMBOL_4;
        matrix[2][4] = Symbol.SYMBOL_5;

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        List<SpinResult.Prize> combinedPrizes = prizes.stream()
                .filter(p -> p.getLineName() != null && p.getLineName().startsWith("Combinada"))
                .toList();

        assertTrue(combinedPrizes.isEmpty(), "Should have no prizes on combined lines with no consecutive matches");
    }

    // === Test de anti-doble-conteo ===

    @Test
    void shouldNotDoubleCountBetweenStandardAndCombined() {
        // Con cell claiming, si un premio de línea estándar y uno combinado
        // comparten celdas de la matriz, solo el de mayor ganancia se mantiene.
        // Fila 0: S7  S7  S7  S7  S7   → gana Superior (5 S7)
        // Fila 1: S12 S12 S12 S12 S12  → gana Central (5 S12)
        // Fila 2: S12 S12 S12 S12 S12  → gana Inferior (5 S12)
        // Combinada 1+2 (rows 0,1): S7 disponible en cada columna (row 0) → S7 x5
        //   PERO row 0 ya fue reclamada por Superior → DESCARTADO
        // Combinada 2+3 (rows 1,2): S12 disponible en cada columna → S12 x5
        //   PERO row 1 ya fue reclamada por Central → DESCARTADO
        Symbol[][] matrix = new Symbol[3][5];
        for (int col = 0; col < 5; col++) {
            matrix[0][col] = Symbol.SYMBOL_7;
            matrix[1][col] = Symbol.SYMBOL_12;
            matrix[2][col] = Symbol.SYMBOL_12;
        }

        Bet fiveLines = new Bet(10, 5);
        List<SpinResult.Prize> prizes = calculator.calculateLinePrizes(matrix, fiveLines);

        // Debe haber 3 premios (las 3 líneas estándar), las combinadas se descartan
        assertEquals(3, prizes.size(), "Should have 3 prizes (standard lines only, combined lines overlap)");

        // Verificar que hay premios estándar
        boolean hasSuperior = prizes.stream().anyMatch(p -> "Superior".equals(p.getLineName()));
        boolean hasCentral = prizes.stream().anyMatch(p -> "Central".equals(p.getLineName()));
        boolean hasInferior = prizes.stream().anyMatch(p -> "Inferior".equals(p.getLineName()));
        assertTrue(hasSuperior, "Should have prize on Superior line");
        assertTrue(hasCentral, "Should have prize on Central line");
        assertTrue(hasInferior, "Should have prize on Inferior line");

        // Verificar que NO hay premios combinados (sus celdas se superponen con las estándar)
        boolean hasCombined = prizes.stream()
                .anyMatch(p -> p.getLineName() != null && p.getLineName().startsWith("Combinada"));
        assertFalse(hasCombined, "Combined lines should be discarded (cells overlap with standard lines)");
    }
}
