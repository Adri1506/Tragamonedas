package com.tragamonedas.model;

/**
 * Representa el estado de una apuesta.
 * Valores de apuesta: 10, 20, 40, 80 créditos por línea.
 * Líneas activas: 1, 2, 3, 4 o 5.
 */
public class Bet {
    private static final long BASE_BET = 10;
    private static final long[] BET_VALUES = {10, 20, 40, 80};
    private static final int[] ACTIVE_LINES_OPTIONS = {1, 2, 3, 4, 5};

    private long betPerLine;
    private int activeLines;

    public Bet(long betPerLine, int activeLines) {
        if (!isValidBetValue(betPerLine)) {
            throw new IllegalArgumentException("Invalid bet value: " + betPerLine);
        }
        if (!isValidActiveLines(activeLines)) {
            throw new IllegalArgumentException("Invalid active lines: " + activeLines);
        }
        this.betPerLine = betPerLine;
        this.activeLines = activeLines;
    }

    public long getTotalBet() {
        return betPerLine * activeLines;
    }

    public long calculatePrize(long multiplier) {
        return betPerLine * multiplier;
    }

    public long getBetPerLine() {
        return betPerLine;
    }

    public int getActiveLines() {
        return activeLines;
    }

    public void setBetPerLine(long betPerLine) {
        if (!isValidBetValue(betPerLine)) {
            throw new IllegalArgumentException("Invalid bet value: " + betPerLine);
        }
        this.betPerLine = betPerLine;
    }

    public void setActiveLines(int activeLines) {
        if (!isValidActiveLines(activeLines)) {
            throw new IllegalArgumentException("Invalid active lines: " + activeLines);
        }
        this.activeLines = activeLines;
    }

    private boolean isValidBetValue(long value) {
        for (long validValue : BET_VALUES) {
            if (value == validValue) return true;
        }
        return false;
    }

    private boolean isValidActiveLines(int lines) {
        for (int validLines : ACTIVE_LINES_OPTIONS) {
            if (lines == validLines) return true;
        }
        return false;
    }

    public static long[] getAvailableBetValues() {
        return BET_VALUES.clone();
    }

    public static int[] getAvailableActiveLines() {
        return ACTIVE_LINES_OPTIONS.clone();
    }

    public static Bet createDefault() {
        return new Bet(BASE_BET, 1);
    }
}
