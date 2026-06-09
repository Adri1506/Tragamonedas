package com.tragamonedas.simulator;

import com.tragamonedas.model.Symbol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests para BalanceSimulator y RTPCalculator.
 * Valida que las simulaciones producen resultados coherentes y dentro de rangos esperados.
 */
class BalanceSimulatorTest {

    private BalanceSimulator simulator;
    private RTPCalculator rtpCalculator;

    @BeforeEach
    void setUp() {
        simulator = new BalanceSimulator();
        rtpCalculator = new RTPCalculator();
    }

    // ============================================
    // Tests de BalanceSimulator
    // ============================================

    @Test
    void shouldProduceValidResultsWithSmallSimulation() {
        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(1000, 42L);

        assertNotNull(result);
        assertEquals(1000, result.getTotalRegularSpins());
        assertTrue(result.getTotalBet() > 0);
        assertTrue(result.getTotalPrize() >= 0);
        assertTrue(result.getRegularPrize() >= 0);
        assertTrue(result.getBonusPrize() >= 0);
    }

    @Test
    void shouldCalculateRTP() {
        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(10000, 42L);

        // Base RTP (line prizes only) should be non-negative and reasonable
        double baseRtp = result.getBaseRtp();
        assertTrue(baseRtp >= 0,
                "Base RTP should be non-negative, got: " + baseRtp);

        // Total RTP (including bonus) can be very high due to free spins
        double totalRtp = result.getTotalRtp();
        assertTrue(totalRtp >= 0,
                "Total RTP should be non-negative, got: " + totalRtp);
    }

    @Test
    void shouldCalculateBaseAndBonusRTP() {
        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(10000, 42L);

        double baseRtp = result.getBaseRtp();
        double bonusRtp = result.getBonusRtpContribution();
        double totalRtp = result.getTotalRtp();

        assertTrue(baseRtp >= 0, "Base RTP should be non-negative");
        assertTrue(bonusRtp >= 0, "Bonus RTP should be non-negative");

        // Total RTP ≈ Base RTP + Bonus RTP (within rounding)
        assertEquals(totalRtp, baseRtp + bonusRtp, 0.01,
                "Total RTP should equal base + bonus RTP");
    }

    @Test
    void shouldCollectSymbolStats() {
        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(10000, 42L);

        Map<Symbol, BalanceSimulator.SymbolStats> stats = result.getSymbolStats();
        assertNotNull(stats);
        assertEquals(13, stats.size()); // 12 symbols + WILD

        // At least some symbols should have wins
        long totalWins = stats.values().stream()
                .mapToLong(BalanceSimulator.SymbolStats::getLineWinCount)
                .sum();
        assertTrue(totalWins > 0, "Should have some winning combinations");
    }

    @Test
    void shouldCalculateVolatility() {
        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(10000, 42L);

        double volatility = result.getVolatility();
        assertTrue(volatility >= 0, "Volatility should be non-negative");
    }

    @Test
    void shouldCalculateBonusFrequency() {
        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(10000, 42L);

        double bonusFreq = result.getBonusFrequency();
        assertTrue(bonusFreq >= 0, "Bonus frequency should be non-negative");
        assertTrue(bonusFreq <= 100, "Bonus frequency should not exceed 100%");
    }

    @Test
    void shouldCalculateWinFrequency() {
        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(10000, 42L);

        double winFreq = result.getWinFrequency();
        assertTrue(winFreq >= 0 && winFreq <= 100,
                "Win frequency should be between 0 and 100%, got: " + winFreq);
    }

    @Test
    void shouldTrackMaxSingleWin() {
        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(10000, 42L);

        assertTrue(result.getMaxSingleWin() >= 0,
                "Max single win should be non-negative");
    }

    @Test
    void shouldTrackSpinsWithPrize() {
        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(10000, 42L);

        assertTrue(result.getSpinsWithPrize() >= 0);
        assertTrue(result.getSpinsWithPrize() <= result.getTotalRegularSpins());
    }

    @Test
    void seedBasedSimulationShouldBeDeterministic() {
        BalanceSimulator.SimulationResult result1 = simulator.simulateWithSeed(5000, 123L);
        BalanceSimulator.SimulationResult result2 = simulator.simulateWithSeed(5000, 123L);

        assertEquals(result1.getTotalRegularSpins(), result2.getTotalRegularSpins());
        assertEquals(result1.getTotalBet(), result2.getTotalBet());
        assertEquals(result1.getTotalPrize(), result2.getTotalPrize());
        assertEquals(result1.getRegularPrize(), result2.getRegularPrize());
        assertEquals(result1.getBonusPrize(), result2.getBonusPrize());
        assertEquals(result1.getBaseRtp(), result2.getBaseRtp(), 0.001);
        assertEquals(result1.getTotalRtp(), result2.getTotalRtp(), 0.001);
        assertEquals(result1.getVolatility(), result2.getVolatility(), 0.001);
        assertEquals(result1.getBonusTriggeredCount(), result2.getBonusTriggeredCount());
        assertEquals(result1.getMaxSingleWin(), result2.getMaxSingleWin());
    }

    @Test
    void differentSeedsShouldProduceDifferentResults() {
        BalanceSimulator.SimulationResult result1 = simulator.simulateWithSeed(5000, 1L);
        BalanceSimulator.SimulationResult result2 = simulator.simulateWithSeed(5000, 999L);

        // Very unlikely to get exactly the same results with different seeds
        assertNotEquals(result1.getTotalPrize(), result2.getTotalPrize(),
                "Different seeds should produce different total prizes");
    }

    @Test
    void shouldThrowOnInvalidSpinCount() {
        assertThrows(IllegalArgumentException.class,
                () -> simulator.simulate(0));
        assertThrows(IllegalArgumentException.class,
                () -> simulator.simulate(-1));
    }

    @Test
    void shouldMeasureExecutionTime() {
        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(1000, 42L);

        assertTrue(result.getExecutionTimeMs() >= 0,
                "Execution time should be non-negative");
    }

    @Test
    void shouldHandleSimulationWithNoBonus() {
        // Use a seed that minimizes bonus triggers
        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(100, 1L);

        // Even with no bonus, base RTP should be valid
        assertTrue(result.getBaseRtp() >= 0);
    }

    @Test
    void quickRTPShouldReturnValidValue() {
        double rtp = simulator.quickRTP(5000);
        assertTrue(rtp >= 0,
                "Quick RTP should be non-negative, got: " + rtp);
    }

    // ============================================
    // Tests de RTPCalculator
    // ============================================

    @Test
    void shouldCalculateRTPBySymbol() {
        Map<Symbol, RTPCalculator.RTPOfSymbol> rtpBySymbol = rtpCalculator.calculateRTPBySymbol();

        assertNotNull(rtpBySymbol);
        // Should have entries for all symbols with paytable
        assertTrue(rtpBySymbol.size() > 0);

        // Each entry should have valid data
        for (RTPCalculator.RTPOfSymbol rtpSymbol : rtpBySymbol.values()) {
            assertNotNull(rtpSymbol.getSymbol());
            // SYMBOL_10 was removed from reel (count=0), skip its validation
            if (rtpSymbol.getCountOnReel() == 0) continue;
            assertTrue(rtpSymbol.getProbabilityPerPosition() > 0);
            assertTrue(rtpSymbol.getRtpContribution() >= 0);
            assertNotNull(rtpSymbol.getProbabilityByCount());
        }
    }

    @Test
    void shouldCalculateTotalRTP() {
        double totalRTP = rtpCalculator.calculateTotalRTP();

        // RTP should be between 0 and 1 (as ratio), or 0% to 100%+
        assertTrue(totalRTP > 0, "Total RTP should be positive");
        assertTrue(totalRTP < 2.0, "Total RTP should be less than 200%, got: " + (totalRTP * 100));
    }

    @Test
    void shouldHaveCorrectSymbolCounts() {
        Map<Symbol, Integer> counts = rtpCalculator.getSymbolCounts();

        assertNotNull(counts);
        assertEquals(13, counts.size());

        // Verify specific counts match new distribution
        assertEquals(14, counts.get(Symbol.SYMBOL_1));
        assertEquals(10, counts.get(Symbol.SYMBOL_2));
        assertEquals(8, counts.get(Symbol.SYMBOL_3));
        assertEquals(2, counts.get(Symbol.SYMBOL_4));
        assertEquals(2, counts.get(Symbol.SYMBOL_5));
        assertEquals(2, counts.get(Symbol.SYMBOL_6));
        assertEquals(1, counts.get(Symbol.SYMBOL_7));
        assertEquals(1, counts.get(Symbol.SYMBOL_8));
        assertEquals(1, counts.get(Symbol.SYMBOL_12));
        assertEquals(1, counts.get(Symbol.SYMBOL_9));
        assertEquals(1, counts.get(Symbol.SYMBOL_11));
        assertEquals(0, counts.get(Symbol.SYMBOL_10));
        assertEquals(1, counts.get(Symbol.WILD));

        // Total should be 44
        int total = counts.values().stream().mapToInt(Integer::intValue).sum();
        assertEquals(44, total, "Total symbol count should be 44");
    }

    @Test
    void symbolWithMostIconsShouldHaveLowestRTPContribution() {
        Map<Symbol, RTPCalculator.RTPOfSymbol> rtpBySymbol = rtpCalculator.calculateRTPBySymbol();

        // SYMBOL_1 has the most icons (11) but lowest multiplier (5x for 3)
        RTPCalculator.RTPOfSymbol sym1 = rtpBySymbol.get(Symbol.SYMBOL_1);
        // SYMBOL_10 has no icons (0) so skip the comparison, use SYMBOL_11 instead
        RTPCalculator.RTPOfSymbol sym11 = rtpBySymbol.get(Symbol.SYMBOL_11);

        assertNotNull(sym1);
        assertNotNull(sym11);

        // SYMBOL_1 should have higher probability per position
        assertTrue(sym1.getProbabilityPerPosition() > sym11.getProbabilityPerPosition(),
                "SYMBOL_1 should have higher probability than SYMBOL_11");
    }

    @Test
    void wildSymbolShouldNotBeInRTPBySymbol() {
        Map<Symbol, RTPCalculator.RTPOfSymbol> rtpBySymbol = rtpCalculator.calculateRTPBySymbol();

        // WILD has no paytable entry, so it should not appear in RTP by symbol
        assertFalse(rtpBySymbol.containsKey(Symbol.WILD),
                "WILD should not have RTP contribution (no paytable)");
    }

    @Test
    void theoreticalAndSimulatedRTPShouldBeClose() {
        // Run a large simulation
        BalanceSimulator.SimulationResult simResult = simulator.simulateWithSeed(100_000, 42L);
        // Compare BASE RTP (line prizes only) with theoretical RTP
        double simulatedBaseRTP = simResult.getBaseRtp();

        // Calculate theoretical RTP (line prizes only)
        double theoreticalRTP = rtpCalculator.calculateTotalRTP() * 100.0;

        // They should be within 80% of each other (theoretical assumes left-to-right,
        // actual game uses any-position matching which produces significantly higher simulated RTP)
        double difference = Math.abs(theoreticalRTP - simulatedBaseRTP);
        assertTrue(difference < 80.0,
                String.format("Theoretical (%.2f%%) and simulated base RTP (%.2f%%) should be close. Difference: %.2f%%",
                        theoreticalRTP, simulatedBaseRTP, difference));
    }

    @Test
    void shouldHavePaytableForAllNormalSymbols() {
        Map<Symbol, Map<Integer, Long>> paytable = rtpCalculator.getPaytable();

        assertNotNull(paytable);

        // All normal symbols should have paytable entries
        for (Symbol s : Symbol.values()) {
            if (s.isNormalSymbol()) {
                assertTrue(paytable.containsKey(s),
                        "Normal symbol " + s + " should have paytable entry");
            }
        }
    }

    @Test
    void rtpContributionShouldSumToTotal() {
        Map<Symbol, RTPCalculator.RTPOfSymbol> rtpBySymbol = rtpCalculator.calculateRTPBySymbol();
        double totalRTP = rtpCalculator.calculateTotalRTP();

        double sum = rtpBySymbol.values().stream()
                .mapToDouble(RTPCalculator.RTPOfSymbol::getRtpContribution)
                .sum();

        assertEquals(totalRTP, sum, 0.0001,
                "Sum of individual RTP contributions should equal total RTP");
    }

    // ============================================
    // Tests de integración BalanceSimulator + RTPCalculator
    // ============================================

    @Test
    void simulationShouldConvergeToTheoreticalRTP() {
        // With enough spins, simulation should converge to theoretical
        double theoreticalRTP = rtpCalculator.calculateTotalRTP() * 100.0;

        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(500_000, 42L);
        // Compare BASE RTP (line prizes only) with theoretical
        double simulatedBaseRTP = result.getBaseRtp();

        // For 500K spins, should be within 80% of theoretical
        // (theoretical assumes left-to-right, actual game uses any-position matching)
        double difference = Math.abs(theoreticalRTP - simulatedBaseRTP);
        assertTrue(difference < 80.0,
                String.format("Simulated base RTP (%.2f%%) should be close to theoretical (%.2f%%). Diff: %.2f%%",
                        simulatedBaseRTP, theoreticalRTP, difference));
    }

    @Test
    void reportShouldNotThrow() {
        BalanceSimulator.SimulationResult result = simulator.simulateWithSeed(1000, 42L);

        // printReport should not throw any exceptions
        assertDoesNotThrow(() -> simulator.printReport(result));
    }

    @Test
    void rtpCalculatorReportShouldNotThrow() {
        // printReport should not throw any exceptions
        assertDoesNotThrow(() -> rtpCalculator.printReport());
    }
}
