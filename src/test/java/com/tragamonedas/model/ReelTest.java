package com.tragamonedas.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReelTest {

    private Reel reel;
    private List<Symbol> testSymbols;

    @BeforeEach
    void setUp() {
        testSymbols = new ArrayList<>();
        // Create a reel with 44 symbols in order
        for (int i = 0; i < 44; i++) {
            testSymbols.add(Symbol.values()[i % 13]);
        }
        reel = new Reel(0, testSymbols);
    }

    @Test
    void shouldCreateReelWithCorrectNumber() {
        assertEquals(0, reel.getReelNumber());
    }

    @Test
    void shouldStartAtPositionZero() {
        assertEquals(0, reel.getCurrentPosition());
    }

    @Test
    void shouldHave44Positions() {
        assertEquals(44, reel.getAllSymbols().size());
    }

    @Test
    void shouldThrowForWrongSize() {
        List<Symbol> wrongSize = List.of(Symbol.SYMBOL_1, Symbol.SYMBOL_2);
        assertThrows(IllegalArgumentException.class, () -> new Reel(0, wrongSize));
    }

    @Test
    void shouldThrowForNullSymbols() {
        assertThrows(IllegalArgumentException.class, () -> new Reel(0, null));
    }

    @Test
    void shouldSpin() {
        reel.spin(5);
        assertEquals(5, reel.getCurrentPosition());
    }

    @Test
    void shouldWrapAroundOnSpin() {
        reel.spin(44);
        assertEquals(0, reel.getCurrentPosition());
    }

    @Test
    void shouldReturn3VisibleSymbols() {
        List<Symbol> visible = reel.getVisibleSymbols();
        assertEquals(3, visible.size());
    }

    @Test
    void shouldReturnCorrectVisibleSymbols() {
        // Position 0,1,2 should be the first 3 symbols
        List<Symbol> visible = reel.getVisibleSymbols();
        assertEquals(testSymbols.get(0), visible.get(0));
        assertEquals(testSymbols.get(1), visible.get(1));
        assertEquals(testSymbols.get(2), visible.get(2));
    }

    @Test
    void shouldReturnVisibleAfterSpin() {
        reel.spin(5);
        List<Symbol> visible = reel.getVisibleSymbols();
        assertEquals(testSymbols.get(5), visible.get(0));
        assertEquals(testSymbols.get(6), visible.get(1));
        assertEquals(testSymbols.get(7), visible.get(2));
    }

    @Test
    void shouldGetSymbolAtPosition() {
        assertEquals(testSymbols.get(0), reel.getSymbolAtPosition(0));
        assertEquals(testSymbols.get(1), reel.getSymbolAtPosition(1));
        assertEquals(testSymbols.get(2), reel.getSymbolAtPosition(2));
    }

    @Test
    void shouldThrowForInvalidPosition() {
        assertThrows(IllegalArgumentException.class, () -> reel.getSymbolAtPosition(-1));
        assertThrows(IllegalArgumentException.class, () -> reel.getSymbolAtPosition(3));
    }

    @Test
    void shouldCreateStandardReel() {
        Reel standard = Reel.createStandardReel(0);
        assertEquals(44, standard.getAllSymbols().size());
        assertEquals(0, standard.getCurrentPosition());
    }

    @Test
    void standardReelsShouldHaveDifferentOrder() {
        Reel reel0 = Reel.createStandardReel(0);
        Reel reel1 = Reel.createStandardReel(1);
        // Different seeds should produce different orderings
        assertNotEquals(reel0.getAllSymbols(), reel1.getAllSymbols());
    }
}
