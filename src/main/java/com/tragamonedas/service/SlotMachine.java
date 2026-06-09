package com.tragamonedas.service;

import com.tragamonedas.model.*;

import java.util.*;

/**
 * Coordinador principal del juego.
 * Gestiona los carriles, genera movimientos aleatorios y coordina con otros servicios.
 */
public class SlotMachine {
    private final List<Reel> reels;
    private final PrizeCalculator prizeCalculator;
    private final BonusManager bonusManager;
    private final Random random;

    public SlotMachine(PrizeCalculator prizeCalculator, BonusManager bonusManager) {
        this.reels = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            this.reels.add(Reel.createStandardReel(i));
        }
        this.prizeCalculator = prizeCalculator;
        this.bonusManager = bonusManager;
        this.random = new Random();
    }

    public SlotMachine(PrizeCalculator prizeCalculator, BonusManager bonusManager, long seed) {
        this.reels = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            this.reels.add(Reel.createStandardReel(i));
        }
        this.prizeCalculator = prizeCalculator;
        this.bonusManager = bonusManager;
        this.random = new Random(seed);
    }

    public SpinResult spin(Bet bet) {
        int[] movements = generateRandomMovements();

        for (int i = 0; i < 5; i++) {
            reels.get(i).spin(movements[i]);
        }

        Symbol[][] visibleMatrix = getVisibleMatrix();
        int wildCount = countWilds(visibleMatrix);

        List<SpinResult.Prize> linePrizes = prizeCalculator.calculateLinePrizes(
                visibleMatrix, bet);

        boolean bonusTriggered = wildCount >= 3;

        return new SpinResult(visibleMatrix, movements, linePrizes,
                bonusTriggered, wildCount);
    }

    public BonusResult playBonusFreeSpin(Symbol bonusSymbol) {
        if (!bonusManager.isActive()) {
            throw new IllegalStateException("No bonus game active");
        }

        int[] movements = generateRandomMovements();

        for (int i = 0; i < 5; i++) {
            reels.get(i).spin(movements[i]);
        }

        Symbol[][] visibleMatrix = getVisibleMatrix();
        int bonusSymbolCount = countBonusSymbols(visibleMatrix, bonusSymbol);
        int wildCount = countWilds(visibleMatrix);

        long prize = prizeCalculator.calculateScatterPrize(
                bonusSymbol, bonusSymbolCount, bonusManager.getCurrentBet());

        boolean reTrigger = wildCount >= 3;

        BonusResult result = new BonusResult(visibleMatrix, bonusSymbol,
                bonusSymbolCount, prize, reTrigger, wildCount);

        bonusManager.processFreeSpin(result);

        return result;
    }

    private int[] generateRandomMovements() {
        int[] movements = new int[5];
        for (int i = 0; i < 5; i++) {
            movements[i] = random.nextInt(1000) + 100;
        }
        return movements;
    }

    public Symbol[][] getVisibleMatrix() {
        Symbol[][] matrix = new Symbol[3][5];
        for (int col = 0; col < 5; col++) {
            List<Symbol> visible = reels.get(col).getVisibleSymbols();
            for (int row = 0; row < 3; row++) {
                matrix[row][col] = visible.get(row);
            }
        }
        return matrix;
    }

    private int countWilds(Symbol[][] matrix) {
        int count = 0;
        for (Symbol[] row : matrix) {
            for (Symbol symbol : row) {
                if (symbol == Symbol.WILD) {
                    count++;
                }
            }
        }
        return count;
    }

    private int countBonusSymbols(Symbol[][] matrix, Symbol bonusSymbol) {
        int count = 0;
        for (Symbol[] row : matrix) {
            for (Symbol symbol : row) {
                if (symbol == bonusSymbol && symbol != Symbol.WILD) {
                    count++;
                }
            }
        }
        return count;
    }

    public List<Reel> getReels() {
        return Collections.unmodifiableList(reels);
    }

    public PrizeCalculator getPrizeCalculator() {
        return prizeCalculator;
    }

    public BonusManager getBonusManager() {
        return bonusManager;
    }
}
