package com.tragamonedas.model;

/**
 * Representa el resultado de una tirada de bonus.
 * Contiene la matriz visible, información del símbolo bonus y re-trigger.
 */
public class BonusResult {
    private final Symbol[][] visibleMatrix;
    private final Symbol bonusSymbol;
    private final int bonusSymbolCount;
    private final long prize;
    private final boolean reTrigger;
    private final int wildCount;

    public BonusResult(Symbol[][] visibleMatrix, Symbol bonusSymbol,
                       int bonusSymbolCount, long prize, boolean reTrigger, int wildCount) {
        this.visibleMatrix = cloneMatrix(visibleMatrix);
        this.bonusSymbol = bonusSymbol;
        this.bonusSymbolCount = bonusSymbolCount;
        this.prize = prize;
        this.reTrigger = reTrigger;
        this.wildCount = wildCount;
    }

    public Symbol[][] getVisibleMatrix() {
        return cloneMatrix(visibleMatrix);
    }

    public Symbol getBonusSymbol() {
        return bonusSymbol;
    }

    public int getBonusSymbolCount() {
        return bonusSymbolCount;
    }

    public long getPrize() {
        return prize;
    }

    public boolean isReTrigger() {
        return reTrigger;
    }

    public int getWildCount() {
        return wildCount;
    }

    public boolean hasPrize() {
        return prize > 0;
    }

    public boolean isReTriggerEligible() {
        return wildCount >= 3;
    }

    private static Symbol[][] cloneMatrix(Symbol[][] matrix) {
        Symbol[][] clone = new Symbol[matrix.length][];
        for (int i = 0; i < matrix.length; i++) {
            clone[i] = matrix[i].clone();
        }
        return clone;
    }
}
