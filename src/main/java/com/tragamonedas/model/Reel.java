package com.tragamonedas.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Representa un carril de la tragamonedas con sus 44 posiciones.
 * Cada carril contiene una distribución fija de símbolos.
 */
public class Reel {
    private static final int TOTAL_POSITIONS = 44;
    private static final int VISIBLE_POSITIONS = 3;

    private final int reelNumber;
    private final List<Symbol> symbols;
    private int currentPosition;

    public Reel(int reelNumber, List<Symbol> symbols) {
        if (symbols == null) {
            throw new IllegalArgumentException("Symbols list cannot be null");
        }
        if (symbols.size() != TOTAL_POSITIONS) {
            throw new IllegalArgumentException("Reel must have exactly " + TOTAL_POSITIONS + " positions, got: " + symbols.size());
        }
        this.reelNumber = reelNumber;
        this.symbols = new ArrayList<>(symbols);
        this.currentPosition = 0;
    }

    public void spin(int movements) {
        this.currentPosition = Math.abs(movements) % TOTAL_POSITIONS;
    }

    public List<Symbol> getVisibleSymbols() {
        List<Symbol> visible = new ArrayList<>();
        for (int i = 0; i < VISIBLE_POSITIONS; i++) {
            int index = (currentPosition + i) % TOTAL_POSITIONS;
            visible.add(symbols.get(index));
        }
        return Collections.unmodifiableList(visible);
    }

    public Symbol getSymbolAtPosition(int position) {
        if (position < 0 || position >= VISIBLE_POSITIONS) {
            throw new IllegalArgumentException("Position must be between 0 and " + (VISIBLE_POSITIONS - 1));
        }
        int index = (currentPosition + position) % TOTAL_POSITIONS;
        return symbols.get(index);
    }

    public int getReelNumber() {
        return reelNumber;
    }

    public int getCurrentPosition() {
        return currentPosition;
    }

    public List<Symbol> getAllSymbols() {
        return Collections.unmodifiableList(symbols);
    }

    public static Reel createStandardReel(int reelNumber) {
        List<Symbol> symbols = new ArrayList<>();

        // Distribución oficial por carril (44 posiciones totales)
        // Low reward: very frequent (32/44 = 73%)
        for (int i = 0; i < 14; i++) symbols.add(Symbol.SYMBOL_1);  // Argentina
        for (int i = 0; i < 10; i++) symbols.add(Symbol.SYMBOL_2);  // Brasil
        for (int i = 0; i < 8; i++) symbols.add(Symbol.SYMBOL_3);   // México
        // Medium reward: less frequent (6/44 = 14%)
        for (int i = 0; i < 2; i++) symbols.add(Symbol.SYMBOL_4);   // España
        for (int i = 0; i < 2; i++) symbols.add(Symbol.SYMBOL_5);   // Francia
        for (int i = 0; i < 2; i++) symbols.add(Symbol.SYMBOL_6);   // Italia
        // High reward: rare (3/44 = 7%)
        symbols.add(Symbol.SYMBOL_7);                                 // Alemania
        symbols.add(Symbol.SYMBOL_8);                                 // UK
        symbols.add(Symbol.SYMBOL_12);                                // Australia
        // Very high reward: ultra rare (1/44 = 2%)
        symbols.add(Symbol.SYMBOL_9);                                 // US
        // China: rare (1/44 = 2%)
        symbols.add(Symbol.SYMBOL_11);                                // China
        // Wild: very rare (1/44 = 2%)
        symbols.add(Symbol.WILD);

        // Mezclar para crear orden único por carril
        Collections.shuffle(symbols, new Random(reelNumber));

        return new Reel(reelNumber, symbols);
    }
}
