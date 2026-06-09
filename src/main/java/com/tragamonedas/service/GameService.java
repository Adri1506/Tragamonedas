package com.tragamonedas.service;

import com.tragamonedas.model.*;

/**
 * Orquestador de flujos de juego completos.
 * Gestiona créditos del jugador y coordina SlotMachine con BonusManager.
 */
public class GameService {
    private final SlotMachine slotMachine;
    private final BonusManager bonusManager;
    private long credits;
    private Bet currentBet;

    public GameService(SlotMachine slotMachine, BonusManager bonusManager, long initialCredits) {
        this.slotMachine = slotMachine;
        this.bonusManager = bonusManager;
        this.credits = initialCredits;
        this.currentBet = Bet.createDefault();
    }

    public SpinResult executeSpin() {
        long totalBet = currentBet.getTotalBet();
        if (credits < totalBet) {
            throw new IllegalStateException("Insufficient credits");
        }

        credits -= totalBet;

        SpinResult result = slotMachine.spin(currentBet);

        credits += result.getTotalPrize();

        if (result.isBonusTriggered() && !bonusManager.isActive() && !bonusManager.isSelectingSymbol()) {
            bonusManager.startBonus(currentBet.getBetPerLine());
        }

        return result;
    }

    public BonusResult executeBonusFreeSpin() {
        if (!bonusManager.isActive()) {
            throw new IllegalStateException("No bonus game active");
        }

        BonusResult result = slotMachine.playBonusFreeSpin(bonusManager.getBonusSymbol());

        credits += result.getPrize();

        return result;
    }

    public void selectBonusSymbol(Symbol symbol) {
        bonusManager.selectBonusSymbol(symbol);
    }

    public void setBetPerLine(long betPerLine) {
        currentBet.setBetPerLine(betPerLine);
    }

    public void setActiveLines(int activeLines) {
        currentBet.setActiveLines(activeLines);
    }

    public void addCredits(long amount) {
        credits += amount;
    }

    public void withdrawCredits() {
        this.credits = 0;
    }

    public long getCredits() {
        return credits;
    }

    public Bet getCurrentBet() {
        return currentBet;
    }

    public BonusManager getBonusManager() {
        return bonusManager;
    }

    public SlotMachine getSlotMachine() {
        return slotMachine;
    }

    public boolean canSpin() {
        return credits >= currentBet.getTotalBet()
                && !bonusManager.isActive()
                && !bonusManager.isSelectingSymbol();
    }

    public boolean canAffordCurrentBet() {
        return credits >= currentBet.getTotalBet();
    }

    public void reset(long initialCredits) {
        this.credits = initialCredits;
        this.currentBet = Bet.createDefault();
        bonusManager.reset();
    }
}
