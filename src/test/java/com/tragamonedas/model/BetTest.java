package com.tragamonedas.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BetTest {

    @Test
    void shouldCreateBetWithValidValues() {
        Bet bet = new Bet(10, 1);
        assertEquals(10, bet.getBetPerLine());
        assertEquals(1, bet.getActiveLines());
        assertEquals(10, bet.getTotalBet());
    }

    @Test
    void shouldCreateBetWithMaxValues() {
        Bet bet = new Bet(80, 5);
        assertEquals(80, bet.getBetPerLine());
        assertEquals(5, bet.getActiveLines());
        assertEquals(400, bet.getTotalBet());
    }

    @Test
    void shouldCreateBetWithFourActiveLines() {
        Bet bet = new Bet(10, 4);
        assertEquals(10, bet.getBetPerLine());
        assertEquals(4, bet.getActiveLines());
        assertEquals(40, bet.getTotalBet());
    }

    @Test
    void shouldCreateBetWithFiveActiveLines() {
        Bet bet = new Bet(10, 5);
        assertEquals(10, bet.getBetPerLine());
        assertEquals(5, bet.getActiveLines());
        assertEquals(50, bet.getTotalBet());
    }

    @Test
    void shouldThrowForInvalidBetValue() {
        assertThrows(IllegalArgumentException.class, () -> new Bet(15, 1));
        assertThrows(IllegalArgumentException.class, () -> new Bet(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Bet(-10, 1));
    }

    @Test
    void shouldThrowForInvalidActiveLines() {
        assertThrows(IllegalArgumentException.class, () -> new Bet(10, 0));
        assertThrows(IllegalArgumentException.class, () -> new Bet(10, 6));
    }

    @Test
    void shouldCalculateTotalBet() {
        assertEquals(20, new Bet(10, 2).getTotalBet());
        assertEquals(400, new Bet(80, 5).getTotalBet());
        assertEquals(80, new Bet(40, 2).getTotalBet());
        assertEquals(40, new Bet(10, 4).getTotalBet());
        assertEquals(50, new Bet(10, 5).getTotalBet());
    }

    @Test
    void shouldCalculatePrize() {
        Bet bet = new Bet(10, 1);
        assertEquals(50, bet.calculatePrize(5));
        assertEquals(1000, bet.calculatePrize(100));
    }

    @Test
    void shouldSetBetPerLine() {
        Bet bet = new Bet(10, 1);
        bet.setBetPerLine(20);
        assertEquals(20, bet.getBetPerLine());
    }

    @Test
    void shouldThrowOnInvalidSetBetPerLine() {
        Bet bet = new Bet(10, 1);
        assertThrows(IllegalArgumentException.class, () -> bet.setBetPerLine(15));
    }

    @Test
    void shouldSetActiveLines() {
        Bet bet = new Bet(10, 1);
        bet.setActiveLines(3);
        assertEquals(3, bet.getActiveLines());
        bet.setActiveLines(5);
        assertEquals(5, bet.getActiveLines());
    }

    @Test
    void shouldThrowOnInvalidSetActiveLines() {
        Bet bet = new Bet(10, 1);
        assertThrows(IllegalArgumentException.class, () -> bet.setActiveLines(6));
    }

    @Test
    void shouldGetAvailableBetValues() {
        long[] values = Bet.getAvailableBetValues();
        assertEquals(4, values.length);
        assertArrayEquals(new long[]{10, 20, 40, 80}, values);
    }

    @Test
    void shouldGetAvailableActiveLines() {
        int[] lines = Bet.getAvailableActiveLines();
        assertEquals(5, lines.length);
        assertArrayEquals(new int[]{1, 2, 3, 4, 5}, lines);
    }

    @Test
    void shouldCreateDefault() {
        Bet defaultBet = Bet.createDefault();
        assertEquals(10, defaultBet.getBetPerLine());
        assertEquals(1, defaultBet.getActiveLines());
    }
}
