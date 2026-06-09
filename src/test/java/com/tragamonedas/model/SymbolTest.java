package com.tragamonedas.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SymbolTest {

    @Test
    void shouldHaveCorrectIds() {
        assertEquals(1, Symbol.SYMBOL_1.getId());
        assertEquals(2, Symbol.SYMBOL_2.getId());
        assertEquals(12, Symbol.SYMBOL_12.getId());
        assertEquals(0, Symbol.WILD.getId());
    }

    @Test
    void shouldHaveCorrectDisplayNames() {
        assertEquals("Argentina", Symbol.SYMBOL_1.getDisplayName());
        assertEquals("Brasil", Symbol.SYMBOL_2.getDisplayName());
        assertEquals("México", Symbol.SYMBOL_3.getDisplayName());
        assertEquals("España", Symbol.SYMBOL_4.getDisplayName());
        assertEquals("Francia", Symbol.SYMBOL_5.getDisplayName());
        assertEquals("Italia", Symbol.SYMBOL_6.getDisplayName());
        assertEquals("Alemania", Symbol.SYMBOL_7.getDisplayName());
        assertEquals("Reino Unido", Symbol.SYMBOL_8.getDisplayName());
        assertEquals("Estados Unidos", Symbol.SYMBOL_9.getDisplayName());
        assertEquals("Japón", Symbol.SYMBOL_10.getDisplayName());
        assertEquals("China", Symbol.SYMBOL_11.getDisplayName());
        assertEquals("Australia", Symbol.SYMBOL_12.getDisplayName());
        assertEquals("WILD", Symbol.WILD.getDisplayName());
    }

    @Test
    void shouldHaveCorrectCountryCodes() {
        assertEquals("AR", Symbol.SYMBOL_1.getCountryCode());
        assertEquals("BR", Symbol.SYMBOL_2.getCountryCode());
        assertEquals("MX", Symbol.SYMBOL_3.getCountryCode());
        assertEquals("ES", Symbol.SYMBOL_4.getCountryCode());
        assertEquals("FR", Symbol.SYMBOL_5.getCountryCode());
        assertEquals("IT", Symbol.SYMBOL_6.getCountryCode());
        assertEquals("DE", Symbol.SYMBOL_7.getCountryCode());
        assertEquals("UK", Symbol.SYMBOL_8.getCountryCode());
        assertEquals("US", Symbol.SYMBOL_9.getCountryCode());
        assertEquals("JP", Symbol.SYMBOL_10.getCountryCode());
        assertEquals("CN", Symbol.SYMBOL_11.getCountryCode());
        assertEquals("AU", Symbol.SYMBOL_12.getCountryCode());
        assertEquals("WL", Symbol.WILD.getCountryCode());
    }

    @Test
    void shouldHaveCorrectCountryNames() {
        assertEquals("Argentina", Symbol.SYMBOL_1.getCountryName());
        assertEquals("Brasil", Symbol.SYMBOL_2.getCountryName());
        assertEquals("WILD", Symbol.WILD.getCountryName());
    }

    @Test
    void shouldHaveFlagColors() {
        assertNotNull(Symbol.SYMBOL_1.getFlagColors());
        assertTrue(Symbol.SYMBOL_1.getFlagColors().length > 0);
        assertNotNull(Symbol.SYMBOL_1.getPrimaryColor());
        assertNotNull(Symbol.SYMBOL_1.getSecondaryColor());
        assertNotNull(Symbol.WILD.getFlagColors());
        assertTrue(Symbol.WILD.getFlagColors().length >= 6);
    }

    @Test
    void shouldReturnShortCode() {
        assertEquals("AR", Symbol.SYMBOL_1.getShortCode());
        assertEquals("WL", Symbol.WILD.getShortCode());
    }

    @Test
    void wildShouldBeWild() {
        assertTrue(Symbol.WILD.isWild());
    }

    @Test
    void normalSymbolsShouldNotBeWild() {
        assertFalse(Symbol.SYMBOL_1.isWild());
        assertFalse(Symbol.SYMBOL_10.isWild());
        assertFalse(Symbol.SYMBOL_12.isWild());
    }

    @Test
    void normalSymbolsShouldBeNormalSymbol() {
        assertTrue(Symbol.SYMBOL_1.isNormalSymbol());
        assertTrue(Symbol.SYMBOL_10.isNormalSymbol());
    }

    @Test
    void wildShouldNotBeNormalSymbol() {
        assertFalse(Symbol.WILD.isNormalSymbol());
    }

    @Test
    void shouldFindSymbolById() {
        assertEquals(Symbol.SYMBOL_1, Symbol.fromId(1));
        assertEquals(Symbol.WILD, Symbol.fromId(0));
        assertEquals(Symbol.SYMBOL_12, Symbol.fromId(12));
    }

    @Test
    void shouldThrowForInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> Symbol.fromId(99));
        assertThrows(IllegalArgumentException.class, () -> Symbol.fromId(-1));
    }

    @Test
    void shouldHave13Values() {
        assertEquals(13, Symbol.values().length);
    }
}
