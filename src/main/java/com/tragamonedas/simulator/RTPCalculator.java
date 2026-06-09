package com.tragamonedas.simulator;

import com.tragamonedas.model.*;
import com.tragamonedas.service.PrizeCalculator;

import java.util.*;

/**
 * Calculador de RTP teórico basado en la distribución de símbolos y paytable.
 *
 * Fórmula RTP por línea para símbolo S y conteo N:
 *   P(count=N, ref=S) = [(pMatch)^N - (pWild)^N] × pOther   (N < 5)
 *   P(count=5, ref=S) = (pMatch)^5 - (pWild)^5
 *
 * Donde:
 *   pMatch = (count(S) + count(WILD)) / REEL_SIZE
 *   pWild  = count(WILD) / REEL_SIZE
 *   pOther = 1 - pMatch
 *
 * RTP = Σ_S Σ_N P(count=N, ref=S) × multiplier(S, N)
 */
public class RTPCalculator {

    private static final int REEL_SIZE = 44;

    // ============================================
    // Inner class: RTPOfSymbol
    // ============================================

    /**
     * RTP calculado para un símbolo específico.
     */
    public static class RTPOfSymbol {
        private final Symbol symbol;
        private final int countOnReel;
        private final double probabilityPerPosition;
        private final double rtpContribution;
        private final Map<Integer, Double> probabilityByCount;

        public RTPOfSymbol(Symbol symbol, int countOnReel, double probabilityPerPosition,
                           double rtpContribution, Map<Integer, Double> probabilityByCount) {
            this.symbol = symbol;
            this.countOnReel = countOnReel;
            this.probabilityPerPosition = probabilityPerPosition;
            this.rtpContribution = rtpContribution;
            this.probabilityByCount = Collections.unmodifiableMap(probabilityByCount);
        }

        public Symbol getSymbol() { return symbol; }
        public int getCountOnReel() { return countOnReel; }
        public double getProbabilityPerPosition() { return probabilityPerPosition; }
        public double getRtpContribution() { return rtpContribution; }
        public Map<Integer, Double> getProbabilityByCount() { return probabilityByCount; }
    }

    // ============================================
    // Campos
    // ============================================

    private final Map<Symbol, Integer> symbolCounts;
    private final Map<Symbol, Map<Integer, Long>> paytable;

    // ============================================
    // Constructor
    // ============================================

    public RTPCalculator() {
        this.symbolCounts = calculateSymbolCounts();
        this.paytable = new EnumMap<>(Symbol.class);
        for (Symbol s : Symbol.values()) {
            Map<Integer, Long> pt = PrizeCalculator.getPaytableForSymbol(s);
            if (!pt.isEmpty()) {
                paytable.put(s, pt);
            }
        }
    }

    /**
     * Retorna la distribución de símbolos por carril.
     * Lee directamente de Reel.createStandardReel() para mantener consistencia.
     */
    private Map<Symbol, Integer> calculateSymbolCounts() {
        Map<Symbol, Integer> counts = new EnumMap<>(Symbol.class);
        for (Symbol s : Symbol.values()) {
            counts.put(s, 0);
        }
        // Use reel 0 as reference (all reels have same distribution, just different order)
        List<Symbol> reelSymbols = Reel.createStandardReel(0).getAllSymbols();
        for (Symbol s : reelSymbols) {
            counts.merge(s, 1, Integer::sum);
        }
        return counts;
    }

    // ============================================
    // Cálculos de RTP
    // ============================================

    /**
     * Calcula el RTP por cada símbolo.
     *
     * @return mapa de símbolo a su contribución RTP
     */
    public Map<Symbol, RTPOfSymbol> calculateRTPBySymbol() {
        Map<Symbol, RTPOfSymbol> results = new EnumMap<>(Symbol.class);

        int wildCount = symbolCounts.getOrDefault(Symbol.WILD, 0);
        double pWild = (double) wildCount / REEL_SIZE;

        for (Map.Entry<Symbol, Map<Integer, Long>> entry : paytable.entrySet()) {
            Symbol symbol = entry.getKey();
            Map<Integer, Long> symbolPaytable = entry.getValue();

            int symbolCount = symbolCounts.getOrDefault(symbol, 0);
            double pSymbol = (double) symbolCount / REEL_SIZE;
            double pMatch = pSymbol + pWild;
            double pOther = 1.0 - pMatch;

            double rtpContribution = 0;
            Map<Integer, Double> probabilityByCount = new TreeMap<>();

            for (Map.Entry<Integer, Long> payEntry : symbolPaytable.entrySet()) {
                int count = payEntry.getKey();
                long multiplier = payEntry.getValue();

                double probability;
                if (count < 5) {
                    probability = (Math.pow(pMatch, count) - Math.pow(pWild, count)) * pOther;
                } else {
                    probability = Math.pow(pMatch, 5) - Math.pow(pWild, 5);
                }

                probabilityByCount.put(count, probability);
                rtpContribution += probability * multiplier;
            }

            results.put(symbol, new RTPOfSymbol(symbol, symbolCount, pSymbol,
                    rtpContribution, probabilityByCount));
        }

        return results;
    }

    /**
     * Calcula el RTP total teórico del juego.
     *
     * @return RTP como ratio (0.0 a 1.0+), multiplicar por 100 para porcentaje
     */
    public double calculateTotalRTP() {
        return calculateRTPBySymbol().values().stream()
                .mapToDouble(RTPOfSymbol::getRtpContribution)
                .sum();
    }

    /**
     * Retorna la distribución de símbolos por carril.
     *
     * @return mapa inmutable de símbolo a cantidad
     */
    public Map<Symbol, Integer> getSymbolCounts() {
        return Collections.unmodifiableMap(symbolCounts);
    }

    /**
     * Retorna la paytable del juego.
     *
     * @return mapa de símbolo a paytable
     */
    public Map<Symbol, Map<Integer, Long>> getPaytable() {
        return Collections.unmodifiableMap(paytable);
    }

    // ============================================
    // Reporte
    // ============================================

    /**
     * Imprime un reporte formateado del RTP teórico.
     */
    public void printReport() {
        Map<Symbol, RTPOfSymbol> rtpBySymbol = calculateRTPBySymbol();
        double totalRTP = calculateTotalRTP();

        System.out.println("=".repeat(65));
        System.out.println("           THEORETICAL RTP REPORT");
        System.out.println("=".repeat(65));

        // Distribución de símbolos
        System.out.println("\n--- SYMBOL DISTRIBUTION (per reel) ---");
        System.out.printf("  %-12s %8s %12s%n", "Symbol", "Count", "Probability");
        System.out.println("  " + "-".repeat(35));

        for (Map.Entry<Symbol, Integer> entry : symbolCounts.entrySet()) {
            double prob = (double) entry.getValue() / REEL_SIZE * 100;
            System.out.printf("  %-12s %8d %11.2f%%%n",
                    entry.getKey().getDisplayName(),
                    entry.getValue(),
                    prob);
        }

        System.out.printf("  %-12s %8d %11.2f%%%n", "TOTAL", REEL_SIZE, 100.0);

        // RTP por símbolo
        System.out.println("\n--- RTP CONTRIBUTION BY SYMBOL ---");
        System.out.printf("  %-12s %14s %10s%n", "Symbol", "RTP Contrib.", "Count Prob.");
        System.out.println("  " + "-".repeat(40));

        rtpBySymbol.values().stream()
                .sorted((a, b) -> Double.compare(b.getRtpContribution(), a.getRtpContribution()))
                .forEach(r -> System.out.printf("  %-12s %13.4f%% %9.2f%%%n",
                        r.getSymbol().getDisplayName(),
                        r.getRtpContribution() * 100,
                        r.getProbabilityPerPosition() * 100));

        System.out.println("  " + "-".repeat(40));
        System.out.printf("  %-12s %13.4f%%%n", "TOTAL RTP", totalRTP * 100);

        // Detalle de probabilidades por conteo
        System.out.println("\n--- PROBABILITY DETAILS ---");
        System.out.printf("  %-12s %8s %10s %10s%n", "Symbol", "Count", "Prob.", "Payout");
        System.out.println("  " + "-".repeat(44));

        for (RTPOfSymbol rtpSymbol : rtpBySymbol.values()) {
            Map<Integer, Long> symbolPaytable = paytable.get(rtpSymbol.getSymbol());
            if (symbolPaytable == null) continue;

            for (Map.Entry<Integer, Long> payEntry : symbolPaytable.entrySet()) {
                int count = payEntry.getKey();
                long multiplier = payEntry.getValue();
                Double prob = rtpSymbol.getProbabilityByCount().get(count);

                if (prob != null && prob > 0) {
                    System.out.printf("  %-12s %8d %9.6f %10d%n",
                            rtpSymbol.getSymbol().getDisplayName(),
                            count,
                            prob,
                            multiplier);
                }
            }
        }

        System.out.println("=".repeat(65));
    }

    // ============================================
    // Main
    // ============================================

    public static void main(String[] args) {
        RTPCalculator calculator = new RTPCalculator();
        calculator.printReport();
    }
}
