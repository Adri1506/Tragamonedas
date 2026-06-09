package com.tragamonedas.service;

import com.tragamonedas.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BonusGameTest {

    private BonusGame game;

    @BeforeEach
    void setUp() {
        game = new BonusGame();
    }

    @Test
    void shouldStartInactive() {
        assertEquals(BonusGame.State.INACTIVE, game.getState());
        assertNull(game.getBonusSymbol());
        assertEquals(0, game.getRemainingFreeSpins());
        assertEquals(0, game.getTotalBonusPrize());
        assertTrue(game.getBonusResults().isEmpty());
    }

    @Test
    void shouldTransitionToSelectingSymbol() {
        game.startBonusSelection();
        assertEquals(BonusGame.State.SELECTING_SYMBOL, game.getState());
        assertTrue(game.isSelectingSymbol());
    }

    @Test
    void shouldThrowWhenStartingFromWrongState() {
        game.startBonusSelection();
        assertThrows(IllegalStateException.class, () -> game.startBonusSelection());
    }

    @Test
    void shouldSelectBonusSymbol() {
        game.startBonusSelection();
        game.selectBonusSymbol(Symbol.SYMBOL_7);

        assertEquals(BonusGame.State.FREE_SPINS_ACTIVE, game.getState());
        assertEquals(Symbol.SYMBOL_7, game.getBonusSymbol());
        assertEquals(10, game.getRemainingFreeSpins());
        assertEquals(10, game.getTotalFreeSpins());
        assertTrue(game.isActive());
    }

    @Test
    void shouldRejectNullSymbol() {
        game.startBonusSelection();
        assertThrows(IllegalArgumentException.class, () -> game.selectBonusSymbol(null));
    }

    @Test
    void shouldRejectWildAsBonusSymbol() {
        game.startBonusSelection();
        assertThrows(IllegalArgumentException.class, () -> game.selectBonusSymbol(Symbol.WILD));
    }

    @Test
    void shouldThrowWhenSelectingFromWrongState() {
        assertThrows(IllegalStateException.class, () -> game.selectBonusSymbol(Symbol.SYMBOL_1));
    }

    @Test
    void shouldProcessFreeSpin() {
        game.startBonusSelection();
        game.selectBonusSymbol(Symbol.SYMBOL_1);

        Symbol[][] matrix = createDummyMatrix();
        BonusResult result = new BonusResult(matrix, Symbol.SYMBOL_1, 3, 100, false, 0);

        game.playFreeSpin(result);

        assertEquals(9, game.getRemainingFreeSpins());
        assertEquals(100, game.getTotalBonusPrize());
        assertEquals(1, game.getBonusResults().size());
    }

    @Test
    void shouldHandleReTrigger() {
        game.startBonusSelection();
        game.selectBonusSymbol(Symbol.SYMBOL_1);

        Symbol[][] matrix = createDummyMatrix();
        BonusResult result = new BonusResult(matrix, Symbol.SYMBOL_1, 2, 50, true, 3);

        game.playFreeSpin(result);

        // 10 + 10 (retrigger) - 0 (retrigger doesn't decrement) = 20
        assertEquals(20, game.getRemainingFreeSpins());
        assertEquals(20, game.getTotalFreeSpins());
        assertEquals(50, game.getTotalBonusPrize());
    }

    @Test
    void shouldCompleteWhenSpinsExhausted() {
        game.startBonusSelection();
        game.selectBonusSymbol(Symbol.SYMBOL_1);

        Symbol[][] matrix = createDummyMatrix();
        for (int i = 0; i < 10; i++) {
            BonusResult result = new BonusResult(matrix, Symbol.SYMBOL_1, 0, 0, false, 0);
            game.playFreeSpin(result);
        }

        assertEquals(BonusGame.State.COMPLETED, game.getState());
        assertEquals(0, game.getRemainingFreeSpins());
        assertTrue(game.isCompleted());
    }

    @Test
    void shouldThrowOnFreeSpinFromWrongState() {
        Symbol[][] matrix = createDummyMatrix();
        BonusResult result = new BonusResult(matrix, Symbol.SYMBOL_1, 0, 0, false, 0);
        assertThrows(IllegalStateException.class, () -> game.playFreeSpin(result));
    }

    @Test
    void shouldForceComplete() {
        game.startBonusSelection();
        game.forceComplete();
        assertEquals(BonusGame.State.COMPLETED, game.getState());
    }

    @Test
    void shouldForceCompleteDuringFreeSpins() {
        game.startBonusSelection();
        game.selectBonusSymbol(Symbol.SYMBOL_1);
        game.forceComplete();
        assertEquals(BonusGame.State.COMPLETED, game.getState());
        assertEquals(0, game.getRemainingFreeSpins());
    }

    @Test
    void shouldReset() {
        game.startBonusSelection();
        game.selectBonusSymbol(Symbol.SYMBOL_1);
        game.reset();

        assertEquals(BonusGame.State.INACTIVE, game.getState());
        assertNull(game.getBonusSymbol());
        assertEquals(0, game.getRemainingFreeSpins());
        assertEquals(0, game.getTotalBonusPrize());
        assertTrue(game.getBonusResults().isEmpty());
    }

    @Test
    void shouldAccumulatePrizes() {
        game.startBonusSelection();
        game.selectBonusSymbol(Symbol.SYMBOL_1);

        Symbol[][] matrix = createDummyMatrix();
        BonusResult r1 = new BonusResult(matrix, Symbol.SYMBOL_1, 2, 50, false, 0);
        BonusResult r2 = new BonusResult(matrix, Symbol.SYMBOL_1, 3, 100, false, 0);
        BonusResult r3 = new BonusResult(matrix, Symbol.SYMBOL_1, 1, 0, false, 0);

        game.playFreeSpin(r1);
        game.playFreeSpin(r2);
        game.playFreeSpin(r3);

        assertEquals(150, game.getTotalBonusPrize());
        assertEquals(7, game.getRemainingFreeSpins());
    }

    @Test
    void bonusResultsShouldBeUnmodifiable() {
        game.startBonusSelection();
        game.selectBonusSymbol(Symbol.SYMBOL_1);

        Symbol[][] matrix = createDummyMatrix();
        BonusResult result = new BonusResult(matrix, Symbol.SYMBOL_1, 0, 0, false, 0);
        game.playFreeSpin(result);

        assertThrows(UnsupportedOperationException.class,
                () -> game.getBonusResults().add(result));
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
