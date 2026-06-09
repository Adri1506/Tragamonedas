package com.tragamonedas.simulator;

import com.tragamonedas.model.*;
import com.tragamonedas.service.*;

import java.util.*;

/**
 * Simulador de giros para analizar el equilibrio del juego.
 * Ejecuta millones de giros y recopila estadísticas detalladas.
 *
 * Funcionalidades:
 * - Simular N giros (default 1,000,000)
 * - Recopilar estadísticas por símbolo
 * - Calcular RTP real
 * - Analizar volatilidad (desviación estándar)
 * - Estimar frecuencia de bonus
 * - Generar reporte de distribución
 * - Medir rendimiento
 */
public class BalanceSimulator {

    private static final int DEFAULT_SPINS = 1_000_000;
    private static final long DEFAULT_BET_PER_LINE = 10;
    private static final int DEFAULT_ACTIVE_LINES = 1;
    private static final int MAX_BONUS_SPINS_SAFETY = 1000;

    // ============================================
    // Inner class: SymbolStats
    // ============================================

    /**
     * Estadísticas acumuladas para un símbolo específico.
     */
    public static class SymbolStats {
        private final Symbol symbol;
        private long lineWinCount;
        private long totalPrize;

        public SymbolStats(Symbol symbol) {
            this.symbol = symbol;
            this.lineWinCount = 0;
            this.totalPrize = 0;
        }

        public void addWin(long prize) {
            lineWinCount++;
            totalPrize += prize;
        }

        public Symbol getSymbol() {
            return symbol;
        }

        public long getLineWinCount() {
            return lineWinCount;
        }

        public long getTotalPrize() {
            return totalPrize;
        }

        public double getAveragePrize() {
            return lineWinCount > 0 ? (double) totalPrize / lineWinCount : 0;
        }
    }

    // ============================================
    // Inner class: SimulationResult
    // ============================================

    /**
     * Resultado completo de una simulación.
     */
    public static class SimulationResult {
        private final long totalRegularSpins;
        private final long totalBonusSpins;
        private final long totalBet;
        private final long totalPrize;
        private final long regularPrize;
        private final long bonusPrize;
        private final double baseRtp;
        private final double totalRtp;
        private final Map<Symbol, SymbolStats> symbolStats;
        private final int bonusTriggeredCount;
        private final double bonusFrequency;
        private final double volatility;
        private final long maxSingleWin;
        private final long spinsWithPrize;
        private final double winFrequency;
        private final long executionTimeMs;

        public SimulationResult(long totalRegularSpins, long totalBonusSpins,
                                long totalBet, long totalPrize,
                                long regularPrize, long bonusPrize,
                                double baseRtp, double totalRtp,
                                Map<Symbol, SymbolStats> symbolStats,
                                int bonusTriggeredCount, double bonusFrequency,
                                double volatility, long maxSingleWin,
                                long spinsWithPrize, double winFrequency,
                                long executionTimeMs) {
            this.totalRegularSpins = totalRegularSpins;
            this.totalBonusSpins = totalBonusSpins;
            this.totalBet = totalBet;
            this.totalPrize = totalPrize;
            this.regularPrize = regularPrize;
            this.bonusPrize = bonusPrize;
            this.baseRtp = baseRtp;
            this.totalRtp = totalRtp;
            this.symbolStats = Collections.unmodifiableMap(symbolStats);
            this.bonusTriggeredCount = bonusTriggeredCount;
            this.bonusFrequency = bonusFrequency;
            this.volatility = volatility;
            this.maxSingleWin = maxSingleWin;
            this.spinsWithPrize = spinsWithPrize;
            this.winFrequency = winFrequency;
            this.executionTimeMs = executionTimeMs;
        }

        public long getTotalRegularSpins() { return totalRegularSpins; }
        public long getTotalBonusSpins() { return totalBonusSpins; }
        public long getTotalBet() { return totalBet; }
        public long getTotalPrize() { return totalPrize; }
        public long getRegularPrize() { return regularPrize; }
        public long getBonusPrize() { return bonusPrize; }
        public double getBaseRtp() { return baseRtp; }
        public double getTotalRtp() { return totalRtp; }
        public Map<Symbol, SymbolStats> getSymbolStats() { return symbolStats; }
        public int getBonusTriggeredCount() { return bonusTriggeredCount; }
        public double getBonusFrequency() { return bonusFrequency; }
        public double getVolatility() { return volatility; }
        public long getMaxSingleWin() { return maxSingleWin; }
        public long getSpinsWithPrize() { return spinsWithPrize; }
        public double getWinFrequency() { return winFrequency; }
        public long getExecutionTimeMs() { return executionTimeMs; }
        public double getBonusRtpContribution() {
            return totalBet > 0 ? (double) bonusPrize / totalBet * 100.0 : 0.0;
        }
    }

    // ============================================
    // Public API
    // ============================================

    /**
     * Ejecuta una simulación con semilla aleatoria.
     *
     * @param numberOfSpins número de giros a simular
     * @return resultado de la simulación
     */
    public SimulationResult simulate(int numberOfSpins) {
        return simulateWithSeed(numberOfSpins, System.nanoTime());
    }

    /**
     * Ejecuta una simulación con semilla específica (reproducible).
     *
     * @param numberOfSpins número de giros a simular
     * @param seed          semilla para el generador aleatorio
     * @return resultado de la simulación
     */
    public SimulationResult simulateWithSeed(int numberOfSpins, long seed) {
        if (numberOfSpins <= 0) {
            throw new IllegalArgumentException("Number of spins must be positive: " + numberOfSpins);
        }

        long startTime = System.currentTimeMillis();

        // Crear componentes del juego
        PrizeCalculator prizeCalculator = new PrizeCalculator();
        BonusManager bonusManager = new BonusManager();
        SlotMachine slotMachine = new SlotMachine(prizeCalculator, bonusManager, seed);
        Random bonusRandom = new Random(seed + 1);

        Bet bet = new Bet(DEFAULT_BET_PER_LINE, DEFAULT_ACTIVE_LINES);

        // Acumuladores
        long totalBet = 0;
        long totalPrize = 0;
        long regularPrize = 0;
        long bonusPrize = 0;
        long totalRegularSpins = 0;
        long totalBonusSpins = 0;
        int bonusTriggeredCount = 0;
        long maxSingleWin = 0;
        long spinsWithPrize = 0;

        // Estadísticas por símbolo
        Map<Symbol, SymbolStats> symbolStats = new EnumMap<>(Symbol.class);
        for (Symbol s : Symbol.values()) {
            symbolStats.put(s, new SymbolStats(s));
        }

        // Algoritmo de Welford para volatilidad (desviación estándar en línea)
        double mean = 0;
        double m2 = 0;
        long count = 0;

        // ============================================
        // Simulación principal
        // ============================================
        for (int i = 0; i < numberOfSpins; i++) {

            // --- Giro regular ---
            totalBet += bet.getTotalBet();
            SpinResult result = slotMachine.spin(bet);
            long spinPrize = result.getTotalPrize();
            regularPrize += spinPrize;
            totalPrize += spinPrize;
            totalRegularSpins++;

            if (spinPrize > 0) {
                spinsWithPrize++;
            }
            if (spinPrize > maxSingleWin) {
                maxSingleWin = spinPrize;
            }

            // Recopilar estadísticas por símbolo
            for (SpinResult.Prize prize : result.getPrizes()) {
                SymbolStats stats = symbolStats.get(prize.getSymbol());
                if (stats != null) {
                    stats.addWin(prize.getAmount());
                }
            }

            // Actualizar volatilidad (algoritmo de Welford) - solo giros regulares
            count++;
            double delta = spinPrize - mean;
            mean += delta / count;
            double delta2 = spinPrize - mean;
            m2 += delta * delta2;

            // Activar bonus si hay 3+ WILDs
            if (result.isBonusTriggered()) {
                bonusTriggeredCount++;
                bonusManager.startBonus(bet.getBetPerLine());

                // Completar todo el bonus antes del siguiente giro regular
                int bonusSafety = 0;
                while ((bonusManager.isActive() || bonusManager.isSelectingSymbol())
                        && bonusSafety < MAX_BONUS_SPINS_SAFETY) {

                    if (bonusManager.isSelectingSymbol()) {
                        Symbol bonusSymbol = selectRandomBonusSymbol(bonusRandom);
                        bonusManager.selectBonusSymbol(bonusSymbol);
                    }

                    if (bonusManager.isActive()) {
                        BonusResult bonusResult = slotMachine.playBonusFreeSpin(
                                bonusManager.getBonusSymbol());
                        long bonusSpinPrize = bonusResult.getPrize();
                        bonusPrize += bonusSpinPrize;
                        totalPrize += bonusSpinPrize;
                        totalBonusSpins++;

                        if (bonusManager.isCompleted()) {
                            bonusManager.reset();
                        }
                    }

                    bonusSafety++;
                }

                // Forzar completado si el bonus no terminó naturalmente
                if (bonusManager.isActive() || bonusManager.isSelectingSymbol()) {
                    bonusManager.forceComplete();
                    bonusManager.reset();
                }
            }
        }

        // Safety net: complete any lingering bonus state (should not happen)
        while (bonusManager.isActive() || bonusManager.isSelectingSymbol()) {
            if (bonusManager.isSelectingSymbol()) {
                bonusManager.selectBonusSymbol(selectRandomBonusSymbol(bonusRandom));
            }
            if (bonusManager.isActive()) {
                BonusResult bonusResult = slotMachine.playBonusFreeSpin(
                        bonusManager.getBonusSymbol());
                bonusPrize += bonusResult.getPrize();
                totalPrize += bonusResult.getPrize();
                totalBonusSpins++;
                if (bonusManager.isCompleted()) {
                    bonusManager.reset();
                }
            }
        }

        // ============================================
        // Calcular métricas finales
        // ============================================
        double variance = count > 1 ? m2 / count : 0;
        double volatility = Math.sqrt(variance);

        double baseRtp = totalBet > 0 ? (double) regularPrize / totalBet * 100.0 : 0.0;
        double totalRtp = totalBet > 0 ? (double) totalPrize / totalBet * 100.0 : 0.0;
        double bonusFrequency = totalRegularSpins > 0
                ? (double) bonusTriggeredCount / totalRegularSpins * 100.0 : 0.0;
        double winFrequency = totalRegularSpins > 0
                ? (double) spinsWithPrize / totalRegularSpins * 100.0 : 0.0;

        long executionTimeMs = System.currentTimeMillis() - startTime;

        return new SimulationResult(
                totalRegularSpins, totalBonusSpins,
                totalBet, totalPrize, regularPrize, bonusPrize,
                baseRtp, totalRtp, symbolStats,
                bonusTriggeredCount, bonusFrequency,
                volatility, maxSingleWin,
                spinsWithPrize, winFrequency,
                executionTimeMs);
    }

    // ============================================
    // Reporte
    // ============================================

    /**
     * Imprime un reporte formateado de los resultados de la simulación.
     *
     * @param result resultado de la simulación
     */
    public void printReport(SimulationResult result) {
        System.out.println("=".repeat(65));
        System.out.println("              SIMULATION REPORT");
        System.out.println("=".repeat(65));

        System.out.println("\n--- SPIN STATISTICS ---");
        System.out.printf("  Regular Spins:    %,d%n", result.getTotalRegularSpins());
        System.out.printf("  Bonus Spins:      %,d%n", result.getTotalBonusSpins());
        System.out.printf("  Total Spins:      %,d%n",
                result.getTotalRegularSpins() + result.getTotalBonusSpins());

        System.out.println("\n--- FINANCIAL SUMMARY ---");
        System.out.printf("  Total Bet:        %,d credits%n", result.getTotalBet());
        System.out.printf("  Regular Prize:    %,d credits%n", result.getRegularPrize());
        System.out.printf("  Bonus Prize:      %,d credits%n", result.getBonusPrize());
        System.out.printf("  Total Prize:      %,d credits%n", result.getTotalPrize());

        System.out.println("\n--- KEY METRICS ---");
        System.out.printf("  Base RTP:         %.4f%%%n", result.getBaseRtp());
        System.out.printf("  Bonus RTP:        %.4f%%%n", result.getBonusRtpContribution());
        System.out.printf("  Total RTP:        %.4f%%%n", result.getTotalRtp());
        System.out.printf("  Volatility:       %.2f (std dev of prizes)%n", result.getVolatility());
        System.out.printf("  Bonus Frequency:  %.4f%%%n", result.getBonusFrequency());
        System.out.printf("  Win Frequency:    %.2f%%%n", result.getWinFrequency());
        System.out.printf("  Max Single Win:   %,d credits%n", result.getMaxSingleWin());
        System.out.printf("  Execution Time:   %d ms%n", result.getExecutionTimeMs());

        System.out.println("\n--- SYMBOL STATISTICS ---");
        System.out.printf("  %-12s %8s %15s %12s%n", "Symbol", "Wins", "Total Prize", "Avg Prize");
        System.out.println("  " + "-".repeat(50));

        result.getSymbolStats().values().stream()
                .filter(s -> s.getLineWinCount() > 0)
                .sorted((a, b) -> Long.compare(b.getTotalPrize(), a.getTotalPrize()))
                .forEach(s -> System.out.printf("  %-12s %8d %,15d %,12.0f%n",
                        s.getSymbol().getDisplayName(),
                        s.getLineWinCount(),
                        s.getTotalPrize(),
                        s.getAveragePrize()));

        System.out.println("\n--- VOLATILITY ANALYSIS ---");
        printVolatilityAnalysis(result);

        System.out.println("=".repeat(65));
    }

    /**
     * Imprime análisis de volatilidad con recomendaciones.
     */
    private void printVolatilityAnalysis(SimulationResult result) {
        double vol = result.getVolatility();
        double avgBet = DEFAULT_BET_PER_LINE * DEFAULT_ACTIVE_LINES;
        double volRatio = vol / avgBet;

        System.out.printf("  Volatility (std dev):     %.2f credits%n", vol);
        System.out.printf("  Volatility / Bet ratio:   %.2f%n", volRatio);

        // Clasificación de volatilidad
        String classification;
        if (volRatio < 1.0) {
            classification = "LOW";
        } else if (volRatio < 3.0) {
            classification = "MEDIUM";
        } else if (volRatio < 6.0) {
            classification = "HIGH";
        } else {
            classification = "VERY HIGH";
        }
        System.out.printf("  Classification:           %s%n", classification);

        // Recomendaciones
        System.out.println("\n  Recommendations:");
        if (result.getTotalRtp() > 97.0) {
            System.out.println("  - RTP is high; consider reducing high-value multipliers");
        } else if (result.getTotalRtp() < 85.0) {
            System.out.println("  - RTP is low; consider increasing multipliers or adding features");
        } else {
            System.out.println("  - RTP is within acceptable range (85%-97%)");
        }

        if (result.getBonusFrequency() < 0.5) {
            System.out.println("  - Bonus frequency is low; consider adding more WILDs");
        } else if (result.getBonusFrequency() > 5.0) {
            System.out.println("  - Bonus frequency is high; consider reducing WILDs");
        } else {
            System.out.println("  - Bonus frequency is within acceptable range");
        }

        if (volRatio > 5.0) {
            System.out.println("  - High volatility; game may feel 'streaky' to players");
        } else if (volRatio < 1.0) {
            System.out.println("  - Low volatility; game may feel 'boring' to players");
        } else {
            System.out.println("  - Volatility level provides good player engagement");
        }
    }

    // ============================================
    // Utility
    // ============================================

    /**
     * Selecciona un símbolo bonus aleatorio (no WILD).
     */
    private Symbol selectRandomBonusSymbol(Random random) {
        Symbol[] normalSymbols = Arrays.stream(Symbol.values())
                .filter(Symbol::isNormalSymbol)
                .toArray(Symbol[]::new);
        return normalSymbols[random.nextInt(normalSymbols.length)];
    }

    /**
     * Ejecuta la simulación y retorna solo el RTP total.
     * Método de conveniencia para comparaciones rápidas.
     *
     * @param numberOfSpins número de giros
     * @return RTP total como porcentaje
     */
    public double quickRTP(int numberOfSpins) {
        return simulate(numberOfSpins).getTotalRtp();
    }

    // ============================================
    // Main
    // ============================================

    public static void main(String[] args) {
        BalanceSimulator simulator = new BalanceSimulator();

        System.out.println("Running simulation of 1,000,000 spins...");
        System.out.println();

        SimulationResult result = simulator.simulate(DEFAULT_SPINS);
        simulator.printReport(result);

        // Comparar con RTP teórico
        System.out.println();
        System.out.println("--- THEORETICAL vs SIMULATED COMPARISON ---");
        RTPCalculator calculator = new RTPCalculator();
        double theoreticalRTP = calculator.calculateTotalRTP() * 100.0;
        System.out.printf("  Theoretical RTP:  %.4f%%%n", theoreticalRTP);
        System.out.printf("  Simulated RTP:    %.4f%%%n", result.getTotalRtp());
        System.out.printf("  Difference:       %.4f%%%n",
                Math.abs(theoreticalRTP - result.getTotalRtp()));
    }
}
