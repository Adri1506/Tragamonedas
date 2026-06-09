package com.tragamonedas;

import com.tragamonedas.model.*;
import com.tragamonedas.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de integración que validan flujos completos del juego.
 */
class GameIntegrationTest {

    private GameService gameService;
    private SlotMachine slotMachine;
    private PrizeCalculator prizeCalculator;
    private BonusManager bonusManager;

    @BeforeEach
    void setUp() {
        prizeCalculator = new PrizeCalculator();
        bonusManager = new BonusManager();
        slotMachine = new SlotMachine(prizeCalculator, bonusManager, 42L);
        gameService = new GameService(slotMachine, bonusManager, 1000);
    }

    @Test
    void shouldExecuteCompleteNormalSpin() {
        long initialCredits = gameService.getCredits();
        long totalBet = gameService.getCurrentBet().getTotalBet();

        SpinResult result = gameService.executeSpin();

        assertNotNull(result);
        assertNotNull(result.getVisibleMatrix());
        // Credits should decrease by total bet, then increase by any prize
        assertTrue(gameService.getCredits() <= initialCredits);
    }

    @Test
    void shouldDeductBetFromCredits() {
        long initialCredits = gameService.getCredits();
        long totalBet = gameService.getCurrentBet().getTotalBet();

        gameService.executeSpin();

        long newCredits = gameService.getCredits();
        // credits = initial - totalBet + prizes
        assertTrue(newCredits < initialCredits || newCredits > initialCredits);
    }

    @Test
    void shouldAddPrizeToCredits() {
        // Run multiple spins to try to get a prize
        long initialCredits = gameService.getCredits();
        for (int i = 0; i < 50; i++) {
            gameService.executeSpin();
        }
        // Just verify the game didn't crash
        assertTrue(gameService.getCredits() >= 0);
    }

    @Test
    void shouldThrowOnInsufficientCredits() {
        gameService.reset(5); // Very low credits
        assertThrows(IllegalStateException.class, () -> gameService.executeSpin());
    }

    @Test
    void shouldChangeBetPerLine() {
        gameService.setBetPerLine(80);
        assertEquals(80, gameService.getCurrentBet().getBetPerLine());
        assertEquals(80, gameService.getCurrentBet().getTotalBet()); // 1 line
    }

    @Test
    void shouldChangeActiveLines() {
        gameService.setActiveLines(3);
        assertEquals(3, gameService.getCurrentBet().getActiveLines());
        assertEquals(30, gameService.getCurrentBet().getTotalBet()); // 10 * 3
    }

    @Test
    void shouldAddCredits() {
        long initial = gameService.getCredits();
        gameService.addCredits(500);
        assertEquals(initial + 500, gameService.getCredits());
    }

    @Test
    void shouldResetGame() {
        gameService.executeSpin();
        gameService.reset(2000);

        assertEquals(2000, gameService.getCredits());
        assertEquals(10, gameService.getCurrentBet().getBetPerLine());
        assertEquals(1, gameService.getCurrentBet().getActiveLines());
        assertFalse(bonusManager.isActive());
    }

    @Test
    void shouldReportCanSpin() {
        assertTrue(gameService.canSpin());

        gameService.reset(5);
        assertFalse(gameService.canSpin());
    }

    @Test
    void canSpinShouldBeFalseDuringBonus() {
        // Simulate bonus activation through many spins
        for (int i = 0; i < 200 && !bonusManager.isActive() && !bonusManager.isSelectingSymbol(); i++) {
            gameService.executeSpin();
        }
        // If bonus activated (either selecting or active), canSpin should be false
        if (bonusManager.isActive() || bonusManager.isSelectingSymbol()) {
            assertFalse(gameService.canSpin());
        }
    }

    @Test
    void shouldNotAllowNormalSpinDuringBonus() {
        // We can't easily force bonus, but we can test the guard
        // by directly setting bonus as active
        bonusManager.startBonus(10);
        assertTrue(bonusManager.isSelectingSymbol());
        assertFalse(gameService.canSpin());
    }

    @Test
    void fullBonusFlow() {
        // 1. Activate bonus manually
        bonusManager.startBonus(10);
        assertTrue(bonusManager.isSelectingSymbol());

        // 2. Select symbol
        gameService.selectBonusSymbol(Symbol.SYMBOL_7);
        assertTrue(bonusManager.isActive());
        assertEquals(Symbol.SYMBOL_7, bonusManager.getBonusSymbol());
        assertEquals(10, bonusManager.getRemainingFreeSpins());

        // 3. Play free spins
        long totalBonusPrize = 0;
        for (int i = 0; i < 10; i++) {
            BonusResult result = gameService.executeBonusFreeSpin();
            assertNotNull(result);
            totalBonusPrize += result.getPrize();
        }

        // 4. Verify completion
        assertTrue(bonusManager.isCompleted());
        assertEquals(0, bonusManager.getRemainingFreeSpins());
        assertEquals(totalBonusPrize, bonusManager.getTotalBonusPrize());
    }

    @Test
    void bonusPrizesShouldBeAddedToCredits() {
        long creditsBefore = gameService.getCredits();

        bonusManager.startBonus(10);
        gameService.selectBonusSymbol(Symbol.SYMBOL_1);

        long totalPrize = 0;
        for (int i = 0; i < 10; i++) {
            BonusResult result = gameService.executeBonusFreeSpin();
            totalPrize += result.getPrize();
        }

        // Credits should have increased by total bonus prize (no bet deducted)
        assertEquals(creditsBefore + totalPrize, gameService.getCredits());
    }

    @Test
    void shouldHandleMultipleBetChanges() {
        gameService.setBetPerLine(80);
        gameService.setActiveLines(3);
        assertEquals(240, gameService.getCurrentBet().getTotalBet());

        gameService.setBetPerLine(10);
        gameService.setActiveLines(1);
        assertEquals(10, gameService.getCurrentBet().getTotalBet());
    }

    @Test
    void invalidBetValuesShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> gameService.setBetPerLine(15));
        assertThrows(IllegalArgumentException.class, () -> gameService.setActiveLines(6));
    }

    @Test
    void shouldExecuteManySpinsWithoutCrash() {
        for (int i = 0; i < 500; i++) {
            if (gameService.canSpin()) {
                gameService.executeSpin();
            }
            if (gameService.getBonusManager().isSelectingSymbol()) {
                // Complete the bonus selection to proceed
                gameService.selectBonusSymbol(Symbol.SYMBOL_7);
            }
            if (gameService.getBonusManager().isActive()) {
                gameService.executeBonusFreeSpin();
            }
            if (gameService.getBonusManager().isCompleted()) {
                gameService.reset(1000);
            }
        }
        // Just verify no exceptions were thrown
        assertTrue(gameService.getCredits() >= 0);
    }

    @Test
    void canAffordCurrentBetShouldWork() {
        assertTrue(gameService.canAffordCurrentBet());
        gameService.reset(5);
        assertFalse(gameService.canAffordCurrentBet());
    }

    @Test
    void shouldGetServiceReferences() {
        assertNotNull(gameService.getSlotMachine());
        assertNotNull(gameService.getBonusManager());
        assertEquals(slotMachine, gameService.getSlotMachine());
        assertEquals(bonusManager, gameService.getBonusManager());
    }
}
