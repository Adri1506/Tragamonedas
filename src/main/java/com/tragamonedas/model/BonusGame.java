package com.tragamonedas.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Representa el estado del bonus game como máquina de estados.
 * Estados: INACTIVE → SELECTING_SYMBOL → FREE_SPINS_ACTIVE → COMPLETED
 */
public class BonusGame {

    public enum State {
        INACTIVE,
        SELECTING_SYMBOL,
        FREE_SPINS_ACTIVE,
        COMPLETED
    }

    private State state;
    private Symbol bonusSymbol;
    private int remainingFreeSpins;
    private int totalFreeSpins;
    private long totalBonusPrize;
    private final List<BonusResult> bonusResults;

    public BonusGame() {
        this.state = State.INACTIVE;
        this.bonusSymbol = null;
        this.remainingFreeSpins = 0;
        this.totalFreeSpins = 0;
        this.totalBonusPrize = 0;
        this.bonusResults = new ArrayList<>();
    }

    public void startBonusSelection() {
        validateState(State.INACTIVE);
        this.state = State.SELECTING_SYMBOL;
    }

    public void selectBonusSymbol(Symbol symbol) {
        if (symbol == null) {
            throw new IllegalArgumentException("Bonus symbol cannot be null");
        }
        if (symbol.isWild()) {
            throw new IllegalArgumentException("Bonus symbol cannot be WILD");
        }
        validateState(State.SELECTING_SYMBOL);
        this.bonusSymbol = symbol;
        this.state = State.FREE_SPINS_ACTIVE;
        this.remainingFreeSpins = 10;
        this.totalFreeSpins = 10;
    }

    public void playFreeSpin(BonusResult result) {
        if (result == null) {
            throw new IllegalArgumentException("Bonus result cannot be null");
        }
        validateState(State.FREE_SPINS_ACTIVE);

        bonusResults.add(result);
        totalBonusPrize += result.getPrize();

        if (result.isReTrigger()) {
            remainingFreeSpins += 10;
            totalFreeSpins += 10;
        } else {
            remainingFreeSpins--;
        }

        if (remainingFreeSpins <= 0) {
            state = State.COMPLETED;
        }
    }

    public void forceComplete() {
        validateState(State.SELECTING_SYMBOL, State.FREE_SPINS_ACTIVE);
        this.state = State.COMPLETED;
        this.remainingFreeSpins = 0;
    }

    public State getState() {
        return state;
    }

    public Symbol getBonusSymbol() {
        return bonusSymbol;
    }

    public int getRemainingFreeSpins() {
        return remainingFreeSpins;
    }

    public int getTotalFreeSpins() {
        return totalFreeSpins;
    }

    public long getTotalBonusPrize() {
        return totalBonusPrize;
    }

    public List<BonusResult> getBonusResults() {
        return Collections.unmodifiableList(bonusResults);
    }

    public boolean isActive() {
        return state == State.FREE_SPINS_ACTIVE;
    }

    public boolean isSelectingSymbol() {
        return state == State.SELECTING_SYMBOL;
    }

    public boolean isCompleted() {
        return state == State.COMPLETED;
    }

    public void reset() {
        this.state = State.INACTIVE;
        this.bonusSymbol = null;
        this.remainingFreeSpins = 0;
        this.totalFreeSpins = 0;
        this.totalBonusPrize = 0;
        this.bonusResults.clear();
    }

    private void validateState(State... validStates) {
        for (State validState : validStates) {
            if (state == validState) return;
        }
        throw new IllegalStateException(
                "Invalid state: " + state + ". Expected: " + Arrays.toString(validStates));
    }
}
