package com.tragamonedas.model;

import javafx.scene.paint.Color;

/**
 * Representa un símbolo del juego de tragamonedas World Slots.
 * 12 países + 1 símbolo WILD multicolor (Global/Mundial).
 * Cada símbolo se asocia a una bandera de país con sus colores característicos.
 */
public enum Symbol {
    // Símbolos normales - Banderas del Mundo
    SYMBOL_1(1, "Argentina", "AR", new Color[]{Color.web("#74acdf"), Color.WHITE}),
    SYMBOL_2(2, "Brasil", "BR", new Color[]{Color.web("#009c3b"), Color.web("#ffdf00")}),
    SYMBOL_3(3, "México", "MX", new Color[]{Color.web("#006847"), Color.web("#ce1126")}),
    SYMBOL_4(4, "España", "ES", new Color[]{Color.web("#c60b1e"), Color.web("#ffc400")}),
    SYMBOL_5(5, "Francia", "FR", new Color[]{Color.web("#002395"), Color.web("#ed2939"), Color.WHITE}),
    SYMBOL_6(6, "Italia", "IT", new Color[]{Color.web("#008c45"), Color.web("#cd212a"), Color.WHITE}),
    SYMBOL_7(7, "Alemania", "DE", new Color[]{Color.BLACK, Color.web("#dd0000"), Color.web("#ffcc00")}),
    SYMBOL_8(8, "Reino Unido", "UK", new Color[]{Color.web("#012169"), Color.web("#c8102e"), Color.WHITE}),
    SYMBOL_9(9, "Estados Unidos", "US", new Color[]{Color.web("#3c3b6e"), Color.web("#b22234"), Color.WHITE}),
    SYMBOL_10(10, "Japón", "JP", new Color[]{Color.WHITE, Color.web("#bc002d")}),
    SYMBOL_11(11, "China", "CN", new Color[]{Color.web("#de2910"), Color.web("#ffde00")}),
    SYMBOL_12(12, "Australia", "AU", new Color[]{Color.web("#00008b"), Color.web("#ff0000"), Color.WHITE}),

    // Símbolo especial - Global/Mundial
    WILD(0, "WILD", "WL", new Color[]{
            Color.RED, Color.web("#ff7f00"), Color.YELLOW,
            Color.GREEN, Color.BLUE, Color.web("#8b00ff")
    });

    private final int id;
    private final String countryName;
    private final String countryCode;
    private final Color[] flagColors;

    Symbol(int id, String countryName, String countryCode, Color[] flagColors) {
        this.id = id;
        this.countryName = countryName;
        this.countryCode = countryCode;
        this.flagColors = flagColors;
    }

    public int getId() {
        return id;
    }

    /**
     * Obtiene el nombre del país asociado al símbolo.
     */
    public String getCountryName() {
        return countryName;
    }

    /**
     * Obtiene el código de 2-3 letras del país (código de bandera ISO).
     */
    public String getCountryCode() {
        return countryCode;
    }

    /**
     * Obtiene los colores principales de la bandera del país.
     */
    public Color[] getFlagColors() {
        return flagColors.clone();
    }

    /**
     * Obtiene el color primario de la bandera.
     */
    public Color getPrimaryColor() {
        return flagColors[0];
    }

    /**
     * Obtiene el color secundario de la bandera.
     * Si solo hay un color, devuelve el primario.
     */
    public Color getSecondaryColor() {
        return flagColors.length > 1 ? flagColors[1] : flagColors[0];
    }

    /**
     * Nombre de visualización para la UI.
     * Muestra el nombre del país o "WILD" para el comodín.
     */
    public String getDisplayName() {
        return isWild() ? "WILD" : countryName;
    }

    /**
     * Abreviatura corta para mostrar en las celdas.
     * Ejemplo: "AR", "BR", "WL"
     */
    public String getShortCode() {
        return countryCode;
    }

    public boolean isWild() {
        return this == WILD;
    }

    public boolean isNormalSymbol() {
        return !isWild();
    }

    public static Symbol fromId(int id) {
        for (Symbol symbol : values()) {
            if (symbol.id == id) {
                return symbol;
            }
        }
        throw new IllegalArgumentException("Invalid symbol ID: " + id);
    }
}
