package com.tragamonedas.service;

import com.tragamonedas.model.BonusGame;
import com.tragamonedas.model.BonusResult;
import com.tragamonedas.model.Symbol;

/**
 * Gestiona el estado del bonus game.
 * Coordina las transiciones de la máquina de estados del bonus.
 */
public class BonusManager {
    private final BonusGame bonusGame;
    private long currentBet;

    public BonusManager() {
        this.bonusGame = new BonusGame();
        this.currentBet = 0;
    }

    public void startBonus(long betPerLine) {
        if (bonusGame.isActive()) {
            throw new IllegalStateException("Bonus already active");
        }
        this.currentBet = betPerLine;
        bonusGame.startBonusSelection();
    }

    public void selectBonusSymbol(Symbol symbol) {
        if (!bonusGame.isSelectingSymbol()) {
            throw new IllegalStateException("Not in symbol selection state");
        }
        bonusGame.selectBonusSymbol(symbol);
    }

    public void processFreeSpin(BonusResult result) {
        if (!bonusGame.isActive()) {
            throw new IllegalStateException("No bonus game active");
        }
        bonusGame.playFreeSpin(result);
    }

    public void forceComplete() {
        bonusGame.forceComplete();
    }

    public BonusGame.State getState() {
        return bonusGame.getState();
    }

    public Symbol getBonusSymbol() {
        return bonusGame.getBonusSymbol();
    }

    public int getRemainingFreeSpins() {
        return bonusGame.getRemainingFreeSpins();
    }

    public long getTotalBonusPrize() {
        return bonusGame.getTotalBonusPrize();
    }

    public long getCurrentBet() {
        return currentBet;
    }

    public boolean isActive() {
        return bonusGame.isActive();
    }

    public boolean isSelectingSymbol() {
        return bonusGame.isSelectingSymbol();
    }

    public boolean isCompleted() {
        return bonusGame.isCompleted();
    }

    public void reset() {
        bonusGame.reset();
        currentBet = 0;
    }

    public BonusGame getBonusGame() {
        return bonusGame;
    }
}
