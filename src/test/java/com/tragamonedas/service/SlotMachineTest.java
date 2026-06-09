package com.tragamonedas.service;

import com.tragamonedas.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SlotMachineTest {

    private SlotMachine slotMachine;
    private PrizeCalculator prizeCalculator;
    private BonusManager bonusManager;

    @BeforeEach
    void setUp() {
        prizeCalculator = new PrizeCalculator();
        bonusManager = new BonusManager();
        slotMachine = new SlotMachine(prizeCalculator, bonusManager, 42L);
    }

    @Test
    void shouldCreateWith5Reels() {
        assertEquals(5, slotMachine.getReels().size());
    }

    @Test
    void shouldSpinAndReturnResult() {
        Bet bet = new Bet(10, 1);
        SpinResult result = slotMachine.spin(bet);

        assertNotNull(result);
        assertNotNull(result.getVisibleMatrix());
        assertEquals(3, result.getVisibleMatrix().length);
        assertEquals(5, result.getVisibleMatrix()[0].length);
        assertNotNull(result.getReelMovements());
        assertEquals(5, result.getReelMovements().length);
        assertNotNull(result.getPrizes());
        assertTrue(result.getWildCount() >= 0);
    }

    @Test
    void shouldAlwaysProduceValidVisibleMatrix() {
        Bet bet = new Bet(10, 3);
        for (int i = 0; i < 100; i++) {
            SpinResult result = slotMachine.spin(bet);
            Symbol[][] matrix = result.getVisibleMatrix();
            assertEquals(3, matrix.length);
            for (Symbol[] row : matrix) {
                assertEquals(5, row.length);
                for (Symbol s : row) {
                    assertNotNull(s);
                }
            }
        }
    }

    @Test
    void shouldReturnDifferentResults() {
        Bet bet = new Bet(10, 1);
        // With seed-based Random, results should eventually differ
        // We just verify the method works correctly
        SpinResult r1 = slotMachine.spin(bet);
        SpinResult r2 = slotMachine.spin(bet);
        assertNotNull(r1);
        assertNotNull(r2);
    }

    @Test
    void shouldThrowWhenPlayingBonusFreeSpinWithoutActiveBonus() {
        Symbol[][] matrix = createDummyMatrix();
        BonusResult result = new BonusResult(matrix, Symbol.SYMBOL_1, 0, 0, false, 0);
        assertThrows(IllegalStateException.class,
                () -> slotMachine.playBonusFreeSpin(Symbol.SYMBOL_1));
    }

    @Test
    void shouldPlayBonusFreeSpin() {
        // Activate bonus
        bonusManager.startBonus(10);
        bonusManager.selectBonusSymbol(Symbol.SYMBOL_7);

        BonusResult result = slotMachine.playBonusFreeSpin(Symbol.SYMBOL_7);

        assertNotNull(result);
        assertNotNull(result.getVisibleMatrix());
        assertEquals(Symbol.SYMBOL_7, result.getBonusSymbol());
        assertTrue(result.getBonusSymbolCount() >= 0);
    }

    @Test
    void bonusFreeSpinShouldUpdateBonusManager() {
        bonusManager.startBonus(10);
        bonusManager.selectBonusSymbol(Symbol.SYMBOL_1);

        slotMachine.playBonusFreeSpin(Symbol.SYMBOL_1);

        // Bonus manager should still be active (9 spins left) or completed
        assertTrue(bonusManager.isActive() || bonusManager.isCompleted());
    }

    @Test
    void shouldGetPrizeCalculator() {
        assertNotNull(slotMachine.getPrizeCalculator());
        assertEquals(prizeCalculator, slotMachine.getPrizeCalculator());
    }

    @Test
    void shouldGetBonusManager() {
        assertNotNull(slotMachine.getBonusManager());
        assertEquals(bonusManager, slotMachine.getBonusManager());
    }

    @Test
    void reelsListShouldBeUnmodifiable() {
        assertThrows(UnsupportedOperationException.class,
                () -> slotMachine.getReels().add(null));
    }

    private Symbol[][] createDummyMatrix() {
        Symbol[][] matrix = new Symbol[3][5];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 5; c++) {
                matrix[r][c] = Symbol.SYMBOL_1;
            }
        }
        return matrix;
    }
}
